package com.oz.bc_service.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.oz.bc_service.BondAction;
import com.oz.bc_service.model.Bond;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class BondCalculationServiceTest {

    private final BondCalculationService service = new BondCalculationService();

    @Test
    void shouldCalculateBondPaymentDates() {
        List<LocalDate> result = service.getPaymentDatesAfterDate(new Bond(null, null, null,
                        null, LocalDate.of(2025, 1, 2), 5, 2),
                LocalDate.of(2025, 8, 1));
        List<LocalDate> expected = Stream.of(
                LocalDate.of(2026, 1, 2),
                LocalDate.of(2026, 7, 2),
                LocalDate.of(2027, 1, 2),
                LocalDate.of(2027, 7, 2),
                LocalDate.of(2028, 1, 2),
                LocalDate.of(2028, 7, 2),
                LocalDate.of(2029, 1, 2),
                LocalDate.of(2029, 7, 2),
                LocalDate.of(2030, 1, 2)
        ).filter(pd -> !LocalDate.now().isAfter(pd)).toList();
        assertIterableEquals(expected, result);
    }

    @Test
    void shouldCalculateTotalInvested() {
        BigDecimal result = service.getTotalInvested(new Bond(null, null, null,
                        null, LocalDate.now().minusMonths(1), 5, 2),
                BigDecimal.valueOf(10000), BigDecimal.valueOf(1000));
        assertEquals(BigDecimal.valueOf(69000).setScale(2, RoundingMode.DOWN), result);
    }

    @Test
    void shouldAdjustBondPriceWithTime() {
        BigDecimal result = service.adjustBondPrice(new Bond(null, null, BigDecimal.valueOf(0.15),
                BigDecimal.valueOf(1000), LocalDate.now().minusMonths(1), 5, 2), LocalDate.now());
        assertTrue(BigDecimal.valueOf(1010).compareTo(result) < 0);
        assertTrue(BigDecimal.valueOf(1014).compareTo(result) > 0);
    }

    @Test
    void shouldFindFutureDividendDateWithinMonth() {
        LocalDate runningDate = LocalDate.of(2025, 2, 2);

        LocalDate futureDividendDate = LocalDate.of(2025, 2, 4);
        LocalDate currentDividendDate = LocalDate.of(2025, 2, 2);
        LocalDate pastDividendDate = LocalDate.of(2025, 2, 1);

        service.findDividendWithinMonth(runningDate, List.of(futureDividendDate, pastDividendDate))
                .ifPresentOrElse(date -> assertEquals(futureDividendDate, date), Assertions::fail);
        assertTrue(service.findDividendWithinMonth(runningDate, List.of(pastDividendDate)).isEmpty());
        service.findDividendWithinMonth(runningDate, List.of(futureDividendDate, currentDividendDate))
                .ifPresentOrElse(date -> assertEquals(currentDividendDate, date), Assertions::fail);


    }

    @Test
    void shouldCalculateActionsForBond() throws JsonProcessingException {
        List<BondAction> result = service.calculateBondActions(new Bond(
                "ANY BOND_ID",
                "TEST BOND 1",
                BigDecimal.valueOf(0.178),
                BigDecimal.valueOf(1000),
                LocalDate.of(2025, 1, 1),
                2,
                2
        ), BigDecimal.valueOf(75000), BigDecimal.valueOf(1000));;
        System.out.println(new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
                .writeValueAsString(result));
    }
}