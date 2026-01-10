package com.example.disputeApp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.disputeApp.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {}
