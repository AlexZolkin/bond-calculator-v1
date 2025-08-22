package com.oz.bc_service;

import com.oz.bc_service.service.BondCalculationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bonds")
@RequiredArgsConstructor
public class BondsController {

    private final BondCalculationService bondCalculationService;

    @PostMapping
    ResponseEntity<BondActionResponse> calculate(@RequestBody BondRequest request) {
        return ResponseEntity.ok(bondCalculationService.calculateBondInvestment(request));
    }
}
