package org.example.entities;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FlightSeat {

    private final String code;
    private final double price;
    private boolean isReserved;

    public synchronized boolean tryReserve() {
        if (isReserved) return false;
        isReserved = true;
        return true;
    }
}
