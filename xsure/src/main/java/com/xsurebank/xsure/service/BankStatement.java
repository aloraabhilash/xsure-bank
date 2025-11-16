package com.xsurebank.xsure.service;


import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.codec.Base64;
import com.xsurebank.xsure.dto.EmailDetails;
import com.xsurebank.xsure.entity.Transaction;
import com.xsurebank.xsure.entity.User;
import com.xsurebank.xsure.repository.TransactionRepository;
import com.xsurebank.xsure.repository.UserRepository;
import jakarta.mail.MessagingException;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
@AllArgsConstructor
public class BankStatement {

    private static final Logger log = LoggerFactory.getLogger(BankStatement.class);
    private TransactionRepository transactionRepository;
    private static final String FILE = "C:\\BankStatements\\MyStatement.pdf";
    private UserRepository userRepository;
    private EmailService emailService;
    /**
Retrieve transactions for given date range (List of transactions)

Generate a pdf file of it

Send the file via email
*/
    public List<Transaction> generateStatement(String accountNumber, String startDate, String endDate) throws FileNotFoundException, DocumentException, MessagingException {

        LocalDate start = LocalDate.parse(startDate, DateTimeFormatter.ISO_DATE);
        LocalDate end = LocalDate.parse(endDate, DateTimeFormatter.ISO_DATE);

        LocalDateTime startDateTime = start.atStartOfDay();        // 00:00:00
        LocalDateTime endDateTime = end.atTime(LocalTime.MAX);     // 23:59:59.999999999

        /*
        List<Transaction> transactionList = transactionRepository.findAll().stream().filter(transaction -> transaction.getAccountNumber().equals(accountNumber))
                .filter(transaction -> transaction.getCreatedAt().isEqual(start)).filter(transaction -> transaction.getCreatedAt().isEqual(end)).toList();

*
        List<Transaction> transactionList = transactionRepository.findAll().stream().filter(transaction -> transaction.getAccountNumber().equals(accountNumber))
                .filter(transaction -> transaction.getTimeStamp().isEqual(start)).toList();


         */

        List<Transaction> transactionList = transactionRepository.findAll().stream()
                .filter(transaction -> transaction.getAccountNumber().equals(accountNumber))
                .filter(transaction -> !transaction.getTimeStamp().isBefore(startDateTime) &&
                        !transaction.getTimeStamp().isAfter(endDateTime))
                .toList();


        User user = userRepository.findByAccountNumber(accountNumber);
        String customerName = user.getFirstName() + " " + user.getLastName();
        /************************/

        //Rectangle statementSize = new Rectangle(PageSize.A4);
        //Document document = new Document(PageSize.A4);

        Rectangle statementSize = new Rectangle(PageSize.A4);
        Document document = new Document(statementSize);
        log.info("Setting Size of Document");
        OutputStream outputStream = new FileOutputStream(FILE);
        PdfWriter.getInstance(document, outputStream);
        document.open();

        /*
        PdfPTable bankInfoTable = new PdfPTable(1);
        PdfPCell bankName = new PdfPCell(new Phrase("XSure"));
        bankName.setBorder(0);
        bankName.setBackgroundColor(BaseColor.BLUE);
        bankName.setPadding(20f);
*/

        //Stylized version

        // Create a table
        PdfPTable bankInfoTable = new PdfPTable(1);

// Create a stylish font
        Font bankNameFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD, BaseColor.WHITE);
        Font headingsFont = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD, BaseColor.WHITE);

// Create phrase with styled text
        Phrase bankNamePhrase = new Phrase("XSure", bankNameFont);

// Create cell
        PdfPCell bankName = new PdfPCell(bankNamePhrase);

// Style the cell
        bankName.setBorder(0);

// Use a more elegant background color (e.g., dark navy)
        BaseColor elegantBackground = new BaseColor(0, 51, 102); // dark navy
        bankName.setBackgroundColor(elegantBackground);

        bankName.setHorizontalAlignment(Element.ALIGN_CENTER);
        bankName.setVerticalAlignment(Element.ALIGN_MIDDLE);
        bankName.setPadding(20f);

