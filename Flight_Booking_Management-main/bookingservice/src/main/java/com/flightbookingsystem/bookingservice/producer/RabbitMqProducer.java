package com.flightbookingsystem.bookingservice.producer;

import com.flightbookingsystem.bookingservice.model.Booking;
import com.flightbookingsystem.bookingservice.model.EmailRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RabbitMqProducer {
    @Value("${rabbitmq.queue.exchange}")
    private String exchange;

    @Value("${rabbitmq.routing.Key}")
    private String routingKey;


    private final RabbitTemplate rabbitTemplate;

    public void sendBookingDetail(List<EmailRequest> bookingDetails){
        rabbitTemplate.convertAndSend(exchange,routingKey,bookingDetails);
    }
}
