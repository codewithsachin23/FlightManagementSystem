package com.flightbookingsystem.paymentsgateway.services;

import com.flightbookingsystem.paymentsgateway.model.Payment;
import com.flightbookingsystem.paymentsgateway.model.PaymentRequest;
import com.flightbookingsystem.paymentsgateway.model.PaymentResponse;
import com.flightbookingsystem.paymentsgateway.repository.PaymentRepo;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class PaymentService {

    @Autowired
    PaymentRepo paymentRepository;

    @Value("${stripe.secretKey}")
    private String secretKey;

    public PaymentResponse checkoutPayment(PaymentRequest paymentRequest) {
        log.info("Initiating payment session for flight ID: {}", paymentRequest.getFlightId());

        Stripe.apiKey = secretKey;

        SessionCreateParams.LineItem.PriceData.ProductData paymentData = SessionCreateParams.LineItem.PriceData.ProductData.builder()
                .setName(paymentRequest.getName()).build();

        SessionCreateParams.LineItem.PriceData priceData = SessionCreateParams.LineItem.PriceData.builder()
                .setCurrency(paymentRequest.getCurrency() == null ? "USD" : paymentRequest.getCurrency())
                .setUnitAmount((long) paymentRequest.getAmount() * 100)
                .setProductData(paymentData)
                .build();

        SessionCreateParams.LineItem lineItem = SessionCreateParams.LineItem.builder()
                .setQuantity(1L)
                .setPriceData(priceData)
                .build();

        List<Long> referenceIds = paymentRequest.getReferenceId();
        String referenceIdsParam = (referenceIds != null)
                ? String.join(",", referenceIds.stream().map(String::valueOf).toList())
                : "";

        log.debug("Formatted reference IDs for session: {}", referenceIdsParam);
 //.setSuccessUrl("http://localhost:8083/bookings/success?referenceIds=" + referenceIdsParam)
        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl("http://localhost:5173/booking-success?referenceIds=" + referenceIdsParam)
                .setCancelUrl("http://localhost:8086/cancel")
                .addLineItem(lineItem)
                .build();

        Session session = null;
        try {
            session = Session.create(params);
            log.info("Stripe session created: {}", session.getId());
        } catch (StripeException e) {
            log.error("StripeException while creating payment session: {}", e.getMessage());
        }

        if (session != null) {
            Payment payment = new Payment();
            payment.setStripePaymentIntentId(session.getPaymentIntent());
            payment.setReferenceId(paymentRequest.getReferenceId().get(0));
            payment.setAmount(paymentRequest.getAmount());
            payment.setCurrency(paymentRequest.getCurrency());
            payment.setQuantity(paymentRequest.getQuantity());
            payment.setFlightId(paymentRequest.getFlightId());
            payment.setStatus("SUCCESS");
            payment.setPaymentTime(LocalDateTime.now());
            paymentRepository.save(payment);
            log.info("Payment record saved for reference ID: {}", payment.getReferenceId());
        }

        return PaymentResponse.builder()
                .status("SUCCESS")
                .message("Payment session created")
                .sessionId(session.getId())
                .sessionUrl(session.getUrl())
                .build();
    }
}