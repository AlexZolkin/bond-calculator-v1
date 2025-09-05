package com.oz.bond_calculator_service.data;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

@Valid
public record BondActionRequest(BigDecimal initial,
                                BigDecimal monthly,
                                BigDecimal basePrice,
                                BigDecimal coupon,
                                @NotNull(message = "'issued' date is required")
                                LocalDate issued,
                                @NotNull(message = "'interval' is required")
                                @Positive(message = "'interval' must be positive")
                                Integer interval,
                                @NotNull(message = "'couponQt' is required")
                                @Positive(message = "'couponQt' must be positive")
                                Integer couponQt,
                                @NotNull(message = "'start' date is required")
                                LocalDate start) {

    @AssertTrue(message = "Either 'initial' or 'monthly' should be provided and positive")
    public  boolean isValidInvestmentAmount() {
        boolean isInitialEmpty = initial == null || BigDecimal.ZERO.compareTo(initial) == 0;
        boolean isMonthlyEmpty = monthly == null || BigDecimal.ZERO.compareTo(monthly) == 0;
        boolean isInitialValid = !isInitialEmpty && initial.compareTo(BigDecimal.ZERO) > 0;
        boolean isMonthlyValid = !isMonthlyEmpty && monthly.compareTo(BigDecimal.ZERO) > 0;

        return (isInitialValid && isMonthlyEmpty) ||
                (isMonthlyValid && isInitialEmpty) ||
                (isInitialValid && isMonthlyValid);
    }

    @AssertTrue(message = "'basePrice' should be provided and positive")
    public boolean isValidBasePrice() {
        return basePrice != null && basePrice.compareTo(BigDecimal.ZERO) > 0;
    }

    @AssertTrue(message = "'coupon' should be provided and positive")
    public boolean isValidCoupon() {
        return coupon != null && coupon.compareTo(BigDecimal.ZERO) > 0;
    }
}
