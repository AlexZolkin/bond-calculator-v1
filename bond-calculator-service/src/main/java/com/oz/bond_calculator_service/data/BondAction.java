package com.oz.bond_calculator_service.data;
import java.math.BigDecimal;
import java.time.LocalDate;

public record BondAction(LocalDate date,
                         ActionType actionType,
                         Integer currentBonds,
                         BigDecimal currentBalance,
                         BigDecimal actionAmount) {
}
