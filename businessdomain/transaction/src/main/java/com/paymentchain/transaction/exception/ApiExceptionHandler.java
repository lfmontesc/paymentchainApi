/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.paymentchain.transaction.exception;

import com.paymentchain.transaction.common.StandarizedApiExceptionResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 *
 * @author lfmontesc
 */
//CODIFICAR EL MANEJADOR DE EXCEPCIONES SIGUIENDO EL PATRON DE ORIENTACION A ASPECTOS
@RestControllerAdvice
public class ApiExceptionHandler {

    //MANEJA CUALQUIER TIPO DE EXCEPTION TECNICA
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGenericException(Exception ex, HttpServletRequest request) {
        StandarizedApiExceptionResponse response = new StandarizedApiExceptionResponse(
                "TECNICO",
                "Error interno del servidor",
                "1024",
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<?> handleResourceNotFoundException(ResourceNotFoundException ex, HttpServletRequest request) {
        StandarizedApiExceptionResponse response = new StandarizedApiExceptionResponse(
                "RESOURCE",
                "Recurso no encontrado",
                ex.getCode(),
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(ex.getHttpStatus()).body(response);
    }

    @ExceptionHandler(BussinesRuleException.class)
    public ResponseEntity<?> handleBussinesRuleException(BussinesRuleException ex, HttpServletRequest request) {
        StandarizedApiExceptionResponse response = new StandarizedApiExceptionResponse(
                "BUSSINES",
                "Error de validación de datos",
                ex.getCode(),
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(ex.getHttpStatus()).body(response);
    }

}
