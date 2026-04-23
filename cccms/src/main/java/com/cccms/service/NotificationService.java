package com.cccms.service;

import com.cccms.model.Consignment;
import com.cccms.model.Truck;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final JavaMailSender mailSender;

    @Value("${courier.notification.email.enabled:false}")
    private boolean emailEnabled;

    @Value("${courier.notification.sms.enabled:false}")
    private boolean smsEnabled;

    @Value("${courier.notification.email.from:noreply@cccms.com}")
    private String emailFrom;

    @Value("${twilio.account-sid:}")
    private String twilioAccountSid;

    @Value("${twilio.auth-token:}")
    private String twilioAuthToken;

    @Value("${twilio.phone-number:}")
    private String twilioPhoneNumber;

    /**
     * Send notification when consignment is booked
     */
    public void notifyConsignmentBooked(Consignment consignment) {
        String message = String.format(
                "Your consignment %s has been booked. Charge: Rs. %.2f. Tracking ID: %s",
                consignment.getConsignmentNumber(),
                consignment.getCharge(),
                consignment.getConsignmentNumber()
        );

        sendEmailNotification(
                consignment.getSenderPhone(),
                "Consignment Booked",
                message
        );

        sendSmsNotification(
                consignment.getSenderPhone(),
                message
        );
    }

    /**
     * Send notification when consignment is dispatched
     */
    public void notifyConsignmentDispatched(Consignment consignment, Truck truck) {
        String message = String.format(
                "Your consignment %s has been dispatched via truck %s. Estimated delivery in %d days.",
                consignment.getConsignmentNumber(),
                truck.getRegistrationNumber(),
                3
        );

        sendEmailNotification(consignment.getReceiverPhone(), "Consignment Dispatched", message);
        sendSmsNotification(consignment.getReceiverPhone(), message);
    }

    /**
     * Send notification when consignment is delivered
     */
    public void notifyConsignmentDelivered(Consignment consignment) {
        String message = String.format(
                "Your consignment %s has been delivered. Thank you for using CCCMS.",
                consignment.getConsignmentNumber()
        );

        sendEmailNotification(consignment.getReceiverPhone(), "Consignment Delivered", message);
        sendSmsNotification(consignment.getReceiverPhone(), message);
    }

    /**
     * Send notification when consignment is forwarded
     */
    public void notifyConsignmentForwarded(Consignment consignment, String newBranchCity) {
        String message = String.format(
                "Your consignment %s has been forwarded to %s for faster delivery.",
                consignment.getConsignmentNumber(),
                newBranchCity
        );

        sendEmailNotification(consignment.getReceiverPhone(), "Consignment Forwarded", message);
        sendSmsNotification(consignment.getReceiverPhone(), message);
    }

    /**
     * Send email notification
     */
    private void sendEmailNotification(String to, String subject, String body) {
        if (!emailEnabled) {
            log.debug("Email notifications disabled");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(emailFrom);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);

            mailSender.send(message);
            log.info("Email sent to {} with subject: {}", to, subject);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }

    /**
     * Send SMS notification using Twilio
     */
    private void sendSmsNotification(String phoneNumber, String message) {
        if (!smsEnabled) {
            log.debug("SMS notifications disabled");
            return;
        }

        if (twilioAccountSid == null || twilioAccountSid.isEmpty() || 
            twilioAuthToken == null || twilioAuthToken.isEmpty()) {
            log.warn("Twilio credentials not configured. SMS not sent.");
            return;
        }

        try {
            Twilio.init(twilioAccountSid, twilioAuthToken);
            Message smsMessage = Message.creator(
                    new PhoneNumber(phoneNumber),
                    new PhoneNumber(twilioPhoneNumber),
                    message
            ).create();

            log.info("SMS sent to {} with message ID: {}", phoneNumber, smsMessage.getSid());
        } catch (Exception e) {
            log.error("Failed to send SMS to {}: {}", phoneNumber, e.getMessage());
        }
    }
}
