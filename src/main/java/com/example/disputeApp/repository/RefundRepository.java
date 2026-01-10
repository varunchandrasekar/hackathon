package com.example.disputeApp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.disputeApp.entity.Refund;

public interface RefundRepository extends JpaRepository<Refund, Long> {}