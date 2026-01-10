package com.example.disputeApp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.disputeApp.entity.DisputeEvent;

public interface DisputeEventRepository extends JpaRepository<DisputeEvent, Long> {}
