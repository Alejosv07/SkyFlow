package org.example;

import org.example.entities.Booking;
import org.example.entities.FlightSeat;
import org.example.enums.BookingStatus;
import org.example.enums.PaymentStatus;
import org.example.exceptions.PaidException;
import org.example.generics.BookingResponse;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.IntStream;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    static void main(String[] args) {

        ExecutorService executorService = Executors.newFixedThreadPool(10);

        String codeLetters[] = new String[]{"a", "b", "c", "d", "e", "f", "g"};
        int[] numbers = {1, 2, 3, 4, 5, 6, 7};

        List<String> paycodeList = new CopyOnWriteArrayList<>();

        List<FlightSeat> seatList =
                Arrays.stream(codeLetters)
                        .flatMap(letter ->
                                Arrays.stream(numbers)
                                        .mapToObj(number ->
                                                new FlightSeat(letter + number, Math.random() * 800, false)
                                        )
                        ).limit(60)
                        .toList();

        int total = 1000;

        List<CompletableFuture<BookingResponse<Booking>>> futures =
                IntStream.range(0, total)
                        .mapToObj(i ->
                                CompletableFuture.supplyAsync(() -> {

                                            String codeRandom = seatList.get(
                                                    (int) (Math.random() * seatList.size())
                                            ).getCode();

                                            FlightSeat seat = seatList.stream()
                                                    .filter(s -> s.getCode().equalsIgnoreCase(codeRandom))
                                                    .filter(FlightSeat::tryReserve)
                                                    .findFirst()
                                                    .orElseThrow(() -> new RuntimeException("Seat doesn't free"));

                                            try {
                                                Thread.sleep(50);
                                            } catch (Exception e) {
                                                System.out.println(e.getMessage());
                                            }

                                            Booking booking = Booking.builder()
                                                    .userId(1L)
                                                    .startDate(LocalDateTime.now())
                                                    .endDate(LocalDateTime.now().plusDays(2))
                                                    .price(new BigDecimal("150.00"))
                                                    .currency("USD")
                                                    .status(BookingStatus.CREATED)
                                                    .paymentStatus(PaymentStatus.values()[
                                                            (int) (Math.random() * PaymentStatus.values().length)
                                                            ])
                                                    .createdAt(LocalDateTime.now())
                                                    .build();

                                            try {
                                                Thread.sleep(100);
                                            } catch (Exception e) {
                                                System.out.println(e.getMessage());
                                            }

                                            if (booking.getPaymentStatus() == PaymentStatus.FAILED) {
                                                booking.setStatus(BookingStatus.CANCELLED);
                                                throw new PaidException("Failed to pay");
                                            }

                                            try {
                                                Thread.sleep(100);
                                            } catch (Exception e) {
                                                System.out.println(e.getMessage());
                                            }

                                            booking.setStatus(BookingStatus.COMPLETED);
                                            paycodeList.add("Cin-" + seat.getCode());
                                            return new BookingResponse<>(booking,booking.getId()+"cd");

                                        }, executorService)
                                        .exceptionally(ex -> {
                                            System.out.println(ex.getMessage());
                                            return new BookingResponse<>(null,"ERROR");
                                        })
                        )
                        .toList();


        CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0])
        ).join();
        executorService.shutdown();


        futures.stream().filter((futureItem)->{
            try {
                return futureItem.get().getBook() != null && futureItem.get().getBook().getPaymentStatus()==PaymentStatus.PAID;
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            } catch (ExecutionException e) {
                throw new RuntimeException(e);
            }
        }).forEach((bookingItem)->{
            try {
                System.out.println(bookingItem.get().toString());
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            } catch (ExecutionException e) {
                throw new RuntimeException(e);
            }
        });
    }


}
