/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.paymentchain.transaction.exception;

/**
 *
 * @author lfmontesc
 */
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ResourceNotFoundException extends RuntimeException {

    private final String code;
    private final HttpStatus httpStatus;

    public ResourceNotFoundException(String message, String code) {
        super(message);
        this.code = code;
        this.httpStatus = HttpStatus.NOT_FOUND;
    }

    public ResourceNotFoundException(String message, String code, HttpStatus httpStatus) {
        super(message);
        this.code = code;
        this.httpStatus = httpStatus;
    }
}

