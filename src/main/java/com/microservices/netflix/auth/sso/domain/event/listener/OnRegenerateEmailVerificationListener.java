
package com.microservices.netflix.auth.sso.domain.event.listener;

import com.microservices.netflix.auth.sso.domain.model.user.User;
import com.microservices.netflix.auth.sso.domain.model.token.EmailVerificationToken;
import com.microservices.netflix.auth.sso.domain.event.OnRegenerateEmailVerificationEvent;
import com.microservices.netflix.auth.sso.domain.exception.mail.MailSendException;
import com.microservices.netflix.auth.sso.domain.service.mail.MailService;
import freemarker.template.TemplateException;
import jakarta.mail.MessagingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class OnRegenerateEmailVerificationListener implements ApplicationListener<OnRegenerateEmailVerificationEvent> {

    private static final Logger logger = LoggerFactory.getLogger(OnRegenerateEmailVerificationListener.class);
    private final MailService mailService;

    public OnRegenerateEmailVerificationListener(MailService mailService) {
        this.mailService = mailService;
    }

    /**
     * As soon as a registration event is complete, invoke the email verification
     */
    @Override
    @Async
    public void onApplicationEvent(OnRegenerateEmailVerificationEvent onRegenerateEmailVerificationEvent) {
        resendEmailVerification(onRegenerateEmailVerificationEvent);
    }

    /**
     * Send email verification to the user and persist the token in the database.
     */
    private void resendEmailVerification(OnRegenerateEmailVerificationEvent event) {
        User user = event.getUser();
        EmailVerificationToken emailVerificationToken = event.getToken();
        String recipientAddress = user.getEmail();

        String emailConfirmationUrl = event.getRedirectUrl().queryParam("token", emailVerificationToken.getToken())
                .toUriString();
        try {
            mailService.sendEmailVerification(emailConfirmationUrl, recipientAddress);
        } catch (IOException | TemplateException | MessagingException e) {
            logger.error("Failed to send email verification", e);
            throw new MailSendException(recipientAddress, "Email Verification");
        }
    }

}




