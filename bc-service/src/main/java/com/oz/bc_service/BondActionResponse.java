package com.oz.bc_service;

import com.oz.bc_service.model.Bond;

import java.math.BigDecimal;
import java.util.LinkedList;
import java.util.List;

public record BondActionResponse(List<BondAction> bondActions,
                                 BigDecimal totalCapital,
                                 BigDecimal totalDividendsPayed,
                                 BigDecimal totalInvested,
                                 BondRequest initialRequest,
                                 Bond bond) {
}
