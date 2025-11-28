package com.nishant.ticketing_backend.catalog.payment.service;

import com.nishant.ticketing_backend.catalog.booking.model.Booking;
import com.nishant.ticketing_backend.catalog.common.enums.PaymentStatus;
import com.nishant.ticketing_backend.catalog.payment.model.Payment;
import com.nishant.ticketing_backend.catalog.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public Payment processPayment(BigDecimal amount, Booking booking) {
        Payment payment = new Payment();
        payment.setAmount(amount);
        payment.setStatus(PaymentStatus.PAID);
        payment.setBooking(booking);
        payment.setGatewayRef("payment-jhkjncasncn-912291");
        return paymentRepository.save(payment);
    }
}
