
package com.microservices.netflix.auth.sso.domain.event.listener;

import com.microservices.netflix.auth.sso.domain.event.OnUserAccountChangeEvent;
import com.microservices.netflix.auth.sso.domain.model.user.User;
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
public class OnUserAccountChangeListener implements ApplicationListener<OnUserAccountChangeEvent> {

    private static final Logger logger = LoggerFactory.getLogger(OnUserAccountChangeListener.class);
    private final MailService mailService;

    public OnUserAccountChangeListener(MailService mailService) {
        this.mailService = mailService;
    }

    /**
     * As soon as a registration event is complete, invoke the email verification
     * asynchronously in an another thread pool
     */
    @Override
    @Async
    public void onApplicationEvent(OnUserAccountChangeEvent onUserAccountChangeEvent) {
        sendAccountChangeEmail(onUserAccountChangeEvent);
    }

    /**
     * Send email verification to the user and persist the token in the database.
     */
    private void sendAccountChangeEmail(OnUserAccountChangeEvent event) {
        User user = event.getUser();
        String action = event.getAction();
        String actionStatus = event.getActionStatus();
        String recipientAddress = user.getEmail();

        try {
            mailService.sendAccountChangeEmail(action, actionStatus, recipientAddress);
        } catch (IOException | TemplateException | MessagingException e) {
            logger.error("Failed to send account change email", e);
            throw new MailSendException(recipientAddress, "Account Change Mail");
        }
    }
}




