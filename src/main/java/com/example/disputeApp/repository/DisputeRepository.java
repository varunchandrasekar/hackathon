package com.example.disputeApp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.disputeApp.entity.Dispute;

public interface DisputeRepository extends JpaRepository<Dispute, Long> {}
