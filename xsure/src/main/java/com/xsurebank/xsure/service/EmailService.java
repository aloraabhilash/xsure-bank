package com.xsurebank.xsure.service;

import com.xsurebank.xsure.dto.EmailDetails;
import jakarta.mail.MessagingException;

public interface EmailService {

    void sendEmailAlert(EmailDetails emailDetails);
    void sendEmailWithAttachment(EmailDetails emailDetails) throws MessagingException;
}
