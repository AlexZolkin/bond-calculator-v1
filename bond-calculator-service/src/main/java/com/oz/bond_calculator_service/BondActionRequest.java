package com.oz.bond_calculator_service;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BondActionRequest(BigDecimal initial,
                                BigDecimal monthly,
                                BigDecimal bondBasePrice,
                                BigDecimal bondPayment,
                                LocalDate creationDate,
                                Integer couponInterval,
                                Integer numberOfIntervals,
                                LocalDate startDate) {
}
