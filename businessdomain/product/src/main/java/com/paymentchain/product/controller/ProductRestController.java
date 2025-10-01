package com.paymentchain.product.controller;

import com.paymentchain.product.entity.Product;
import com.paymentchain.product.repository.ProductRepository;
import com.paymentchain.product.bussines.transactions.BussinesTransaction;
import com.paymentchain.product.exception.BussinesRuleException;
import java.util.List;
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
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author lfmontesc
 */
@RestController
@RequestMapping("/product")
public class ProductRestController {

    @Autowired
    ProductRepository productRepository;
    
    @Autowired
    BussinesTransaction BussinesTransaction;

    //LISTAR PRODUCTOS
    @GetMapping
    public List<Product> list() {

        return productRepository.findAll();
    }

    //BUSCAR PRODUCTO POR EL ID
    @GetMapping("/{id}")
    public ResponseEntity<Optional<Product>> get(@PathVariable(name = "id") Long id) {
        //Repasar para que sirve el optional
        Optional<Product> findById = productRepository.findById(id);
        if (findById.isPresent()) {
            return ResponseEntity.ok(findById);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    //ACTUALIZAR PRODUCTO POR EL ID
    @PutMapping("/{id}")
    public ResponseEntity<?> put(@PathVariable("id") Long id, @RequestBody Product input) {
        return productRepository.findById(id)
                .map(existing -> {
                    existing.setCode(input.getCode());
                    existing.setName(input.getName());
                    Product productSave = productRepository.save(existing);
                    return ResponseEntity.ok(productSave);

                }).orElse(ResponseEntity.notFound().build());

    }
   //GUARDAR PRODUCTO     
    @PostMapping
    public ResponseEntity<?> post(@RequestBody Product input) throws BussinesRuleException {
        Product save = BussinesTransaction.post(input);
        return ResponseEntity.status(HttpStatus.CREATED).body(save);
    }

    //ELIMINAR PRODUCTO POR ID
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        Optional<Product> productDelet = productRepository.findById(id);
        if (productDelet.isPresent()) {
            productRepository.delete(productDelet.get());
            return ResponseEntity.ok().build();
        }else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("El producto con ID " + id +" no existe");
        }

    }
}
