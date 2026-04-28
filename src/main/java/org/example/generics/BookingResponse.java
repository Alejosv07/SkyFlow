package org.example.generics;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.example.entities.Booking;

import java.time.LocalDateTime;

@Data
@RequiredArgsConstructor
public class BookingResponse<C extends Booking> {
    private final C book;
    private final String code;
    private LocalDateTime bookingTime = LocalDateTime.now();

    public void statusMessage (){
        System.out.println("Booking time: "+bookingTime.toString());
        System.out.println(book.getFlightSeat().getCode());
    }
}
