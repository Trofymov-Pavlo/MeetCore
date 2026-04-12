package com.bank.appointment.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class AvailabilityAlreadyReservedException extends RuntimeException {
    public AvailabilityAlreadyReservedException(String message) {
        super(message);
    }
}
