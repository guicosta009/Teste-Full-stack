package com.pd.factory.controller;

import com.pd.factory.dto.OptimalProductionResultDto;
import com.pd.factory.service.ProductionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/production")
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"})
public class ProductionController {

    private final ProductionService productionService;

    public ProductionController(ProductionService productionService) {
        this.productionService = productionService;
    }

    @GetMapping("/optimize")
    public ResponseEntity<OptimalProductionResultDto> calculateOptimalProduction() {
        OptimalProductionResultDto result = productionService.calculateOptimalProduction();
        return ResponseEntity.ok(result);
    }
}