// Add cell to table
        bankInfoTable.addCell(bankName);


        // Stylized version ends
        PdfPCell bankAddress = new PdfPCell(new Phrase("28, Palmeiras, Brazil"));
        bankAddress.setBorder(0);
       // bankInfoTable.addCell(bankName);
        bankInfoTable.addCell(bankAddress);

        PdfPTable statementInfo = new PdfPTable(2);
        PdfPCell customerInfo = new PdfPCell(new Phrase("Start Date: " + startDate));
        customerInfo.setBorder(0);

        PdfPCell statement = new PdfPCell(new Phrase("Account Statement"));
        statement.setBorder(0);

        PdfPCell stopDate = new PdfPCell(new Phrase("End Date: " + endDate));
        stopDate.setBorder(0);

        PdfPCell name = new PdfPCell(new Phrase("Customer Name: " + customerName));
        name.setBorder(0);

        PdfPCell customerAddress = new PdfPCell(new Phrase("Customer Address: " + user.getAddress()));
        customerAddress.setBorder(0);


        PdfPTable transactionsTable = new PdfPTable(5);
        PdfPCell date = new PdfPCell(new Phrase("Date", headingsFont));
        date.setBackgroundColor(elegantBackground);
        date.setVerticalAlignment(Element.ALIGN_MIDDLE);
        date.setHorizontalAlignment(Element.ALIGN_CENTER);
        date.setBorder(0);

        PdfPCell transactionType = new PdfPCell(new Phrase("Transaction Type", headingsFont));
        transactionType.setBackgroundColor(elegantBackground);
        transactionType.setVerticalAlignment(Element.ALIGN_MIDDLE);
        transactionType.setHorizontalAlignment(Element.ALIGN_CENTER);
        transactionType.setBorder(0);

        PdfPCell transactionId = new PdfPCell(new Phrase("Transaction ID", headingsFont));
        transactionId.setBackgroundColor(elegantBackground);
        transactionId.setVerticalAlignment(Element.ALIGN_MIDDLE);
        transactionId.setHorizontalAlignment(Element.ALIGN_CENTER);
        transactionId.setBorder(0);

        PdfPCell TransactionStatus = new PdfPCell(new Phrase("Status", headingsFont));
        TransactionStatus.setBackgroundColor(elegantBackground);
        TransactionStatus.setVerticalAlignment(Element.ALIGN_MIDDLE);
        TransactionStatus.setHorizontalAlignment(Element.ALIGN_CENTER);
        TransactionStatus.setBorder(0);

        PdfPCell transactionAmount = new PdfPCell(new Phrase("Amount", headingsFont));
        transactionAmount.setBackgroundColor(elegantBackground);
        transactionAmount.setVerticalAlignment(Element.ALIGN_MIDDLE);
        transactionAmount.setHorizontalAlignment(Element.ALIGN_CENTER);
        transactionAmount.setBorder(0);

        transactionsTable.addCell(date);
        transactionsTable.addCell(transactionType);
        transactionsTable.addCell(transactionId);
        transactionsTable.addCell(TransactionStatus);
        transactionsTable.addCell(transactionAmount);

        transactionList.forEach(transaction -> {
            transactionsTable.addCell(new Phrase(transaction.getTimeStamp().toString()));
            transactionsTable.addCell(new Phrase(transaction.getTransactionType()));
            transactionsTable.addCell(new Phrase(transaction.getTransactionId()));
            transactionsTable.addCell(new Phrase(transaction.getStatus()));
            transactionsTable.addCell(new Phrase(transaction.getAmount().toString()));
        });

        statementInfo.addCell(customerInfo);
        statementInfo.addCell(statement);
        statementInfo.addCell(endDate);
        statementInfo.addCell(customerName);
        statementInfo.addCell(" ");
        statementInfo.addCell(customerAddress);

        document.add(bankInfoTable);
        document.add(statementInfo);
        document.add(transactionsTable);


        document.close();
        /**********************/

        /*********Emailing the attachments**********/
        EmailDetails emailDetails = EmailDetails.builder()
                .recipient(user.getEmail())
                .subject("Statement of Account")
                .messageBody("Please find the requested statement of account.")
                .attachment(FILE)
                .build();

        emailService.sendEmailWithAttachment(emailDetails);
        /*******************/

        return transactionList;

    }


}
