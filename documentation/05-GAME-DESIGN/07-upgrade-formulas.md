---
id: GD-007
title: Upgrade & Calculation Formulas
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/sell/SellDataCalculator.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/runnables/GeneratorTask.java
  - src/main/java/com/muhammaddaffa/nextgens/users/UserManager.java
  - src/main/java/com/muhammaddaffa/nextgens/utils/Utils.java
  - src/main/java/com/muhammaddaffa/nextgens/refund/RefundManager.java
related_documents:
  - 03-generator-balancing.md
  - 04-economy-balancing.md
---

# Exact Implemented Formulas

Every formula below is transcribed directly from Java source code (`VERIFIED`):

## 1. Sell Payout (`SellDataCalculator.java`)
$$M_{\text{raw}} = \sum_{p \in \text{providers},\; \text{finite}(p) \land p > 0} p \quad (\text{defaults to } 1.0 \text{ if no provider is active})$$
$$M = \begin{cases} \min(M_{\text{raw}}, L) & \text{if limit enabled and finite } L \ge 0 \\ M_{\text{raw}} & \text{otherwise} \end{cases}$$
$$\text{FinalAmount} = V \cdot M$$
*(Computed with `BigDecimal` for exact decimal precision; no `+1` offset and no artificial `1.0` floor — fixed in `1.3.7`.)*

## 2. Production Interval (`GeneratorTask.java:148-167`)
$$I_{\text{eff}} = I_{\text{base}} - \frac{I_{\text{base}} \cdot W_{\%}}{100} - \frac{I_{\text{base}} \cdot E_{\%}}{100}$$
where $I_{\text{base}}$ is parsed as `int` (`GeneratorManager.java:489`), $W_{\%}$ is `world-multipliers.<w>.speed-multiplier`, and $E_{\%}$ is active `GENERATOR_SPEED` event `percentage`. *(No floor clamp — can drop $\le 0$!)*

## 3. Drop Selection Weight (`Generator.java:54-68`)
Each drop is added `round(drop.chance())` times into a shuffled list; probability of drop $i$ is:
$$P(i) = \frac{\text{round}(c_i)}{\sum_j \text{round}(c_j)}$$

## 4. Generator Max Slot (`UserManager.java:78-105`)
$$S_{\text{base}} = \max\!\left(\text{defaultEnabled} ? \text{defaultAmt} : 0,\;\max \text{nextgens.max.}n\right)$$
$$S_{\text{final}} = \text{limitEnabled} ? \min(S_{\text{base}} + \text{bonus},\; \text{limit}) : S_{\text{base}} + \text{bonus}$$

## 5. Cashback Refund (`Utils.java:96`)
$$\text{Refund} = \frac{\text{Cost} \cdot P_{\text{event}}}{100}$$

## 6. Pending Refund Slots Needed (`RefundManager.java:196,204`)
$$\text{stackLimit} = \max(1, \min(\text{itemMaxStack}, \text{invMaxStack}))$$
$$\text{slots}_g = \left\lfloor\frac{\text{leftover}_g - 1}{\text{stackLimit}}\right\rfloor + 1$$

## 7. Corruption Wave Sample Size (`CorruptionTask.java:108-112`)
$$\text{totalInfected} = \left\lfloor\frac{\text{uncorruptedCount} \cdot \text{clamp}(0, 100, \text{percentage})}{100}\right\rfloor$$

## 8. Bulk Upgrade Display Cost (`UpgradeGensInventory.java:302-304`)
$$\text{totalCost} = \text{generator.cost()} \times \text{amount}$$
*(Single-step cost only — does not sum multi-tier chains.)*
