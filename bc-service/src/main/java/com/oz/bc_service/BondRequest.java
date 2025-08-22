package com.oz.bc_service;

import java.math.BigDecimal;

public record BondRequest(String bondId,
                          BigDecimal monthly,
                          BigDecimal initial) {
}
