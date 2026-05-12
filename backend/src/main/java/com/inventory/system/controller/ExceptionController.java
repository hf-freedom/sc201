package com.inventory.system.controller;

import com.inventory.system.dto.ResolveRequest;
import com.inventory.system.model.ExceptionTask;
import com.inventory.system.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exceptions")
public class ExceptionController {
    
    @Autowired
    private InventoryService service;
    
    @GetMapping
    public List<ExceptionTask> getAll() {
        return service.getAllExceptionTasks();
    }
    
    @PostMapping("/resolve")
    public ExceptionTask resolve(@RequestBody ResolveRequest request) {
        return service.resolveExceptionTask(request.getTaskId(), request.getResolution());
    }
}
