package org.example.entities;

import lombok.*;
import org.example.enums.BookingStatus;
import org.example.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Booking {

    private Long id;
    private Long userId;

    private LocalDateTime startDate;
    private LocalDateTime endDate;

    private BigDecimal price;
    private String currency;

    private BookingStatus status;
    private PaymentStatus paymentStatus;

    private String notes;

    private LocalDateTime createdAt;

    private FlightSeat flightSeat;
}