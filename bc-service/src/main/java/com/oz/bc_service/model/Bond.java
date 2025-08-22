package com.oz.bc_service.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Bond(
        String bondId,
        String bondName,
        BigDecimal bondInterest,
        BigDecimal bondBasePrice,
        LocalDate creationDate,
        Integer termInYears,
        Integer frequency
) {

    public Integer paymentPeriodInMonths() {
        return 12 / frequency;
    }
}
