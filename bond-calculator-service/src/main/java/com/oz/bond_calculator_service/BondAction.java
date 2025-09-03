package com.oz.bond_calculator_service;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Optional;

public record BondAction(LocalDate date,
                         OperationType operationType,
                         Integer currentBonds,
                         BigDecimal currentLeftoverBalance,
                         BigDecimal operationAmount,
                         String operationDescription) {

    public static Optional<BondAction> createInitialTick(LocalDate date, BigDecimal initialInvestment) {
        return Optional.ofNullable(initialInvestment)
                .filter(investment -> investment.compareTo(BigDecimal.ZERO) > 0)
                .map(investment -> new BondAction(
                        date,
                        OperationType.INITIAL_STATE,
                        0,
                        investment,
                        investment,
                        "Adding initial investment of %s".formatted(investment))
                );
    }

    public static Optional<BondAction> createBondPurchaseTick(LocalDate date, BigDecimal bondCurrPrice, BondAction prevAction) {
        BigDecimal wholeBonds = prevAction.currentLeftoverBalance().divide(bondCurrPrice, 0, RoundingMode.DOWN);
        if (wholeBonds.compareTo(BigDecimal.ZERO) <= 0 || prevAction.operationType().equals(OperationType.BOND_PURCHASE)) {
            return Optional.empty();
        }
        BigDecimal bondPurchaseTotal = wholeBonds.multiply(bondCurrPrice).setScale(2, RoundingMode.DOWN);
        return Optional.of(new BondAction(
                date,
                OperationType.BOND_PURCHASE,
                prevAction.currentBonds() + wholeBonds.intValue(),
                prevAction.currentLeftoverBalance().subtract(bondPurchaseTotal).setScale(2, RoundingMode.DOWN),
                bondPurchaseTotal,
                "Purchased %s bonds for %s (%s per bond)".formatted(wholeBonds.intValue(), bondPurchaseTotal, bondCurrPrice.setScale(2, RoundingMode.DOWN))));
    }


}
