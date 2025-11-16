package com.xsurebank.xsure.service;

import com.xsurebank.xsure.dto.TransactionDTO;
import com.xsurebank.xsure.entity.Transaction;

public interface TransactionService {

     void saveTransaction(TransactionDTO transactionDTO);
}
