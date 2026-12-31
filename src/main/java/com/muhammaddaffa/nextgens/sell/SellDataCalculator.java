package com.muhammaddaffa.nextgens.sell;

import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.sell.multipliers.SellMultiplierProvider;
import com.muhammaddaffa.nextgens.sellwand.models.SellwandData;
import com.muhammaddaffa.nextgens.users.models.User;
import com.muhammaddaffa.nextgens.utils.SellData;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.math.BigDecimal;
import java.util.List;

public class SellDataCalculator {

    public static SellData calculateSellData(Player player, User user, SellwandData sellwand, double totalValue, int totalItems) {
        FileConfiguration config = NextGens.DEFAULT_CONFIG.getConfig();
        boolean limitEnabled = config.getBoolean("player-multiplier-limit.enabled");
        double limit = config.getDouble("player-multiplier-limit.limit");

        BigDecimal totalMultiplier = resolveTotalMultiplierDecimal(
                NextGens.getInstance().getMultiplierRegistry().getMultipliers(),
                player, user, sellwand, limitEnabled, limit
        );

        double finalAmount = calculateFinalAmount(totalValue, totalMultiplier);
        return new SellData(user, finalAmount, totalItems, totalMultiplier.doubleValue(), sellwand);
    }

    public static double resolveTotalMultiplier(Player player, User user, SellwandData sellwand) {
        FileConfiguration config = NextGens.DEFAULT_CONFIG.getConfig();
        boolean limitEnabled = config.getBoolean("player-multiplier-limit.enabled");
        double limit = config.getDouble("player-multiplier-limit.limit");

        return resolveTotalMultiplierDecimal(
                NextGens.getInstance().getMultiplierRegistry().getMultipliers(),
                player, user, sellwand, limitEnabled, limit
        ).doubleValue();
    }

    static BigDecimal resolveTotalMultiplierDecimal(List<SellMultiplierProvider> providers,
                                                    Player player, User user, SellwandData sellwand,
                                                    boolean limitEnabled, double limit) {
        BigDecimal totalMultiplier = BigDecimal.ZERO;
        boolean hasMultiplier = false;

        for (SellMultiplierProvider provider : providers) {
            double multiplier = provider.getMultiplier(player, user, sellwand);
            if (Double.isFinite(multiplier) && multiplier > 0) {
                totalMultiplier = totalMultiplier.add(BigDecimal.valueOf(multiplier));
                hasMultiplier = true;
            }
        }

        // Preserve default 1.0x payout when no multiplier provider is active (all return 0).
        if (!hasMultiplier) {
            totalMultiplier = BigDecimal.ONE;
        }

        if (limitEnabled && Double.isFinite(limit) && limit >= 0) {
            BigDecimal maxMultiplier = BigDecimal.valueOf(limit);
            if (totalMultiplier.compareTo(maxMultiplier) > 0) {
                totalMultiplier = maxMultiplier;
            }
        }

        return totalMultiplier;
    }

    static double calculateFinalAmount(double baseAmount, BigDecimal totalMultiplier) {
        if (!Double.isFinite(baseAmount) || baseAmount <= 0 || totalMultiplier == null || totalMultiplier.signum() <= 0) {
            return 0.0;
        }
        return BigDecimal.valueOf(baseAmount).multiply(totalMultiplier).doubleValue();
    }

    static double calculateFinalAmount(double baseAmount, double totalMultiplier) {
        if (!Double.isFinite(totalMultiplier) || totalMultiplier <= 0) {
            return 0.0;
        }
        return calculateFinalAmount(baseAmount, BigDecimal.valueOf(totalMultiplier));
    }

}
