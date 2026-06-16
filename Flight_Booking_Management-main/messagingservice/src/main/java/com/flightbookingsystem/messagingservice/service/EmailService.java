package com.flightbookingsystem.messagingservice.service;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {


    @Autowired
    private JavaMailSender mailSender;

    public void sendCustomEmail(String to, String from,String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Custom summary email sent to {}", to);
        } catch (Exception e) {
            log.error("Failed to send custom email to {}: {}", to, e.getMessage());
        }
    }

}


























//
//    public void sendBookingEmail(EmailRequest details) {
//        try {
//            SimpleMailMessage message = createMessage(details, true);
//            mailSender.send(message);
//            logger.info("Booking confirmation email sent to {}", details.getRecipientEmail());
//        } catch (Exception e) {
//            logger.error("Failed to send booking confirmation email to {}: {}", details.getRecipientEmail(), e.getMessage());
//        }
//    }
//
//    public void sendCancelEmail(EmailRequest details) {
//        try {
//            SimpleMailMessage message = createMessage(details, false);
//            mailSender.send(message);
//            logger.info("Cancellation email sent to {}", details.getRecipientEmail());
//        } catch (Exception e) {
//            logger.error("Failed to send cancellation email to {}: {}", details.getRecipientEmail(), e.getMessage());
//        }
//    }
//
//    private SimpleMailMessage createMessage(EmailRequest details, boolean isConfirmed) {
//        SimpleMailMessage message = new SimpleMailMessage();
//        message.setTo(details.getRecipientEmail());
//
//        if (isConfirmed) {
//            message.setSubject("Booking Confirmation - " + details.getBookingId());
//            message.setText(
//                    "Dear " + details.getPassengerName() + ",\n\n"
//                            + "Your booking (ID: " + details.getBookingId() + ") for Flight " + details.getFlightId()
//                            + " from " + details.getDepartureAirport() + " to " + details.getArrivalAirport()
//                            + " has been confirmed.\n\n"
//                            + "Seat Number: " + details.getSeatNumber() + "\n"
//                            + "Departure: " + details.getDepartureTime() + "\n"
//                            + "Arrival: " + details.getArrivalTime() + "\n"
//                            + "Total Amount Paid: $" + details.getTotalAmountPaid() + "\n\n"
//                            + "Thank you for choosing our service!"
//            );
//        } else {
//            message.setSubject("Booking Cancellation - " + details.getBookingId());
//            message.setText(
//                    "Dear " + details.getPassengerName() + ",\n\n"
//                            + "We regret to inform you that your booking (ID: " + details.getBookingId() + ") for Flight " + details.getFlightId()
//                            + " from " + details.getDepartureAirport() + " to " + details.getArrivalAirport()
//                            + " has been canceled.\n\n"
//                            + "Seat Number: " + details.getSeatNumber() + "\n"
//                            + "Originally scheduled Departure: " + details.getDepartureTime() + "\n"
//                            + "Originally scheduled Arrival: " + details.getArrivalTime() + "\n"
//                            + "Refund Amount (if applicable): $" + details.getTotalAmountPaid() + "\n\n"
//                            + "If you have any questions or need further assistance, feel free to contact us.\n\n"
//                            + "We hope to serve you again soon!"
//            );
//        }
//        return message;
//    }
