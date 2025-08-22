package com.oz.bc_service;

import com.oz.bc_service.model.Bond;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Optional;

public record BondAction(LocalDate date,
                         OperationType operationType,
                         Integer currentBonds,
                         BigDecimal currentBalance,
                         BigDecimal operationAmount,
                         String operationDescription) {

    public static BondAction createInitialState(BigDecimal initialBalance) {
        BigDecimal initBalanceScaled = initialBalance.setScale(2, RoundingMode.DOWN);
        return new BondAction(
                LocalDate.now(),
                OperationType.INITIAL_STATE,
                0,
                initBalanceScaled,
                initBalanceScaled,
                String.format("Initial top-up of $%s", initBalanceScaled)
        );
    }

    public static Optional<BondAction> createMonthTick(BondAction prevAction, LocalDate date, BigDecimal monthly) {
        return Optional.ofNullable(monthly)
                .filter(m -> m.compareTo(BigDecimal.ZERO) > 0)
                .map(m -> m.setScale(2, RoundingMode.DOWN))
                .map(m -> new BondAction(
                        date,
                        OperationType.MONTH_TICK,
                        prevAction.currentBonds(),
                        prevAction.currentBalance().add(m),
                        m,
                        String.format("Monthly top-up of $%s", m)
                ));
    }

    public static BondAction createDividendTick(BondAction prevAction, Bond bond, LocalDate date) {
        BigDecimal effectiveInterestForDividend = bond.bondInterest()
                .divide(BigDecimal.valueOf(bond.frequency()));
        BigDecimal dividendAmount = effectiveInterestForDividend
                .multiply(bond.bondBasePrice())
                .multiply(BigDecimal.valueOf(prevAction.currentBonds()))
                .setScale(2, RoundingMode.DOWN);
        return new BondAction(
                date,
                OperationType.DIVIDEND_PAYMENT,
                prevAction.currentBonds(),
                prevAction.currentBalance().add(dividendAmount).setScale(2, RoundingMode.DOWN),
                dividendAmount,
                String.format("Dividend top-up of $%s", dividendAmount)
        );
    }

    public static Optional<BondAction> createBondPurchaseTick(BondAction prevAction, BigDecimal bondCurrPrice, LocalDate date) {
        BigDecimal wholeBonds = prevAction.currentBalance().divide(bondCurrPrice, RoundingMode.DOWN).setScale(0, RoundingMode.DOWN);
        if(wholeBonds.compareTo(BigDecimal.ZERO) <= 0) {
            return Optional.empty();
        }

        BigDecimal bondPurchaseTotal = wholeBonds.multiply(bondCurrPrice).setScale(2, RoundingMode.DOWN);
        return Optional.of(new BondAction(
                date,
                OperationType.BOND_PURCHASE,
                prevAction.currentBonds() + wholeBonds.intValue(),
                prevAction.currentBalance().subtract(bondPurchaseTotal),
                bondPurchaseTotal,
                String.format("Bond purchase total of $%s, num of bonds %s for price of $%s",
                        bondPurchaseTotal, wholeBonds, bondCurrPrice)
        ));
    }
}
