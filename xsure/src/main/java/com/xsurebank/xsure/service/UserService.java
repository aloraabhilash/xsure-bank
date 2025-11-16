package com.xsurebank.xsure.service;

import com.xsurebank.xsure.dto.*;

public interface UserService {

    BankResponse createAccount(UserRequest userRequest);
    BankResponse balanceEnquiry(EnquiryRequest enquiryRequest);
    String nameEnquiry(EnquiryRequest enquiryRequest);
    BankResponse creditRequest(CreditDebitRequest creditDebitRequest);
    BankResponse debitRequest(CreditDebitRequest creditDebitRequest);
    BankResponse transfer(TransferRequest transferRequest);

}
