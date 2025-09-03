package com.oz.bond_calculator_service.service;

import com.oz.bond_calculator_service.BondAction;
import com.oz.bond_calculator_service.BondActionResponse;
import com.oz.bond_calculator_service.BondActionRequest;
import org.springframework.stereotype.Service;

import java.util.LinkedList;
import java.util.List;

@Service
public class BondCalculationService {


    public BondActionResponse calculateBondInvestment(BondActionRequest request) {
        List<BondAction> bondActions = new LinkedList<>();
        BondAction.createInitialTick(request.startDate(), request.initial()).ifPresent(bondActions::add);


    }
}
