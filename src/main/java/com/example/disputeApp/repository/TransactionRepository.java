package com.example.disputeApp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.disputeApp.entity.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {}
