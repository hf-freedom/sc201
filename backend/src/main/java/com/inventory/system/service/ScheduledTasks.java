package com.inventory.system.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ScheduledTasks {
    
    @Autowired
    private InventoryService inventoryService;
    
    @Scheduled(fixedRate = 30000)
    public void checkReplenishment() {
        inventoryService.checkAndGenerateReplenishmentAlerts();
    }
    
    @Scheduled(fixedRate = 60000)
    public void checkStaleTransfers() {
        inventoryService.checkStaleTransferOrders();
    }
}
