package com.paymentchain.transaction.controller;

import com.paymentchain.transaction.bussines.transactions.BussinesTransaction;
import com.paymentchain.transaction.entity.Transaction;
import com.paymentchain.transaction.exception.BussinesRuleException;
import com.paymentchain.transaction.exception.ResourceNotFoundException;
import com.paymentchain.transaction.repository.TransactionRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author lfmontesc
 */
@RestController
@RequestMapping("/transaction")
public class TransactionRestController {

    @Autowired
    TransactionRepository transactionRepository;

    @Autowired
    BussinesTransaction bussinesTransaction;

    //LISTAR TRANSACCIONES
    @GetMapping()
    public List<Transaction> list() {
        return transactionRepository.findAll();
    }

    //BUSCAR TRANSACCIONES POR EL ID
    @GetMapping("/{id}")
    public ResponseEntity<Transaction> get(@PathVariable(name = "id") long id) {
        return transactionRepository.findById(id)
                .map(x -> ResponseEntity.ok(x))
                .orElse(ResponseEntity.notFound()
                        .build());
    }

    //BUSCAR TRANSACCIONES POR EL # DE CUENTA ASOCIADO
    @GetMapping("/customer/transactions")
    public ResponseEntity<?> get(@RequestParam(name = "ibanAccount") String ibanAccount) {

        List<Transaction> transactions = transactionRepository.findByIbanAccount(ibanAccount);
        if (transactions.isEmpty()) {
            return ResponseEntity.noContent().build();  // 204 No Content
        }
        return ResponseEntity.ok(transactions);
    }

    //ACTUALIZAR TRANSACCION POR EL ID
    @PutMapping("/{id}")
    public ResponseEntity<Transaction> updateTransaction(@PathVariable("id") Long id, @RequestBody Transaction input) throws ResourceNotFoundException, BussinesRuleException {
        Transaction updated = bussinesTransaction.updateTransaction(id, input);
        return ResponseEntity.ok(updated);
    }

    //GUARDAR TRANSACCION
    @PostMapping
    public ResponseEntity<?> post(@RequestBody Transaction input) throws BussinesRuleException {
        Transaction save = bussinesTransaction.registrarTransaccion(input);
        return ResponseEntity.status(HttpStatus.CREATED).body(save);

    }
    
    //CONSULTAR SALDO DE CUENTA
    @GetMapping("/saldo/{iban}")
    public ResponseEntity<Map<String, Object>> consultarSaldo(@PathVariable("iban") String iban) {
        double saldo = bussinesTransaction.calcularSaldoCuenta(iban);
        Map<String, Object> response = new HashMap<>();
        response.put("iban", iban);
        response.put("saldo", saldo);
        return ResponseEntity.ok(response);
    }

    //ELIMINAR TRANSACCION POR EL ID
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable(name = "id") long id) {
        Optional<Transaction> transactionDelet = transactionRepository.findById(id);
        if (transactionDelet.isPresent()) {
            transactionRepository.delete(transactionDelet.get());
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("La transacion con ID " + id + " no existe");
        }
    }

}
