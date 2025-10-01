/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.paymentchain.customer.exception;

import lombok.Data;
import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 *
 * @author lfmontesc
 */
//Excepciones personalizadas para manejar las reglas y validaciones de negocio.
//La clase BussinesRuleException va heredar de Exception para que se comporte como una exception
@Getter
public class BussinesRuleException extends Exception {
    
    private Long id;
    private String code;
    private HttpStatus httpStatus;

    public BussinesRuleException(String message, Long id, String code, HttpStatus httpStatus) {
        super(message);
        this.id = id;
        this.code = code;
        this.httpStatus = httpStatus;
    }
    
     public BussinesRuleException(String message, String code, HttpStatus httpStatus) {
        super(message);
        this.code = code;
        this.httpStatus = httpStatus;
    }
     
     public BussinesRuleException(String message, Throwable cause) {
        super(message, cause);
     
    } 
      
    
}
