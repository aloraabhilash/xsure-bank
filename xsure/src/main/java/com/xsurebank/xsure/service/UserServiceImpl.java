package com.xsurebank.xsure.service;

import com.xsurebank.xsure.dto.*;
import com.xsurebank.xsure.entity.Transaction;
import com.xsurebank.xsure.entity.User;
import com.xsurebank.xsure.repository.UserRepository;
import com.xsurebank.xsure.utils.AccountUtils;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static com.xsurebank.xsure.utils.AccountUtils.*;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {

    // Now we'll have access to methods in UserRepository (Validations etc.)
    @Autowired
    UserRepository userRepository;

    // Creating an object of EmailService to send an alert after account creation
    @Autowired
    EmailService emailService;

    // Marking transactions for statements. future reference etc
    @Autowired
    TransactionService transactionService;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Override
    public BankResponse createAccount(UserRequest userRequest) {
//Creating an account - Saving a new user into DB

// Add validations to -
// Check if user already has an account (Using email)
        if (userRepository.existsByEmail(userRequest.getEmail())){
            BankResponse bankResponse = BankResponse.builder()
                    .responseCode(AccountUtils.ACCOUNT_EXISTS_CODE)
                    .responseMessage(AccountUtils.ACCOUNT_EXISTS_MESSAGE)
                    .accountInfo(null)
                    .build();
            return bankResponse;
        }

        User newUser = User.builder()
                .firstName(userRequest.getFirstName())
                .lastName(userRequest.getLastName())
                .otherName(userRequest.getOtherName())
                .gender(userRequest.getGender())
                .address(userRequest.getAddress())
                .stateOfOrigin(userRequest.getStateOfOrigin())
                .accountNumber(generateAccountNumber())
                .accountBalance(BigDecimal.ZERO)
                .email(userRequest.getEmail())
               // .password(passwordEncoder.encode(userRequest.getPassword()))
                .password(passwordEncoder.encode(userRequest.getPassword()))
                .phoneNumber(userRequest.getPhoneNumber())
                .status("ACTIVE")
                .build();

        // Extending JPARepository provides CRUD actions by default
        User savedUser = userRepository.save(newUser);

        // Send email alert
        EmailDetails emailDetails = EmailDetails.builder()
                .recipient(savedUser.getEmail())
                .subject("Welcome to Xsure!!!")
                .messageBody("Hi " + savedUser.getFirstName() + ",\nCongratulations!\n Your Xsure Bank Account has been successfully created.\nAccount Name: " + savedUser.getFirstName() + " " + savedUser.getLastName()+ "\nAccount Number: " + savedUser.getAccountNumber()+"\n\n Thanks,\nXsure")
                .build();

        emailService.sendEmailAlert(emailDetails);

        return BankResponse.builder()
        .responseCode(AccountUtils.ACCOUNT_CREATION_SUCCESS_CODE)
        .responseMessage(AccountUtils.ACCOUNT_CREATION_SUCCESS_MESSAGE)
        .accountInfo(AccountInfo.builder()
                .accountBalance(savedUser.getAccountBalance())
                .accountName(savedUser.getFirstName()+" "+savedUser.getLastName())
                .accountNumber(savedUser.getAccountNumber())
                .build())
        .build();
}

    @Override
    public BankResponse balanceEnquiry(EnquiryRequest enquiryRequest) {
        // Check if provided account no exists in the DB.
        boolean isAccountExists = userRepository.existsByAccountNumber(enquiryRequest.getAccountNumber());
        if(!isAccountExists){
            return BankResponse.builder()
                    .responseCode(ACCOUNT_NOT_EXISTS_CODE)
                    .responseMessage(ACCOUNT_NOT_EXISTS_MESSAGE)
                    .accountInfo(null)
                    .build();
        }

        User foundUser = userRepository.findByAccountNumber(enquiryRequest.getAccountNumber());
        return BankResponse.builder()
                .responseCode(ACCOUNT_FOUND_CODE)
                .responseMessage(ACCOUNT_FOUND_MESSAGE)
                .accountInfo(AccountInfo.builder()
                        .accountBalance(foundUser.getAccountBalance())
                        .accountNumber(foundUser.getAccountNumber())
                        .accountName(foundUser.getFirstName()+ " "+foundUser.getLastName())
                        .build())
                .build();
    }

    @Override
    public String nameEnquiry(EnquiryRequest enquiryRequest) {
        User foundUser = userRepository.findByAccountNumber(enquiryRequest.getAccountNumber());
        return foundUser.getFirstName() + " " + foundUser.getLastName();
    }

    @Override
    public BankResponse creditRequest(CreditDebitRequest creditDebitRequest) {
        // Check if provided account no exists in the DB.
        boolean isAccountExists = userRepository.existsByAccountNumber(creditDebitRequest.getAccountNumber());
        if(!isAccountExists){
            return BankResponse.builder()
                    .responseCode(ACCOUNT_NOT_EXISTS_CODE)
                    .responseMessage(ACCOUNT_NOT_EXISTS_MESSAGE)
                    .accountInfo(null)
                    .build();
        }

        User userToCredit = userRepository.findByAccountNumber(creditDebitRequest.getAccountNumber());
        // Use add() function to add 2 BigDecimal numbers.
        userToCredit.setAccountBalance(userToCredit.getAccountBalance().add(creditDebitRequest.getAmount()));
        userRepository.save(userToCredit);

        // Save the transaction (for statements etc.)
        TransactionDTO transactionDTO = TransactionDTO.builder()
                .transactionType("CREDIT")
                .accountNumber(userToCredit.getAccountNumber())
                .amount(creditDebitRequest.getAmount())
                .timeStamp(LocalDateTime.now())
                .build();

        transactionService.saveTransaction(transactionDTO);

        return BankResponse.builder()
                .responseCode(CREDIT_SUCCESS_CODE)
                .responseMessage(CREDIT_SUCCESS_MESSAGE)
                .accountInfo(AccountInfo.builder()
                        .accountBalance(userToCredit.getAccountBalance())
                        .accountNumber(userToCredit.getAccountNumber())
                        .accountName(userToCredit.getFirstName()+ " "+userToCredit.getLastName())
                        .build())
                .build();
    }

    @Override
    public BankResponse debitRequest(CreditDebitRequest creditDebitRequest) {

        boolean isAccountExists = userRepository.existsByAccountNumber(creditDebitRequest.getAccountNumber());
        if(!isAccountExists){
            return BankResponse.builder()
                    .responseCode(ACCOUNT_NOT_EXISTS_CODE)
                    .responseMessage(ACCOUNT_NOT_EXISTS_MESSAGE)
                    .accountInfo(null)
                    .build();
        }

        User userToDebit = userRepository.findByAccountNumber(creditDebitRequest.getAccountNumber());
        // Check if sufficient balance is available for debit (Can't use </> for BigDecimal. Hence improvise.)
        if(userToDebit.getAccountBalance().compareTo(creditDebitRequest.getAmount())<0){
            return BankResponse.builder()
                    .responseCode(DEBIT_FAILED_CODE)
                    .responseMessage(INSUFFICIENT_BALANCE_MESSAGE)
                    .build();
        }




        userToDebit.setAccountBalance(userToDebit.getAccountBalance().subtract(creditDebitRequest.getAmount()));
        userRepository.save(userToDebit);

        // Save the transaction (for statements etc.)
        TransactionDTO transactionDTO = TransactionDTO.builder()
                .transactionType("DEBIT")
                .accountNumber(userToDebit.getAccountNumber())
                .amount(creditDebitRequest.getAmount())
                .timeStamp(LocalDateTime.now())
                .build();

        transactionService.saveTransaction(transactionDTO);

        return BankResponse.builder()
                .responseCode(DEBIT_SUCCESS_CODE)
                .responseMessage(DEBIT_SUCCESS_MESSAGE)
                .accountInfo(AccountInfo.builder()
                        .accountBalance(userToDebit.getAccountBalance())
                        .accountNumber(userToDebit.getAccountNumber())
                        .accountName(userToDebit.getFirstName()+ " "+userToDebit.getLastName())
                        .build())
                .build();

    }

    @Override
    public BankResponse transfer(TransferRequest transferRequest) {
        // Check if the account to debit and credit exist
        boolean isSourceAccountExists = userRepository.existsByAccountNumber(transferRequest.getSourceAccount());
        boolean isDestinationAccountExists = userRepository.existsByAccountNumber(transferRequest.getDestinationAccount());
        if(!isSourceAccountExists){
            return BankResponse.builder()
                    .responseMessage(ACCOUNT_NOT_EXISTS_CODE)
                    .responseCode(ACCOUNT_NOT_EXISTS_MESSAGE)
                    .accountInfo(null)
                    .build();
            }

         if(!isDestinationAccountExists){
                return BankResponse.builder()
                        .responseMessage(ACCOUNT_NOT_EXISTS_CODE)
                        .responseCode(ACCOUNT_NOT_EXISTS_MESSAGE)
                        .accountInfo(null)
                        .build();
            }


        // Checking if balance is sufficient in source account
        User userToDebit = userRepository.findByAccountNumber(transferRequest.getSourceAccount());
        // Check if sufficient balance is available for debit (Can't use </> for BigDecimal. Hence improvise.)
        if(userToDebit.getAccountBalance().compareTo(transferRequest.getAmount())<0){
            return BankResponse.builder()
                    .responseCode(DEBIT_FAILED_CODE)
                    .responseMessage(INSUFFICIENT_BALANCE_MESSAGE)
                    .accountInfo(null)
                    .build();
        }

        // Debiting from source
        userToDebit.setAccountBalance(userToDebit.getAccountBalance().subtract(transferRequest.getAmount()));
        userRepository.save(userToDebit);
        // Crediting to destination
        User userToCredit = userRepository.findByAccountNumber(transferRequest.getDestinationAccount());
        userToCredit.setAccountBalance(userToDebit.getAccountBalance().add(transferRequest.getAmount()));
        userRepository.save(userToCredit);

        // Save the transaction (for statements etc.)
        TransactionDTO transactionCreditDTO = TransactionDTO.builder()
                .transactionType("CREDIT")
                .accountNumber(userToCredit.getAccountNumber())
                .amount(transferRequest.getAmount())
                .timeStamp(LocalDateTime.now())
                .build();

        transactionService.saveTransaction(transactionCreditDTO);


        TransactionDTO transactionDebitDTO = TransactionDTO.builder()
                .transactionType("DEBIT")
                .accountNumber(userToDebit.getAccountNumber())
                .amount(transferRequest.getAmount())
                .timeStamp(LocalDateTime.now())
                .build();

        transactionService.saveTransaction(transactionDebitDTO);


        EmailDetails debitAlert = EmailDetails.builder()
                .subject("DEBIT ALERT")
                .recipient(userToDebit.getEmail())
                .messageBody("A sum of " + transferRequest.getAmount() + " has been debited from your account - " + userToDebit.getAccountNumber())
                .build();

        emailService.sendEmailAlert(debitAlert);

        EmailDetails cretidAlert = EmailDetails.builder()
                .subject("CREDIT ALERT")
                .recipient(userToCredit.getEmail())
                .messageBody("A sum of " + transferRequest.getAmount() + " has been credited to your account - " + userToCredit.getAccountNumber())
                .build();

        emailService.sendEmailAlert(cretidAlert);


        return BankResponse.builder()
                .responseCode(TRANSFER_SUCCESS_CODE)
                .responseMessage(TRANSFER_SUCCESS_MESSAGE)
                .accountInfo(null)
                .build();
    }
}
