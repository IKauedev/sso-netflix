package com.microservices.netflix.auth.sso.application.port.out;

import freemarker.template.TemplateException;
import jakarta.mail.MessagingException;

import java.io.IOException;

public interface MailNotificationPort {
    void sendEmailVerification(String confirmationUrl, String recipientAddress) throws IOException, MessagingException, TemplateException;
}




