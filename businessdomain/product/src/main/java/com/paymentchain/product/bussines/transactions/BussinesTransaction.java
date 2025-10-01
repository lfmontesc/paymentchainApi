/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.paymentchain.product.bussines.transactions;

import com.paymentchain.product.entity.Product;
import com.paymentchain.product.repository.ProductRepository;
import com.paymentchain.product.exception.BussinesRuleException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 *
 * @author lfmontesc
 */
////CREAR CAPA INTERMEDIA PARA EL MANEJO DE LA LOGICA Y VALIDACIONES DE NEGOCIO
@Service
public class BussinesTransaction {

    @Autowired
    ProductRepository productRepository;

    //METODO PARA GUARDAR UN PRODUCTO
    public Product post(Product input) throws BussinesRuleException {
        //input.getCode() == null: valida si es nulo.
        //input.getCode().isBlank(): detecta si la cadena es vacía ("") o contiene solo espacios (" ")
        if (input.getCode() == null || input.getCode().isBlank()
                || input.getName() == null || input.getName().isBlank()) {

            //lazamos la exception
            throw new BussinesRuleException(
                    "El código o el nombre del producto no pueden ser nulos o vacíos.",
                    "1001",
                    HttpStatus.BAD_REQUEST
            );
        }

        Product save = productRepository.save(input);
        return save;

    }
}
