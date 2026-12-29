package com.muhammaddaffa.nextgens.events.managers;

import com.muhammaddaffa.mdlib.task.ExecutorManager;
import com.muhammaddaffa.mdlib.utils.Config;
import com.muhammaddaffa.mdlib.utils.Logger;
import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.discord.DiscordExecute;
import com.muhammaddaffa.nextgens.events.Event;
import org.bukkit.configuration.file.FileConfiguration;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class EventManager {

    private final List<Event> eventList = new CopyOnWriteArrayList<>();

    private volatile Event activeEvent;
    private volatile int index;
    private volatile Double waitTime;

    public List<Event> getEvents() {
        return new ArrayList<>(this.eventList);
    }

    public List<String> getEventName() {
        return this.eventList.stream().map(Event::getId).collect(Collectors.toList());
    }

    @Nullable
    public Event getEvent(String id) {
        return this.eventList.stream()
                .filter(event -> event.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    @NotNull
    public Event getRandomEvent() {
        Event selected = this.selectRandomEvent();
        if (selected == null) {
            throw new IllegalStateException("No eligible events are configured");
        }
        return selected;
    }

    @Nullable
    private Event selectRandomEvent() {
        List<Event> snapshot = this.getEvents();
        if (snapshot.isEmpty()) {
            return null;
        }

        List<Event> eligible = new ArrayList<>(snapshot.size());
        for (Event event : snapshot) {
            double chance = event.getChance();
            if (!event.isOnlyByCommand() && Double.isFinite(chance) && chance > 0) {
                eligible.add(event);
            }
        }
        if (eligible.isEmpty()) {
            for (Event event : snapshot) {
                if (!event.isOnlyByCommand()) {
                    eligible.add(event);
                }
            }
        }
        if (eligible.isEmpty()) {
            return null;
        }

        Event current = this.activeEvent;
        List<Event> candidates = eligible;
        if (current != null && eligible.size() > 1) {
            List<Event> withoutCurrent = new ArrayList<>(eligible.size());
            for (Event event : eligible) {
                if (!event.getId().equals(current.getId())) {
                    withoutCurrent.add(event);
                }
            }
            if (!withoutCurrent.isEmpty()) {
                candidates = withoutCurrent;
            }
        }

        double totalWeight = 0.0;
        for (Event event : candidates) {
            double weight = event.getChance();
            if (Double.isFinite(weight) && weight > 0) {
                totalWeight += weight;
            }
        }
        if (totalWeight <= 0.0) {
            return candidates.get(ThreadLocalRandom.current().nextInt(candidates.size())).clone();
        }

        double roll = ThreadLocalRandom.current().nextDouble(totalWeight);
        double cumulative = 0.0;
        for (Event event : candidates) {
            double weight = event.getChance();
            if (Double.isFinite(weight) && weight > 0) {
                cumulative += weight;
                if (roll < cumulative) {
                    return event.clone();
                }
            }
        }
        return candidates.get(candidates.size() - 1).clone();
    }

    @NotNull
    public Event getNextEvent(boolean count) {
        Event selected = this.selectNextEvent(count);
        if (selected == null) {
            throw new IllegalStateException("No eligible events are configured");
        }
        return selected;
    }

    @Nullable
    private Event selectNextEvent(boolean count) {
        List<Event> snapshot = this.getEvents();
        if (snapshot.isEmpty()) {
            return null;
        }
        int size = snapshot.size();
        int start = this.index;
        for (int offset = 1; offset <= size; offset++) {
            int candidateIndex = Math.floorMod(start + offset, size);
            Event candidate = snapshot.get(candidateIndex);
            if (!candidate.isOnlyByCommand()) {
                if (count) {
                    this.index = candidateIndex;
                }
                return candidate.clone();
            }
        }
        return null;
    }

    public void loadEvents() {
        // clear the event list first
        this.eventList.clear();
        // get all variables we want
        FileConfiguration config = NextGens.EVENTS_CONFIG.getConfig();
        // check if there are any events or not
        if (!config.isConfigurationSection("events.events")) {
            return;
        }
        // loop through all events
        for (String id : config.getConfigurationSection("events.events").getKeys(false)) {
            // create the event object
            Event event = Event.createEvent(config, "events.events." + id, id);
            // if the event is not valid, skip it
            if (event == null) {
                Logger.warning("Failed to load event '"+ id + "' because the configuration is invalid!");
                continue;
            }
            // cache it
            this.eventList.add(event);
        }
        // log message
        Logger.info("Successfully loaded " + this.eventList.size() + " events!");
    }

    public void refresh() {
        Event current = this.activeEvent;
        if (current == null) {
            return;
        }
        String eventId = current.getId();
        double duration = current.getDuration();
        // get the new event object
        Event refreshed = this.getEvent(eventId);
        // end the event if the event is not exist
        if (refreshed == null) {
            this.forceEnd();
        } else {
            Event cloned = refreshed.clone();
            cloned.setDuration(duration);
            this.activeEvent = cloned;
        }
    }

    public void startTask() {
        // set the default wait time
        if (this.waitTime == null) {
            this.waitTime = this.getDefaultWaitTime();
        }

        ExecutorManager.getProvider().asyncTimer(20L, 2L, () -> {
            // if the event is not enabled, don't bother it
            if (!this.isEnabled()) {
                return;
            }
            if (this.activeEvent == null) {
                this.whenEventIsOnCooldown();
            } else {
                //a
                this.whenEventIsRunning();

            }
        });
    }

    private void whenEventIsOnCooldown() {
        // If an event is running, reset wait time
        if (this.activeEvent != null) {
            this.waitTime = this.getDefaultWaitTime();
            return;
        }

        // Ensure wait time is initialized
        if (this.waitTime == null) {
            this.waitTime = this.getDefaultWaitTime();
        }

        // Check if wait time is below or equals to 0
        if (this.waitTime <= 0) {
            // Reset the wait time
            this.waitTime = this.getDefaultWaitTime();

            // Assign the next event safely without risking recursion/empty-list errors
            Event next = this.isRandom()
                    ? this.selectRandomEvent()
                    : this.selectNextEvent(true);
            if (next == null) {
                return;
            }
            this.activeEvent = next;

            this.sendDiscordEventNotification("start-message", Map.of(
                    "{event-name}", Objects.requireNonNullElse(next.getDisplayName(), next.getId()),
                    "{duration}", String.valueOf(next.getDuration())
            ));

            // Send start messages
            next.sendStartMessage();

            return;
        }

        // Decrease the wait time
        this.waitTime = Math.max(0, this.waitTime - 0.1); // Avoid negative wait time
    }

    private void whenEventIsRunning() {
        Event current = this.activeEvent;
        // If no event is running, return early
        if (current == null) {
            return;
        }

        // Ensure duration is properly set
        if (current.getDuration() <= 0) {
            // End the current event
            this.sendDiscordEventNotification("end-message", Map.of(
                    "{event-name}", Objects.requireNonNullElse(current.getDisplayName(), current.getId()),
                    "{next-duration}", String.valueOf(this.getDefaultWaitTime())
            ));
            current.sendEndMessage();
            this.activeEvent = null;
            return;
        }

        // Decrease the duration
        current.setDuration(Math.max(0, current.getDuration() - 0.1)); // Avoid negative duration
    }

    public void forceStart(Event event) {
        // assign the active event
        Event cloned = event.clone();
        this.activeEvent = cloned;
        this.sendDiscordEventNotification("start-message", Map.of(
                "{event-name}", Objects.requireNonNullElse(cloned.getDisplayName(), cloned.getId()),
                "{duration}", String.valueOf(cloned.getDuration())
        ));
        // send start messages
        cloned.sendStartMessage();
        // reset back the wait time
        this.waitTime = this.getDefaultWaitTime();
    }

    public boolean forceEnd() {
        Event current = this.activeEvent;
        if (current == null) {
            return false;
        }
        this.sendDiscordEventNotification("end-message", Map.of(
                "{event-name}", Objects.requireNonNullElse(current.getDisplayName(), current.getId()),
                "{next-duration}", String.valueOf(this.getDefaultWaitTime())
        ));
        current.sendEndMessage();
        this.activeEvent = null;
        this.waitTime = this.getDefaultWaitTime();
        return true;
    }

    private void sendDiscordEventNotification(String messagePath, Map<String, String> placeholders) {
        String path = NextGens.WEBHOOK_CONFIG.getBoolean("webhook-event.embed.enabled")
                ? "webhook-event.embed." + messagePath
                : "webhook-event." + messagePath;
        String message = NextGens.WEBHOOK_CONFIG.getString(path, "");

        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            message = message.replace(entry.getKey(), entry.getValue());
        }

        try {
            DiscordExecute.sendDiscordNotification(NextGens.getInstance(), message);
        } catch (RuntimeException exception) {
            Logger.warning("Could not queue Discord event notification (" +
                    exception.getClass().getSimpleName() + ").");
        }
    }

    public void load() {
        // get the config
        FileConfiguration config = NextGens.DATA_CONFIG.getConfig();
        // get the saved data
        String eventId = config.getString("events.id");
        if (eventId != null) {
            Event template = this.getEvent(eventId);
            if (template != null) {
                Event restored = template.clone();
                restored.setDuration(config.getDouble("events.timer"));
                // set the active event without mutating the template
                this.activeEvent = restored;
            }
        }
        double waitTime = config.getDouble("event-wait-time");
        int index = config.getInt("event-index");
        // assign the variables
        this.waitTime = config.get("event-wait-time") == null ? this.getDefaultWaitTime() : Math.max(0.0, waitTime);
        this.index = config.get("event-index") == null ? -1 : index;
    }
    public void save() {
        // get variables
        Config data = NextGens.DATA_CONFIG;
        FileConfiguration config = data.getConfig();
        // save it
        if (this.activeEvent == null) {
            config.set("events", null);
        } else {
            config.set("events.id", this.activeEvent.getId());
            config.set("events.timer", this.activeEvent.getDuration());
        }
        config.set("event-wait-time", this.waitTime);
        config.set("event-index", this.index);
        // finally, save the config
        data.saveConfig();
    }

    public Event getActiveEvent() {
        return activeEvent;
    }

    public boolean isEnabled() {
        return NextGens.EVENTS_CONFIG.getBoolean("events.enabled");
    }

    public boolean isRandom() {
        return NextGens.EVENTS_CONFIG.getBoolean("events.random");
    }

    public double getWaitTime() {
        return this.waitTime;
    }

    public double getDefaultWaitTime() {
        return NextGens.EVENTS_CONFIG.getDouble("events.wait-time");
    }

}
