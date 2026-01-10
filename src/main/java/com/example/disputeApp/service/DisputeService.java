package com.example.disputeApp.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.disputeApp.DisputeRuleConfig;
import com.example.disputeApp.entity.Customer;
import com.example.disputeApp.entity.Dispute;
import com.example.disputeApp.entity.DisputeEvent;
import com.example.disputeApp.entity.Refund;
import com.example.disputeApp.entity.Transaction;
import com.example.disputeApp.repository.DisputeEventRepository;
import com.example.disputeApp.repository.DisputeRepository;
import com.example.disputeApp.repository.RefundRepository;
import com.example.disputeApp.repository.TransactionRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class DisputeService {

    private final DisputeRepository disputeRepo;
    private final TransactionRepository txnRepo;
    private final DisputeEventRepository eventRepo;
    private final RefundRepository refundRepo;
    private final DisputeRuleConfig rules;

    public DisputeService(
            DisputeRepository disputeRepo,
            TransactionRepository txnRepo,
            DisputeEventRepository eventRepo,
            RefundRepository refundRepo,
            DisputeRuleConfig rules) {
        this.disputeRepo = disputeRepo;
        this.txnRepo = txnRepo;
        this.eventRepo = eventRepo;
        this.refundRepo = refundRepo;
        this.rules = rules;
    }

    /* CREATE + VALIDATE + ROUTE */
    public Dispute createDispute(Long customerId, Long txnId,
                                 String type, BigDecimal amount) {

        Transaction txn = txnRepo.findById(txnId)
                .orElseThrow(() -> new RuntimeException("Txn not found"));

        validateTransaction(txn, type);

        Dispute dispute = new Dispute();
        dispute.setCustomer(txn.getAccount().getCustomer());
        dispute.setTransaction(txn);
        dispute.setDisputeType(type);
        dispute.setClaimAmount(amount);
        dispute.setStatus("CREATED");

        disputeRepo.save(dispute);
        audit(dispute.getDisputeId(), "CREATED", "Dispute created");

        routeDispute(dispute);

        return dispute;
    }

    private void validateTransaction(Transaction txn, String type) {
        if (List.of("REVERSED", "CHARGEBACK_DONE").contains(txn.getStatus())) {
            throw new RuntimeException("Transaction not eligible");
        }

        int days = rules.getEligibilityDays(type);
        if (txn.getTxnDate().isBefore(LocalDate.now().minusDays(days))) {
            throw new RuntimeException("Dispute window expired");
        }
    }

    private void routeDispute(Dispute dispute) {
        Customer customer = dispute.getCustomer();

        if ("FRAUD_SUSPECTED".equals(dispute.getDisputeType())
                || dispute.getClaimAmount().compareTo(BigDecimal.valueOf(5000)) > 0
                || !"FULL".equals(customer.getKycStatus())) {

            dispute.setStatus("MANUAL_REVIEW");
            audit(dispute.getDisputeId(), "ROUTED", "Manual review");
        } else {
            dispute.setStatus("AUTO_APPROVED");
            audit(dispute.getDisputeId(), "ROUTED", "Auto approved");
        }
    }

    public void decide(Long disputeId, String decision) {
        Dispute dispute = disputeRepo.findById(disputeId)
                .orElseThrow(() -> new RuntimeException("Dispute not found"));

        dispute.setStatus(decision);
        audit(disputeId, "DECISION", "Decision taken: " + decision);
    }

    public void issueRefund(Long disputeId) {
        Dispute dispute = disputeRepo.findById(disputeId)
                .orElseThrow(() -> new RuntimeException("Dispute not found"));

        if (!"APPROVED".equals(dispute.getStatus())) {
            throw new RuntimeException("Refund not allowed");
        }

        Refund refund = new Refund();
        refund.setDisputeId(disputeId);
        refund.setAmount(dispute.getClaimAmount());
        refund.setStatus("ISSUED");

        refundRepo.save(refund);
        audit(disputeId, "REFUND", "Refund issued");
    }

    private void audit(Long disputeId, String type, String desc) {
        DisputeEvent event = new DisputeEvent();
        event.setDisputeId(disputeId);
        event.setEventType(type);
        event.setEventDesc(desc);
        eventRepo.save(event);
    }
}
