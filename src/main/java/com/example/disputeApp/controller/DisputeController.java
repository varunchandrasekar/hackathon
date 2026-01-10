package com.example.disputeApp.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.disputeApp.dto.DisputeRequest;
import com.example.disputeApp.entity.Dispute;
import com.example.disputeApp.service.DisputeService;

@RestController
@RequestMapping("/disputes")
public class DisputeController {

    private final DisputeService service;

    public DisputeController(DisputeService service) {
        this.service = service;
    }

    @PostMapping
    public Dispute create(@RequestBody DisputeRequest req) {
        return service.createDispute(
        		
                req.getCustomerId(),
                req.getTxnId(),
                req.getType(),
                req.getAmount()
        );
    }

    @PostMapping("/{id}/decision")
    public void decide(@PathVariable Long id,
                       @RequestParam String decision) {
        service.decide(id, decision);
    }

    @PostMapping("/{id}/refund")
    public void refund(@PathVariable Long id) {
        service.issueRefund(id);
    }
}
