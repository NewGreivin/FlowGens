package com.muhammaddaffa.nextgens.discord;

import com.muhammaddaffa.mdlib.utils.Logger;
import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.utils.GensRunnable;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.awt.*;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public final class DiscordExecute {

    private static final int MAX_DELIVERY_ATTEMPTS = 3;
    private static final int CONTENT_CHARACTER_LIMIT = 2_000;
    private static final int EMBED_DESCRIPTION_CHARACTER_LIMIT = 4_096;
    private static final int MAX_QUEUED_CHUNKS = 256;

    private static final Queue<QueuedMessage> messageQueue = new ConcurrentLinkedQueue<>();
    private static final AtomicInteger queuedCount = new AtomicInteger(0);
    private static final AtomicBoolean queueWorkerRunning = new AtomicBoolean(false);
    private static volatile GensRunnable activeWorker;

    private DiscordExecute() {
    }

    public static void sendDiscordNotification(JavaPlugin plugin, String message) {
        if (NextGens.STOPPING || plugin == null || message == null || message.isBlank()) {
            return;
        }

        FileConfiguration config = NextGens.WEBHOOK_CONFIG.getConfig();
        String webhookUrl = config.getString("webhook-event.url", "").trim();
        if (webhookUrl.isEmpty()) {
            // Webhook delivery is optional and disabled by default when URL is blank.
            return;
        }
        if (!DiscordWebHook.isValidWebhookUrl(webhookUrl)) {
            plugin.getLogger().warning("Invalid Discord webhook URL in webhook.yml; skipping notification.");
            return;
        }

        for (int start = 0; start < message.length(); start += CONTENT_CHARACTER_LIMIT) {
            int end = Math.min(start + CONTENT_CHARACTER_LIMIT, message.length());
            if (!enqueue(new QueuedMessage(message.substring(start, end), 0))) {
                plugin.getLogger().warning("Discord notification queue is full; dropping excess message chunk.");
                break;
            }
        }

        if (queueWorkerRunning.compareAndSet(false, true)) {
            long interval = Math.max(1L, NextGens.WEBHOOK_CONFIG.getInt(
                    "settings.send-interval-ticks",
                    60
            ));

            try {
                GensRunnable worker = new GensRunnable() {
                    @Override
                    public void run() {
                        if (NextGens.STOPPING) {
                            clearQueue();
                            queueWorkerRunning.set(false);
                            activeWorker = null;
                            cancel();
                            return;
                        }
                        if (messageQueue.isEmpty()) {
                            queueWorkerRunning.set(false);

                            // A producer may have queued a message while the worker was stopping.
                            if (messageQueue.isEmpty() || !queueWorkerRunning.compareAndSet(false, true)) {
                                activeWorker = null;
                                cancel();
                            }
                            return;
                        }

                        sendQueuedMessages(plugin);
                    }
                };
                activeWorker = worker;
                worker.runTaskTimerAsynchronously(plugin, 1L, interval);
            } catch (RuntimeException exception) {
                activeWorker = null;
                queueWorkerRunning.set(false);
                throw exception;
            }
        }
    }

    public static void shutdown() {
        GensRunnable worker = activeWorker;
        activeWorker = null;
        if (worker != null) {
            try {
                worker.cancel();
            } catch (RuntimeException ignored) {
            }
        }
        clearQueue();
        queueWorkerRunning.set(false);
    }

    private static boolean enqueue(QueuedMessage item) {
        while (true) {
            int current = queuedCount.get();
            if (current >= MAX_QUEUED_CHUNKS) {
                return false;
            }
            if (queuedCount.compareAndSet(current, current + 1)) {
                messageQueue.add(item);
                return true;
            }
        }
    }

    private static QueuedMessage pollQueue() {
        QueuedMessage msg = messageQueue.poll();
        if (msg != null) {
            queuedCount.updateAndGet(v -> Math.max(0, v - 1));
        }
        return msg;
    }

    private static void clearQueue() {
        messageQueue.clear();
        queuedCount.set(0);
    }

    private static void sendQueuedMessages(JavaPlugin plugin) {
        FileConfiguration config = NextGens.WEBHOOK_CONFIG.getConfig();
        String webhookUrl = config.getString("webhook-event.url", "").trim();
        if (webhookUrl.isEmpty()) {
            clearQueue();
            return;
        }
        if (!DiscordWebHook.isValidWebhookUrl(webhookUrl)) {
            clearQueue();
            plugin.getLogger().warning("Invalid Discord webhook URL in webhook.yml; discarding queued notifications.");
            return;
        }

        boolean embedEnabled = config.getBoolean("webhook-event.embed.enabled");
        int characterLimit = embedEnabled ? EMBED_DESCRIPTION_CHARACTER_LIMIT : CONTENT_CHARACTER_LIMIT;
        int batchLimit = Math.max(1, config.getInt(
                "settings.max-message-per-batch",
                8
        ));
        List<QueuedMessage> queuedMessages = new ArrayList<>();
        int characterCount = 0;

        while (queuedMessages.size() < batchLimit) {
            QueuedMessage queuedMessage = messageQueue.peek();

            if (queuedMessage == null) {
                break;
            }

            int separatorLength = queuedMessages.isEmpty() ? 0 : 1;
            if (characterCount + separatorLength + queuedMessage.content().length() > characterLimit) {
                break;
            }

            QueuedMessage polled = pollQueue();
            if (polled == null) {
                break;
            }
            queuedMessages.add(polled);
            characterCount += separatorLength + polled.content().length();
        }

        if (queuedMessages.isEmpty()) {
            return;
        }

        String message = String.join("\n", queuedMessages.stream().map(QueuedMessage::content).toList());
        DiscordWebHook webhook = new DiscordWebHook(webhookUrl);
        webhook.setUsername(config.getString("webhook-event.username"));
        if (embedEnabled) {
            webhook.addEmbed(new DiscordWebHook.EmbedObject()
                    .setTitle(config.getString("webhook-event.embed.title"))
                    .setDescription(message)
                    .setColor(color(config.getString("webhook-event.embed.color"))));
        } else {
            webhook.setContent(message);
        }

        try {
            webhook.execute();
        } catch (IOException | RuntimeException exception) {
            requeueOrDiscard(plugin, queuedMessages, exception.getClass().getSimpleName());
        }
    }

    private static void requeueOrDiscard(JavaPlugin plugin, List<QueuedMessage> messages, String reason) {
        if (NextGens.STOPPING) {
            return;
        }
        int discarded = 0;

        for (QueuedMessage message : messages) {
            if (message.attempts() + 1 < MAX_DELIVERY_ATTEMPTS) {
                if (!enqueue(new QueuedMessage(message.content(), message.attempts() + 1))) {
                    discarded++;
                }
            } else {
                discarded++;
            }
        }

        plugin.getLogger().warning("Failed to send Discord notification: " + reason);
        if (discarded > 0) {
            plugin.getLogger().warning("Discarded " + discarded + " Discord notification(s) after "
                    + MAX_DELIVERY_ATTEMPTS + " failed attempts.");
        }
    }

    public static Color color(String color) {
        if (color == null || color.isBlank()) {
            return Color.WHITE;
        }
        try {
            Field field = Color.class.getField(color.trim().toUpperCase(Locale.ROOT));
            return (Color) field.get(null);
        } catch (Exception e) {
            Logger.warning("Invalid color, reverting to WHITE");
            return Color.WHITE;
        }
    }

    private record QueuedMessage(String content, int attempts) {
    }
}
