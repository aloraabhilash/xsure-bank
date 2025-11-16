package com.xsurebank.xsure.service;

import com.xsurebank.xsure.dto.TransactionDTO;
import com.xsurebank.xsure.entity.Transaction;
import com.xsurebank.xsure.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class TransactionServiceImpl implements TransactionService {

    @Autowired
    TransactionRepository transactionRepository;

    @Override
    public void saveTransaction(TransactionDTO transactionDTO) {
        Transaction transaction = Transaction.builder()
                .transactionType(transactionDTO.getTransactionType())
                .transactionId(transactionDTO.getTransactionId())
                .accountNumber(transactionDTO.getAccountNumber())
                .amount(transactionDTO.getAmount())
                .status("TRANSACTION SUCCESS" )
                .timeStamp(transactionDTO.getTimeStamp())
                .build();

        transactionRepository.save(transaction);
        System.out.println("TRANSACTION SUCCESS");

    }
}
