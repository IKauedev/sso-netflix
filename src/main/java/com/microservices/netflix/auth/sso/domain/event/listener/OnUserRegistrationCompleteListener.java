
package com.microservices.netflix.auth.sso.domain.event.listener;

import com.microservices.netflix.auth.sso.application.port.out.MailNotificationPort;
import com.microservices.netflix.auth.sso.application.port.in.EmailVerificationTokenUseCase;
import com.microservices.netflix.auth.sso.domain.event.OnUserRegistrationCompleteEvent;
import com.microservices.netflix.auth.sso.domain.model.user.User;
import com.microservices.netflix.auth.sso.domain.exception.mail.MailSendException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.IOException;
import freemarker.template.TemplateException;
import jakarta.mail.MessagingException;

@Component
public class OnUserRegistrationCompleteListener implements ApplicationListener<OnUserRegistrationCompleteEvent> {

    private static final Logger logger = LoggerFactory.getLogger(OnUserRegistrationCompleteListener.class);
    private final EmailVerificationTokenUseCase emailVerificationTokenService;
    private final MailNotificationPort mailNotificationPort;

    public OnUserRegistrationCompleteListener(EmailVerificationTokenUseCase emailVerificationTokenService,
            MailNotificationPort mailNotificationPort) {
        this.emailVerificationTokenService = emailVerificationTokenService;
        this.mailNotificationPort = mailNotificationPort;
    }

    /**
     * As soon as a registration event is complete, invoke the email verification
     * asynchronously in an another thread pool
     */
    @Override
    @Async
    public void onApplicationEvent(OnUserRegistrationCompleteEvent onUserRegistrationCompleteEvent) {
        sendEmailVerification(onUserRegistrationCompleteEvent);
    }

    /**
     * Send email verification to the user and persist the token in the database.
     */
    private void sendEmailVerification(OnUserRegistrationCompleteEvent event) {
        User user = event.getUser();
        String token = emailVerificationTokenService.generateNewToken();
        emailVerificationTokenService.createVerificationToken(user, token);

        String recipientAddress = user.getEmail();
        String emailConfirmationUrl = event.getRedirectUrl().queryParam("token", token).toUriString();

        try {
            mailNotificationPort.sendEmailVerification(emailConfirmationUrl, recipientAddress);
        } catch (IOException | TemplateException | MessagingException e) {
            logger.error("Failed to send email verification", e);
            throw new MailSendException(recipientAddress, "Email Verification");
        }
    }
}




