package org.example.exceptions;

public class PaidException extends RuntimeException{
    public PaidException(String message){
        super(message);
    }
}
