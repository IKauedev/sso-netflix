package com.microservices.netflix.auth.sso.domain.exception.mail;

import com.microservices.netflix.auth.sso.domain.exception.base.DomainException;

/**
 * Exception thrown when email sending fails.
 */
public class MailSendException extends DomainException {

    private final String recipientAddress;
    private final String mailType;

    public MailSendException(String recipientAddress, String mailType) {
        super(String.format("Failed to send email of type [%s] to [%s]", mailType, recipientAddress));
        this.recipientAddress = recipientAddress;
        this.mailType = mailType;
    }

    public String getRecipientAddress() {
        return recipientAddress;
    }

    public String getMailType() {
        return mailType;
    }
}
