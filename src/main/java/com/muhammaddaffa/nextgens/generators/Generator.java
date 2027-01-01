package com.muhammaddaffa.nextgens.generators;

import com.muhammaddaffa.mdlib.utils.ItemBuilder;
import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.requirements.GensRequirement;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.RandomAccess;
import java.util.concurrent.ThreadLocalRandom;

public record Generator(
        String id,
        String displayName,
        double interval,
        ItemStack item,
        List<Drop> drops,
        String nextTier,
        double cost,
        boolean corrupted,
        double fixCost,
        double corruptChance,
        Boolean onlineOnly,
        List<GensRequirement> placeRequirements,
        List<GensRequirement> upgradeRequirements
) {

    /**
     * Wraps a drop list in a mutable {@link RandomAccess} list backed by a precomputed
     * cumulative-weight table so {@link #getRandomDrop()} performs zero heap allocations.
     */
    public static List<Drop> wrapDrops(List<Drop> drops) {
        if (drops instanceof WeightedDropList) {
            return drops;
        }
        return new WeightedDropList(drops == null ? List.of() : drops);
    }

    public List<String> checkRequirements(Player player, List<GensRequirement> requirements) {
        List<String> messages = new ArrayList<>();
        for (GensRequirement requirement : requirements) {
            if (!requirement.isSuccessful(player)) {
                messages.add(requirement.getMessage());
            }
        }
        return messages;
    }

    public Drop getRandomDrop() {
        if (drops == null || drops.isEmpty()) {
            return null;
        }
        if (drops instanceof WeightedDropList weighted) {
            return weighted.pickRandom();
        }
        // Allocation-free two-pass fallback for Generator instances constructed outside wrapDrops.
        double totalWeight = 0.0;
        Drop lastPositive = null;
        int positiveCount = 0;
        for (int i = 0, size = drops.size(); i < size; i++) {
            Drop drop = drops.get(i);
            if (drop == null) {
                continue;
            }
            double weight = drop.chance();
            if (!Double.isFinite(weight) || weight <= 0.0) {
                continue;
            }
            double nextTotal = totalWeight + weight;
            if (!Double.isFinite(nextTotal)) {
                continue;
            }
            totalWeight = nextTotal;
            lastPositive = drop;
            positiveCount++;
        }
        if (positiveCount == 0 || totalWeight <= 0.0) {
            return null;
        }
        if (positiveCount == 1) {
            return lastPositive;
        }
        double roll = ThreadLocalRandom.current().nextDouble(totalWeight);
        double cumulative = 0.0;
        for (int i = 0, size = drops.size(); i < size; i++) {
            Drop drop = drops.get(i);
            if (drop == null) {
                continue;
            }
            double weight = drop.chance();
            if (!Double.isFinite(weight) || weight <= 0.0) {
                continue;
            }
            double nextTotal = cumulative + weight;
            if (!Double.isFinite(nextTotal)) {
                continue;
            }
            cumulative = nextTotal;
            if (roll < cumulative) {
                return drop;
            }
        }
        return lastPositive;
    }

    @Nullable
    public Drop getDrop(String id) {
        return this.drops.stream()
                .filter(drop -> drop.id().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    public ItemStack createItem(int amount) {
        ItemBuilder builder = new ItemBuilder(this.item().clone());
        // apply data to the item
        builder.pdc(NextGens.generator_id, this.id());
        // set the amount
        ItemStack stack = builder.build();
        stack.setAmount(Math.max(1, amount));

        return stack;
    }

    public void addDrop(Drop drop) {
        this.drops.add(drop);
    }

    private static final class WeightedDropList extends AbstractList<Drop> implements RandomAccess {

        private final ArrayList<Drop> backing;
        private volatile DropTable table;

        private WeightedDropList(List<Drop> source) {
            this.backing = new ArrayList<>(source);
            this.table = DropTable.from(this.backing);
        }

        private Drop pickRandom() {
            return this.table.pickRandom();
        }

        @Override
        public Drop get(int index) {
            synchronized (this) {
                return this.backing.get(index);
            }
        }

        @Override
        public int size() {
            synchronized (this) {
                return this.backing.size();
            }
        }

        @Override
        public void add(int index, Drop element) {
            synchronized (this) {
                this.backing.add(index, element);
                this.modCount++;
                this.table = DropTable.from(this.backing);
            }
        }

        @Override
        public Drop set(int index, Drop element) {
            synchronized (this) {
                Drop previous = this.backing.set(index, element);
                this.table = DropTable.from(this.backing);
                return previous;
            }
        }

        @Override
        public Drop remove(int index) {
            synchronized (this) {
                Drop removed = this.backing.remove(index);
                this.modCount++;
                this.table = DropTable.from(this.backing);
                return removed;
            }
        }
    }

    private static final class DropTable {

        private static final DropTable EMPTY = new DropTable(new Drop[0], new double[0], 0.0);
        private static final int LINEAR_SCAN_THRESHOLD = 8;

        private final Drop[] entries;
        private final double[] cumulativeWeights;
        private final double totalWeight;

        private DropTable(Drop[] entries, double[] cumulativeWeights, double totalWeight) {
            this.entries = entries;
            this.cumulativeWeights = cumulativeWeights;
            this.totalWeight = totalWeight;
        }

        private static DropTable from(List<Drop> drops) {
            int max = drops.size();
            if (max == 0) {
                return EMPTY;
            }
            Drop[] tempEntries = new Drop[max];
            double[] tempCumulative = new double[max];
            int count = 0;
            double total = 0.0;
            for (int i = 0; i < max; i++) {
                Drop drop = drops.get(i);
                if (drop == null) {
                    continue;
                }
                double weight = drop.chance();
                if (!Double.isFinite(weight) || weight <= 0.0) {
                    continue;
                }
                double nextTotal = total + weight;
                if (!Double.isFinite(nextTotal)) {
                    continue;
                }
                total = nextTotal;
                tempEntries[count] = drop;
                tempCumulative[count] = total;
                count++;
            }
            if (count == 0 || total <= 0.0) {
                return EMPTY;
            }
            Drop[] entries = count == max ? tempEntries : Arrays.copyOf(tempEntries, count);
            double[] cumulative = count == max ? tempCumulative : Arrays.copyOf(tempCumulative, count);
            return new DropTable(entries, cumulative, total);
        }

        private Drop pickRandom() {
            int len = this.entries.length;
            if (len == 0) {
                return null;
            }
            if (len == 1) {
                return this.entries[0];
            }
            double roll = ThreadLocalRandom.current().nextDouble(this.totalWeight);
            double[] cumulative = this.cumulativeWeights;
            if (len <= LINEAR_SCAN_THRESHOLD) {
                for (int i = 0; i < len; i++) {
                    if (roll < cumulative[i]) {
                        return this.entries[i];
                    }
                }
                return this.entries[len - 1];
            }
            int idx = Arrays.binarySearch(cumulative, roll);
            if (idx < 0) {
                idx = -idx - 1;
            } else {
                while (idx + 1 < len && cumulative[idx] <= roll) {
                    idx++;
                }
            }
            return idx < len ? this.entries[idx] : this.entries[len - 1];
        }
    }

}
