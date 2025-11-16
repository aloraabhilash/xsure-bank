package com.xsurebank.xsure.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
    @NoArgsConstructor
    @AllArgsConstructor
    public class TransferRequest {

        private String sourceAccount;
        private String destinationAccount;
        private BigDecimal amount;

}
