
package com.paymentchain.transaction.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Data;


/**
 *
 * @author lfmontesc
 */
@Data
@Entity
public class Transaction {
    
   @Id
   @GeneratedValue(strategy=GenerationType.AUTO)
   private Long id;
   private String reference;
   private String ibanAccount;
   private LocalDateTime date;
   private Double amount ;
   private Double fee;   
   private String description;
   private String status;
   private String channel;
    
    /*
    // === ENUMS ===
    public enum Status {
        PENDIENTE, LIQUIDADA, RECHAZADA, CANCELADA
    }

    public enum Channel {
        WEB, CAJERO, OFICINA
    }

    // === VALIDACIONES DE NEGOCIO ===

    @PrePersist
    @PreUpdate
    public void applyBusinessRules() {
        // Reglas: monto no puede ser cero
        if (amount == 0) {
            throw new IllegalArgumentException("El monto de la transacción no puede ser 0");
        }

        // Si hay comisión, se deduce del monto
        if (fee > 0) {
            amount = amount - fee;
        }

        // Fecha y estado
        LocalDateTime now = LocalDateTime.now();
        if (date.isAfter(now)) {
            status = Status.PENDIENTE;
        } else {
            status = Status.LIQUIDADA;
        }
    }
    
    */         
            
}
