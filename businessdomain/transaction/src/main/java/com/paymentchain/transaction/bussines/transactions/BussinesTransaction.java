/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.paymentchain.transaction.bussines.transactions;

import com.paymentchain.transaction.entity.Transaction;
import com.paymentchain.transaction.exception.BussinesRuleException;
import com.paymentchain.transaction.exception.ResourceNotFoundException;
import com.paymentchain.transaction.repository.TransactionRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 *
 * @author lfmontesc
 */
@Service
public class BussinesTransaction {

    @Autowired
    private TransactionRepository transactionRepository;

    // ACTUALIZAR TRANSACCIÓN
    public Transaction updateTransaction(Long id, Transaction input) throws ResourceNotFoundException, BussinesRuleException {

        // Buscar la transacción, si no existe lanza una excepción
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                "La transacción con ID " + id + " no fue encontrada.",
                "404-TRANSACTION"
        ));

        // Validación de campos requeridos
         validarMontoYCanal(input.getAmount(), input.getChannel());

        // Actualización de datos
        transaction.setAmount(input.getAmount());
        transaction.setChannel(input.getChannel());
        transaction.setDate(input.getDate());
        transaction.setDescription(input.getDescription());
        transaction.setFee(input.getFee());
        transaction.setIbanAccount(input.getIbanAccount());
        transaction.setReference(input.getReference());
        transaction.setStatus(input.getStatus());

        // Guardar y devolver
        return transactionRepository.save(transaction);
    }

    /**
     * Guarda una transacción aplicando reglas de negocio: - Calcula comisión si
     * es retiro. - Valida que el saldo no quede <= 0.
     */
    public Transaction registrarTransaccion(Transaction input) throws BussinesRuleException {

        input.setAmount(normalizarMontoPorCanal(input.getAmount(), input.getChannel())); // Normalizar monto

        double saldoActual = calcularSaldoCuenta(input.getIbanAccount());

        if (input.getAmount() < 0) {  // Es un retiro
            double montoRetiro = Math.abs(input.getAmount());
            double comision = montoRetiro * 0.0098;  // 0.98%

            // Sumar comisión al monto del retiro
            double montoFinal = input.getAmount() - comision;

            double nuevoSaldo = saldoActual + montoFinal;  // Sumar porque amount ya es negativo

            if (nuevoSaldo <= 0) {
                throw new BussinesRuleException(
                        "No es posible realizar el retiro. Fondos insuficientes.",
                        "TX-001",
                        HttpStatus.BAD_REQUEST
                );
            }

            input.setFee(comision);
            input.setAmount(montoFinal);

        } else {  // Es un abono
            input.setFee(0.0);  // Abonos no tienen comisión
        }

        return transactionRepository.save(input);
    }

    private Double normalizarMontoPorCanal(Double rawAmount, String channel) {
        
        validarMontoYCanal(rawAmount, channel);

        String canal = channel.toUpperCase();

        return switch (canal) {
            case "CAJERO", "WEB" ->
                -Math.abs(rawAmount); // Retiro
            case "OFICINA", "TRANSFERENCIA" ->
                Math.abs(rawAmount); // Consignación
            default ->
                throw new BussinesRuleException(
                        "El canal especificado no es válido: " + channel,
                        "1008",
                        HttpStatus.BAD_REQUEST
                );
        };
    }

    /**
     * Calcula el saldo total de la cuenta. Las transacciones positivas suman,
     * las negativas restan.
     */
    public double calcularSaldoCuenta(String ibanAccount) {
        List<Transaction> transacciones = transactionRepository.findByIbanAccount(ibanAccount);

        return transacciones.stream()
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    private void validarMontoYCanal(Double amount, String channel) {
        if (amount == null || amount <= 0) {
            throw new BussinesRuleException("El monto debe ser mayor que cero.", "1006", HttpStatus.BAD_REQUEST);
        }

        if (channel == null || channel.isBlank()) {
            throw new BussinesRuleException("El canal no puede ser nulo o vacío.", "1007", HttpStatus.BAD_REQUEST);
        }
    }

}
