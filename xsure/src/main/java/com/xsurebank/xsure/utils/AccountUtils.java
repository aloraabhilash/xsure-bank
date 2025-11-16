package com.xsurebank.xsure.utils;

import java.time.Year;

// Generates account number
public class AccountUtils {


    public static final String ACCOUNT_CREATION_SUCCESS_CODE = "000";
    public static final String ACCOUNT_CREATION_SUCCESS_MESSAGE = "User Created";
    public static final String ACCOUNT_EXISTS_CODE = "001";
    public static final String ACCOUNT_EXISTS_MESSAGE = "This user already has an account";
    public static final String ACCOUNT_NOT_EXISTS_CODE = "002";
    public static final String ACCOUNT_NOT_EXISTS_MESSAGE = "This account does not exist";
    public static final String ACCOUNT_FOUND_CODE = "003";
    public static final String ACCOUNT_FOUND_MESSAGE = "Account Found";
    public static final String CREDIT_SUCCESS_CODE = "004";
    public static final String CREDIT_SUCCESS_MESSAGE = "Credit Success";
    public static final String CREDIT_FAILED_CODE = "005";
    public static final String CREDIT_FAILED_MESSAGE = "Credit Failed";
    public static final String DEBIT_SUCCESS_CODE = "006";
    public static final String DEBIT_SUCCESS_MESSAGE = "Debit Success";
    public static final String DEBIT_FAILED_CODE = "007";
    public static final String INSUFFICIENT_BALANCE_MESSAGE = "Insufficient Balance";
    public static final String TRANSFER_SUCCESS_CODE = "008";
    public static final String TRANSFER_SUCCESS_MESSAGE = "Transfer Success";
    public static final String TRANSFER_FAILED_CODE = "009";
    public static final String TRANSFER_FAILED_MESSAGE = "Transfer Failed";


    public static String generateAccountNumber(){

        // Current year + random six digits
        Year currentYear = Year.now();
        int min = 100000;
        int max = 999999;

        // Generate a random no between min and max.
        int randNumber = (int) Math.floor(Math.random() * (max - min + 1) + min);

        // Convert current and randNumber to strings and concat them
        String year = String.valueOf(currentYear);

        String randomNumber = String.valueOf(randNumber);

        StringBuilder accountNumber = new StringBuilder();

        return accountNumber.append(year).append(randomNumber).toString();
    }
}
