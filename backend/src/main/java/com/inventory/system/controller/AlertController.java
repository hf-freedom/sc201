package com.inventory.system.controller;

import com.inventory.system.model.ReplenishmentAlert;
import com.inventory.system.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {
    
    @Autowired
    private InventoryService service;
    
    @GetMapping
    public List<ReplenishmentAlert> getAll() {
        return service.getAllReplenishmentAlerts();
    }
    
    @PostMapping("/check")
    public List<ReplenishmentAlert> check() {
        return service.checkAndGenerateReplenishmentAlerts();
    }
}
