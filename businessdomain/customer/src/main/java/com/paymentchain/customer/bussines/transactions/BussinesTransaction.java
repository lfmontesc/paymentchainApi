/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.paymentchain.customer.bussines.transactions;

import com.fasterxml.jackson.databind.JsonNode;
import com.paymentchain.customer.entity.Customer;
import com.paymentchain.customer.entity.CustomerProduct;
import com.paymentchain.customer.exception.BussinesRuleException;
import com.paymentchain.customer.repository.CustomerRepository;
import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import java.net.UnknownHostException;
import java.time.Duration;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.netty.http.client.HttpClient;

/**
 *
 * @author lfmontesc
 */
////CREAR CAPA INTERMEDIA PARA EL MANEJO DE LA LOGICA Y VALIDACIONES DE NEGOCIO
@Service
public class BussinesTransaction {
    //realizando una inyeccion de dependencia hacia ese bean que nos retorna un WebClient
    //Vamos a implementar spring segurity
    @Autowired
    private WebClient.Builder webClientBuilder;

    @Autowired
    CustomerRepository customerRepository;

    HttpClient client = HttpClient.create()
            .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5000)
            .option(ChannelOption.SO_KEEPALIVE, true)
            .responseTimeout(Duration.ofSeconds(5))
            .doOnConnected(connection -> {
                connection
                        .addHandlerLast(new ReadTimeoutHandler(5, TimeUnit.SECONDS))
                        .addHandlerLast(new WriteTimeoutHandler(5, TimeUnit.SECONDS));
            });
    //guardar customer

    public Customer post(Customer input) throws BussinesRuleException, UnknownHostException {

        // si el objeto input trae muchos customerProduct lo que hacemos es que cada uno de esos product se le asigne quien es el customer
        //este producto es de este cliente y asi sucesivamente
        //tenemos que validar que customer traiga un listado de productos
        //si la lista de productos de customer es diferente null entro a la condicion sino guardo el customer sin productos
        if (input.getProducts() != null) {
            for (Iterator<CustomerProduct> it = input.getProducts().iterator(); it.hasNext();) {
                CustomerProduct dto = it.next();
                String productName = getProductName(dto.getProductId());
                if (productName.isBlank()) {
                    BussinesRuleException bussinesRuleException = new BussinesRuleException("Error validacion, producto con id " + dto.getProductId() + " no existe", "1025", HttpStatus.PRECONDITION_FAILED);
                    throw bussinesRuleException;
                } else {
                    dto.setCustomer(input);
                }
            }
        }
        Customer save = customerRepository.save(input);
        return save;

    }

    //METODO PARA BUSCAR UN CUSTOMER POR SU CODIGO CON SUS PRODUCTOS RELACIONADOS Y TRANSACCIONES  
    public Customer get(@RequestParam(name = "code") String code) {
        //LLAMAMOS AL METODO findByCode de CustomerRepository
        Customer customer = customerRepository.findByCode(code);
        if (customer != null) {
            List<CustomerProduct> products = customer.getProducts();

            //Para cada producto encuentra su nombre
            products.forEach(x -> {
                try {
                    String productName = getProductName(x.getProductId());
                    x.setProductName(productName);
                } catch (UnknownHostException ex) {
                    Logger.getLogger(BussinesTransaction.class.getName()).log(Level.SEVERE, null, ex);
                }
            });
            //Encuentra todas las transacciones que pertenecen a este número de cuenta
            /*
            List<?> transactions = getTransactions(customer.getIban());
            customer.setTransactions(transactions); */

        }
        return customer;

    }

    /*Llamar al microservicio de producto, buscar un producto por ID y devolver su nombre.
     * @param ID del producto a buscar.
     * @return Nombre del producto si se encontró.
     * Realizamos la validacion de la respuesta del microservicio de producto
     */
    private String getProductName(long id) throws UnknownHostException {
        String name = "";
        //vamos a capturar la excepcion
        try{
        WebClient build = webClientBuilder.clientConnector(new ReactorClientHttpConnector(client))
                .baseUrl("http://BUSINESSDOMAIN-PRODUCT/product")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultUriVariables(Collections.singletonMap("url", "http://BUSINESSDOMAIN-PRODUCT/product"))
                .build();
        //accedemos a un recurso en el microservicio de product
        JsonNode block = build.method(HttpMethod.GET).uri("/" + id)
                .retrieve().bodyToMono(JsonNode.class).block();
        
         //obtenemos el nombre y lo convertimos en texto
          name = block.get("name").asText();
        }catch(WebClientResponseException ex){
            if(ex.getStatusCode() == HttpStatus.NOT_FOUND){
                //retorname un vacio en caso de no encontrar ningun producto
                return "";
            } else {
             //lanzamos otra exception por si sale otro error
             throw  new UnknownHostException(ex.getMessage());
            }
        
        }
       
        return name;
    }

    /**
     * Llamar al microservicio de transacciones y buscar todas las transacciones
     * que pertenecen a la cuenta
     *
     *
     * @param iban Número de cuenta del cliente
     * @return Todas las transacciones que pertenecen a esta cuenta
     */
    private List<?> getTransactions(String iban) {
        WebClient build = webClientBuilder.clientConnector(new ReactorClientHttpConnector(client))
                .baseUrl("http://BUSINESSDOMAIN-TRANSACTION/transaction")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();

        Optional<List<?>> transactionsOptional = Optional.ofNullable(build.method(HttpMethod.GET)
                .uri(uriBuilder -> uriBuilder
                .path("/customer/transactions")
                .queryParam("ibanAccount", iban)
                .build())
                .retrieve()
                .bodyToFlux(Object.class)
                .collectList()
                .block());

        return transactionsOptional.orElse(Collections.emptyList());
    }

}
