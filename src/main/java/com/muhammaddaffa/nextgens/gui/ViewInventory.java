package com.muhammaddaffa.nextgens.gui;

import com.muhammaddaffa.mdlib.fastinv.FastInv;
import com.muhammaddaffa.mdlib.utils.Common;
import com.muhammaddaffa.mdlib.utils.ItemBuilder;
import com.muhammaddaffa.mdlib.utils.Placeholder;
import com.muhammaddaffa.mdlib.xseries.XSound;
import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.generators.ActiveGenerator;
import com.muhammaddaffa.nextgens.generators.managers.GeneratorManager;
import com.muhammaddaffa.nextgens.gui.helpers.Pagination;
import com.muhammaddaffa.nextgens.users.models.User;
import com.muhammaddaffa.nextgens.users.UserManager;
import com.muhammaddaffa.nextgens.utils.Utils;
import com.muhammaddaffa.nextgens.utils.VisualAction;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class ViewInventory extends FastInv {

    public static void openInventory(Player player, User user, GeneratorManager generatorManager, UserManager userManager) {
        // create the gui
        ViewInventory gui = new ViewInventory(player, user, generatorManager, userManager);
        // open the gui
        gui.open(player);
    }

    private static String resolveDisplayName(User user) {
        String name = user.getName();
        return (name != null && !name.isBlank()) ? name : user.getUniqueId().toString();
    }

    private final Player player;
    private final User user;
    private final GeneratorManager generatorManager;
    private final UserManager userManager;

    private Pagination<ActiveGenerator> pagination;

    public ViewInventory(Player player, User user, GeneratorManager generatorManager, UserManager userManager) {
        super(NextGens.VIEW_GUI_CONFIG.getInt("size"), Common.color(NextGens.VIEW_GUI_CONFIG.getString("title", "{player}")
                .replace("{player}", resolveDisplayName(user))));
        this.player = player;
        this.user = user;
        this.generatorManager = generatorManager;
        this.userManager = userManager;

        this.setAllItems();
    }

    private void setAllItems() {
        FileConfiguration config = NextGens.VIEW_GUI_CONFIG.getConfig();
        List<ActiveGenerator> generators = this.generatorManager.getActiveGenerator(user.getUniqueId());
        List<Integer> slots = config.getIntegerList("slots");
        int currentPage = this.pagination == null ? 1 : this.pagination.currentPage;
        this.pagination = new Pagination<>(generators, slots);
        this.pagination.currentPage = Math.min(currentPage, this.pagination.totalPage);

        // clear the inventory first
        this.clearItems();

        List<String> additionalLore = config.getStringList("additional-lore");
        String pickupPermission = config.getString("pickup-own");
        String pickupOthersPermission = config.getString("pickup-others");
        boolean isAdditionalLore = pickupPermission != null
                && this.player.getUniqueId().equals(user.getUniqueId())
                && this.player.hasPermission(pickupPermission);

        if (!this.player.getUniqueId().equals(user.getUniqueId())
                && pickupOthersPermission != null
                && this.player.hasPermission(pickupOthersPermission)) {
            isAdditionalLore = true;
        }

        List<ActiveGenerator> pageItems = this.pagination.getItems(this.pagination.currentPage);
        for (int i = 0; i < pageItems.size(); i++) {
            ActiveGenerator active = pageItems.get(i);
            if (active == null || active.getGenerator() == null || active.getLocation() == null) {
                continue;
            }
            Integer slot = slots.get(i);
            String worldName = active.getLocation().getWorld() != null
                    ? active.getLocation().getWorld().getName()
                    : "unknown";

            ItemBuilder builder = new ItemBuilder(active.getGenerator().createItem(1));
            if (isAdditionalLore) builder.addLore(additionalLore);
            builder.placeholder(new Placeholder()
                    .add("{x}", Common.digits(active.getLocation().getBlockX()))
                    .add("{y}", Common.digits(active.getLocation().getBlockY()))
                    .add("{z}", Common.digits(active.getLocation().getBlockZ()))
                    .add("{world}", worldName));

            this.setItem(slot, builder.build(), event -> {
                if (NextGens.STOPPING) return;
                String permission = this.player.getUniqueId().equals(active.getOwner())
                        ? config.getString("pickup-own") : config.getString("pickup-others");
                if (permission == null || !this.player.hasPermission(permission)) return;

                FileConfiguration mainConfig = NextGens.DEFAULT_CONFIG.getConfig();
                if (!mainConfig.getBoolean("broken-pickup") && active.isCorrupted()) {
                    NextGens.DEFAULT_CONFIG.sendMessage(this.player, "messages.pickup-broken");
                    Utils.bassSound(this.player);
                    return;
                }

                synchronized (this.generatorManager) {
                    if (!mainConfig.getBoolean("broken-pickup") && active.isCorrupted()) {
                        NextGens.DEFAULT_CONFIG.sendMessage(this.player, "messages.pickup-broken");
                        Utils.bassSound(this.player);
                        return;
                    }
                    if (!this.generatorManager.unregisterGenerator(active)) {
                        this.setAllItems();
                        return;
                    }
                    this.generatorManager.clearGeneratorBlock(active.getLocation());
                }
                // give the item to the player
                NextGens.getInstance().getRefundManager().giveGeneratorItems(this.player, active.getGenerator(), 1);
                // add visual action from main config.yml rather than view_gui.yml
                Player owner = Bukkit.getPlayer(active.getOwner());
                if (owner != null) {
                    VisualAction.send(owner, mainConfig, "generator-break-options", new Placeholder()
                            .add("{gen}", active.getGenerator().displayName())
                            .add("{current}", this.generatorManager.getGeneratorCount(owner))
                            .add("{max}", this.userManager.getMaxSlot(owner)));
                }
                // play click button sound
                Sound clickSound = XSound.UI_BUTTON_CLICK.get();
                if (clickSound != null) {
                    this.player.playSound(this.player.getLocation(), clickSound, 1.0f, 1.0f);
                }

                // update the gui
                this.setAllItems();
            });
        }

        if (config.isConfigurationSection("items")) {
            for (String key : config.getConfigurationSection("items").getKeys(false)) {
                ItemStack stack = ItemBuilder.fromConfig(this.player, config, "items." + key).build();
                String type = config.getString("items." + key + ".type", "dummy");
                List<String> commands = config.getStringList("items." + key + ".commands");
                List<Integer> itemSlots = config.getIntegerList("items." + key + ".slots");
                // set the item
                this.setItems(Utils.convertListToIntArray(itemSlots), stack, event -> {
                    // execute commands
                    commands.forEach(command -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command
                            .replace("{player}", this.player.getName())));

                    // check the type
                    if (type.equalsIgnoreCase("next_page")) {
                        if (this.pagination == null || !this.pagination.hasNextPage()) return;
                        this.pagination.currentPage++;
                        this.setAllItems();
                        return;
                    }

                    if (type.equalsIgnoreCase("previous_page")) {
                        if (this.pagination == null || !this.pagination.hasPreviousPage()) return;
                        this.pagination.currentPage--;
                        this.setAllItems();
                    }

                });
            }
        }

    }

}
