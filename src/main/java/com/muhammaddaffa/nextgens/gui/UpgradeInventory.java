package com.muhammaddaffa.nextgens.gui;

import com.muhammaddaffa.mdlib.fastinv.FastInv;
import com.muhammaddaffa.mdlib.hooks.VaultEconomy;
import com.muhammaddaffa.mdlib.utils.*;
import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.generators.ActiveGenerator;
import com.muhammaddaffa.nextgens.generators.Generator;
import com.muhammaddaffa.nextgens.generators.listeners.helpers.GeneratorUpdateHelper;
import com.muhammaddaffa.nextgens.generators.managers.GeneratorManager;
import com.muhammaddaffa.nextgens.users.UserManager;
import com.muhammaddaffa.nextgens.utils.*;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;

import java.util.List;

public class UpgradeInventory extends FastInv {

    private final Player player;
    private final ActiveGenerator active;
    private final Generator generator;
    private final Generator nextGenerator;
    private final GeneratorManager generatorManager;
    private final UserManager userManager;

    public UpgradeInventory(Player player, ActiveGenerator active, Generator generator, Generator nextGenerator,
                            GeneratorManager generatorManager, UserManager userManager) {
        super(NextGens.UPGRADE_GUI_CONFIG.getInt("size"),
                Common.color(NextGens.UPGRADE_GUI_CONFIG.getString("title", "")));
        this.player = player;
        this.active = active;
        this.generator = generator;
        this.nextGenerator = nextGenerator;
        this.generatorManager = generatorManager;
        this.userManager = userManager;

        this.setAcceptButton();
        this.setCancelButton();
        this.setDisplayButton();
    }

    private void setDisplayButton() {
        // get the slots
        List<Integer> slots = NextGens.UPGRADE_GUI_CONFIG.getIntegerList("display-slots");
        // set the item
        if (this.nextGenerator == null) {
            this.setNoUpgradeButton(slots);
            return;
        }
        // if player has enough money
        if (VaultEconomy.getBalance(this.player) >= this.generator.cost()) {
            this.setUpgradeButton(slots);
        } else {
            this.setNoMoneyButton(slots);
        }
    }

    private void setUpgradeButton(List<Integer> slots) {
        FileConfiguration config = NextGens.UPGRADE_GUI_CONFIG.getConfig();
        // Get the desired variables
        String displayName = config.getString("display-enough-money.display-name", "");
        List<String> lore = config.getStringList("display-enough-money.lore");

        // Parse PlaceholderAPI for the viewing player only when installed
        displayName = applyPlaceholders(this.player, displayName);
        lore = applyPlaceholders(this.player, lore);

        // build the item
        ItemBuilder builder = new ItemBuilder(this.generator.item().getType())
                .name(displayName)
                .customModelData(config.getInt("display-enough-money.custom-model-data"))
                .lore(lore)
                .flags(ItemFlag.values())
                .placeholder(new Placeholder()
                        .add("{current}", this.generator.displayName())
                        .add("{speed}", this.generator.interval())
                        .add("{corruption}", Common.digits(this.generator.corruptChance()))
                        .add("{repair}", Common.digits(this.generator.fixCost()))
                        .add("{next}", this.nextGenerator.displayName())
                        .add("{next_speed}", this.nextGenerator.interval())
                        .add("{next_corruption}", Common.digits(this.nextGenerator.corruptChance()))
                        .add("{next_repair}", Common.digits(this.nextGenerator.fixCost()))
                        .add("{cost}", Common.digits(this.generator.cost()))
                        .add("{balance}", Common.digits(VaultEconomy.getBalance(this.player))));

        // set the item
        this.setItems(slots, builder.build(), event -> {
            GeneratorUpdateHelper.upgradeGenerator(player, active, generator, nextGenerator);
            this.player.closeInventory();
        });
    }

