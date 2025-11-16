package com.xsurebank.xsure.repository;

import com.xsurebank.xsure.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, String> {
}
