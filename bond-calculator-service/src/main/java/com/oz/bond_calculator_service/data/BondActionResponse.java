package com.oz.bond_calculator_service.data;

import java.math.BigDecimal;
import java.util.List;

public record BondActionResponse(List<BondAction> bondActions,
                                 BigDecimal totalCapital,
                                 BigDecimal totalDividendsPayed,
                                 BigDecimal totalInvested,
                                 BondActionRequest initialRequest) {
}
