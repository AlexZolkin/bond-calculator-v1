package com.oz.bc_service.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class AvailableBonds {
    private static final Map<String, Bond> BONDS = Map.of(
            "UA0001", new Bond("UA0001",
                    "war bond 1",
                    BigDecimal.valueOf(0.178),
                    BigDecimal.valueOf(1000),
                    LocalDate.of(2025, 6, 5), 3, 2),
            "UA0002", new Bond("UA0002",
                    "war bond 2",
                    BigDecimal.valueOf(0.15),
                    BigDecimal.valueOf(1000),
                    LocalDate.of(2025, 1, 10), 2, 2),
            "UA0003", new Bond("UA0003",
                    "war bond 3",
                    BigDecimal.valueOf(0.182),
                    BigDecimal.valueOf(1000), LocalDate.of(2025, 12, 1), 10, 2)
    );

    public static Optional<Bond> getBond(String bondId) {
        return Optional.ofNullable(BONDS.get(bondId));
    }
}
