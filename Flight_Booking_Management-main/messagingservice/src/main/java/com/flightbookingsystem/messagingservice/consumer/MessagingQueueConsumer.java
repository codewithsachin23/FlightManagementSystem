package com.flightbookingsystem.messagingservice.consumer;

import com.flightbookingsystem.messagingservice.entity.EmailRequest;
import com.flightbookingsystem.messagingservice.service.EmailService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessagingQueueConsumer {

    @Autowired
    private EmailService emailService;

    @Value("${spring.mail.username}")
    private String fromEmailId;

    @RabbitListener(queues = {"${rabbitmq.queue.name}"})
    public void receiveBookingList(List<EmailRequest> emailRequests) {
        if (emailRequests == null || emailRequests.isEmpty()) {
            return;
        }

        EmailRequest flightInfo = emailRequests.get(0);
        StringBuilder body = new StringBuilder();
        System.out.println("messaging listener hit");

        // Flight summary
        body.append("Your flight booking details:\n\n")
                .append("Flight: ").append(flightInfo.getFlightName()).append(" (ID: ").append(flightInfo.getFlightId()).append(")\n")
                .append("From: ").append(flightInfo.getDepartureAirport())
                .append(" → To: ").append(flightInfo.getArrivalAirport()).append("\n")
                .append("Departure: ").append(flightInfo.getDepartureTime()).append("\n")
                .append("Arrival: ").append(flightInfo.getArrivalTime()).append("\n\n");

        body.append("Passenger Booking Info:\n");

        double totalAmount = 0;

        for (EmailRequest req : emailRequests) {
            body.append("- Name: ").append(req.getPassengerName())
                    .append(", Seat: ").append(req.getSeatNumber())
                    .append(", Booking ID: ").append(req.getBookingId()).append("\n");

            totalAmount += req.getTotalAmountPaid();
        }

        body.append("\nTotal Amount Paid: ").append(String.format("%.2f", totalAmount)).append("\n\n").append("Status: "+flightInfo.getStatus())
                .append("\n\nThank you for choosing our airline!");

        // Send the email
        emailService.sendCustomEmail(flightInfo.getRecipientEmail(), fromEmailId,"Booking Details", body.toString());
    }
}