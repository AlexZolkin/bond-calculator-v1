package com.oz.bc_service.service;

import com.oz.bc_service.BondAction;
import com.oz.bc_service.BondActionResponse;
import com.oz.bc_service.BondRequest;
import com.oz.bc_service.OperationType;
import com.oz.bc_service.model.AvailableBonds;
import com.oz.bc_service.model.Bond;
import com.oz.bc_service.utils.TimeUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@Service
public class BondCalculationService {

    public BondActionResponse calculateBondInvestment(BondRequest request) {
        Bond bond = AvailableBonds.getBond(request.bondId()).orElseThrow();
        List<BondAction> bondActions = calculateBondActions(bond, request.initial(), request.monthly()).stream()
                .sorted(Comparator.comparing(BondAction::date))
                .toList();
        BondAction lastBondAction = bondActions.getLast();

        BigDecimal totalCapital = calculateTotalCapital(bond.bondBasePrice(),
                BigDecimal.valueOf(lastBondAction.currentBonds()), lastBondAction.currentBalance());
        BigDecimal totalDividendsPayed = calculateOperationTypeSum(bondActions, OperationType.DIVIDEND_PAYMENT);
        BigDecimal totalInvested = calculateTotalInvested(bondActions, request.initial());

        return new BondActionResponse(bondActions, totalCapital, totalDividendsPayed, totalInvested, request, bond);

    }

    protected List<BondAction> calculateBondActions(Bond bond, BigDecimal initial, BigDecimal monthly) {
        LocalDate initialDate = LocalDate.now();

        List<LocalDate> datesToIterate = iterableByMonth(initialDate, getBondEndDate(bond), 1);
        List<LocalDate> paymentDates = getPaymentDatesAfterDate(bond, initialDate);
        List<BondAction> actions = new LinkedList<>();
        actions.add(BondAction.createInitialState(initial));
        BondAction.createBondPurchaseTick(actions.getFirst(), adjustBondPrice(bond, initialDate), initialDate).ifPresent(actions::add);

        for (LocalDate runningDate : datesToIterate) {
            BondAction.createMonthTick(actions.getLast(), runningDate, monthly).ifPresent(actions::add);

            Optional<LocalDate> dividendDate = findDividendWithinMonth(runningDate, paymentDates);
            dividendDate.ifPresent(pd -> actions.add(BondAction.createDividendTick(actions.getLast(), bond, pd)));

            BondAction.createBondPurchaseTick(
                            actions.getLast(),
                            adjustBondPrice(bond, dividendDate.orElse(runningDate)),
                            dividendDate.orElse(runningDate))
                    .ifPresent(actions::add);
        }

        return actions;
    }

    protected BigDecimal calculateTotalCapital(BigDecimal bondBasePrice, BigDecimal bondCount, BigDecimal leftoverBalance) {
        return bondBasePrice.multiply(bondCount).add(leftoverBalance).setScale(2, RoundingMode.DOWN);
    }

    protected BigDecimal calculateTotalInvested(List<BondAction> bondActions, BigDecimal initial) {
        return calculateOperationTypeSum(bondActions, OperationType.MONTH_TICK).add(initial).setScale(2, RoundingMode.DOWN);
    }

    protected List<LocalDate> getPaymentDatesAfterDate(Bond bond, LocalDate date) {
        LocalDate bondEndDate = bond.creationDate().plusYears(bond.termInYears());
        LocalDate firstPaymentDate = bond.creationDate().plusMonths(bond.paymentPeriodInMonths());
        return Stream.concat(
                        iterableByMonth(firstPaymentDate, bondEndDate, bond.paymentPeriodInMonths()).stream(),
                        Stream.of(bondEndDate)
                )
                .filter(paymentDate -> TimeUtils.isBeforeOrEqual(date, paymentDate))
                .toList();
    }

    protected BigDecimal getTotalInvested(Bond bond, BigDecimal invested, BigDecimal monthly) {
        LocalDate endDate = bond.creationDate().plusYears(bond.termInYears());
        long numOfMonthlyPayments = ChronoUnit.MONTHS.between(LocalDate.now(), endDate);
        return invested.add(BigDecimal.valueOf(numOfMonthlyPayments).multiply(monthly)).setScale(2, RoundingMode.DOWN);
    }

    protected BigDecimal adjustBondPrice(Bond bond, LocalDate currentDate) {
        List<LocalDate> paymentDates = getPaymentDatesAfterDate(bond, currentDate);
        LocalDate nextPaymentDate = paymentDates.stream().findFirst().orElseThrow();
        LocalDate lastPaymentDate = nextPaymentDate.minusMonths(bond.paymentPeriodInMonths());
        long daysBetweenPayments = ChronoUnit.DAYS.between(lastPaymentDate, nextPaymentDate);
        long daysFromLastPayment = currentDate.isEqual(nextPaymentDate) ? 0L : ChronoUnit.DAYS.between(lastPaymentDate, currentDate);
        BigDecimal bondFill = BigDecimal.valueOf(daysFromLastPayment).divide(BigDecimal.valueOf(daysBetweenPayments), 2, RoundingMode.DOWN);
        BigDecimal effectiveInterestForDividend = bond.bondInterest().divide(BigDecimal.valueOf(bond.frequency()));
        BigDecimal partialBondPriceIncrease = effectiveInterestForDividend.multiply(bond.bondBasePrice()).multiply(bondFill);
        return bond.bondBasePrice().add(partialBondPriceIncrease).setScale(2, RoundingMode.DOWN);
    }

    protected Optional<LocalDate> findDividendWithinMonth(LocalDate runningDate, List<LocalDate> paymentDates) {
        return paymentDates.stream()
                .filter(pd -> ChronoUnit.MONTHS.between(runningDate, pd) == 0)
                .filter(pd -> pd.isEqual(runningDate) || pd.isAfter(runningDate))
                .min(Comparator.comparing(LocalDate::getDayOfMonth));
    }

    private LocalDate getBondEndDate(Bond bond) {
        return bond.creationDate().plusYears(bond.termInYears());
    }

    private BigDecimal calculateOperationTypeSum(List<BondAction> bondActions, OperationType operationType) {
        return bondActions.stream()
                .filter(ba -> ba.operationType() == operationType)
                .map(BondAction::operationAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<LocalDate> iterableByMonth(LocalDate startDate, LocalDate endDate, Integer monthPeriod) {
        return startDate.datesUntil(endDate, Period.ofMonths(monthPeriod)).toList();
    }
}