    private void setNoMoneyButton(List<Integer> slots) {
        FileConfiguration config = NextGens.UPGRADE_GUI_CONFIG.getConfig();
        // build the item
        String displayName = config.getString("display-no-money.display-name", "");
        List<String> lore = config.getStringList("display-no-money.lore");

        // Parse PlaceholderAPI for the viewing player only when installed
        displayName = applyPlaceholders(this.player, displayName);
        lore = applyPlaceholders(this.player, lore);

        ItemBuilder builder = new ItemBuilder(this.generator.item().getType())
                .name(displayName)
                .customModelData(config.getInt("display-no-money.custom-model-data"))
                .lore(lore)
                .flags(ItemFlag.values())
                .placeholder(new Placeholder()
                        .add("{current}", this.generator.displayName())
                        .add("{speed}", this.generator.interval())
                        .add("{corruption}", Common.digits(this.generator.corruptChance()))
                        .add("{repair}", Common.digits(this.generator.fixCost()))
                        .add("{next}", this.nextGenerator.displayName())
                        .add("{next_speed}", this.nextGenerator.interval())
                        .add("{next_corruption}", Common.digits(this.nextGenerator.corruptChance()))
                        .add("{next_repair}", Common.digits(this.nextGenerator.fixCost()))
                        .add("{cost}", Common.digits(this.generator.cost()))
                        .add("{balance}", Common.digits(VaultEconomy.getBalance(this.player))));

        // set the item
        this.setItems(Utils.convertListToIntArray(slots), builder.build(), event -> {
            NextGens.DEFAULT_CONFIG.sendMessage(this.player, "messages.not-enough-money", new Placeholder()
                    .add("{money}", Common.digits(VaultEconomy.getBalance(this.player)))
                    .add("{upgradecost}", Common.digits(this.generator.cost()))
                    .add("{remaining}", Common.digits(VaultEconomy.getBalance(this.player) - this.generator.cost())));
            // play bass sound
            Utils.bassSound(this.player);
            // close the gui
            this.player.closeInventory();
        });
    }

    private void setNoUpgradeButton(List<Integer> slots) {
        ItemBuilder builder = ItemBuilder.fromConfig(this.player, NextGens.UPGRADE_GUI_CONFIG.getConfig(), "no-upgrade-button");
        if (builder == null) {
            return;
        }
        this.setItems(Utils.convertListToIntArray(slots), builder.build());
    }

    private void setAcceptButton() {
        FileConfiguration config = NextGens.UPGRADE_GUI_CONFIG.getConfig();
        // get the slots
        List<Integer> slots = config.getIntegerList("confirm-slots");
        // create the item
        ItemBuilder builder = ItemBuilder.fromConfig(this.player, config, "confirm-button");
        if (builder == null) {
            return;
        }
        // set the item
        this.setItems(Utils.convertListToIntArray(slots), builder.build(), event -> {
            GeneratorUpdateHelper.upgradeGenerator(player, active, generator, nextGenerator);
            this.player.closeInventory();
        });
    }

    private void setCancelButton() {
        FileConfiguration config = NextGens.UPGRADE_GUI_CONFIG.getConfig();
        // get the slots
        List<Integer> slots = config.getIntegerList("cancel-slots");
        // create the item
        ItemBuilder builder = ItemBuilder.fromConfig(this.player, config, "cancel-button");
        if (builder == null) {
            return;
        }
        // set the item
        this.setItems(Utils.convertListToIntArray(slots), builder.build(), event -> {
            // close the inventory
            this.player.closeInventory();
        });
    }

    private static boolean isPlaceholderApiEnabled() {
        return Bukkit.getServer() != null && Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI");
    }

    private static String applyPlaceholders(Player player, String text) {
        if (text == null || text.isEmpty() || !isPlaceholderApiEnabled()) {
            return text == null ? "" : text;
        }
        return PapiHook.apply(player, text);
    }

    private static List<String> applyPlaceholders(Player player, List<String> lines) {
        if (lines == null || lines.isEmpty() || !isPlaceholderApiEnabled()) {
            return lines == null ? List.of() : lines;
        }
        return PapiHook.apply(player, lines);
    }

    // Isolated so servers without PlaceholderAPI never resolve its classes.
    private static final class PapiHook {
        private static String apply(Player player, String text) {
            return me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(player, text);
        }

        private static List<String> apply(Player player, List<String> lines) {
            return me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(player, lines);
        }
    }

}
