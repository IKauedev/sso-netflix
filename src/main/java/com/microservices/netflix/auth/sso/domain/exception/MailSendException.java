package com.microservices.netflix.auth.sso.domain.exception;

/**
 * Exceção lançada quando ocorre uma falha no envio de e-mail.
 */
public class MailSendException extends DomainException {

    private final String recipientAddress;
    private final String mailType;

    public MailSendException(String recipientAddress, String mailType) {
        super(String.format("Falha ao enviar e-mail do tipo [%s] para [%s]", mailType, recipientAddress));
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
