package com.paymentchain.customer.controller;


import com.paymentchain.customer.entity.Customer;
import com.paymentchain.customer.exception.BussinesRuleException;
import com.paymentchain.customer.repository.CustomerRepository;
import com.paymentchain.customer.bussines.transactions.BussinesTransaction;
import java.net.UnknownHostException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;


@RestController
@RequestMapping("/customer")
public class CustomerRestController {

    @Autowired
    CustomerRepository customerRepository;
    
    @Autowired
    BussinesTransaction bussinesTransaction;

    

    /*
    //Definimos un cliente web para comunicarnos con el microservicio de product
    private final WebClient.Builder webClientBuilder;

    //metodo constructor para inicializar al cliente web
    public CustomerRestController(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }*/
    //webClient requiere la biblioteca HttpClient para funcionar correctamente   
    /*
    HttpClient client = HttpClient.create()
            //Tiempo de espera de conexión: es un período dentro del cual se debe establecer una conexión entre un cliente y un servidor
            .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5000)
            .option(ChannelOption.SO_KEEPALIVE, true)
            .option(EpollChannelOption.TCP_KEEPIDLE, 300)
            .option(EpollChannelOption.TCP_KEEPINTVL, 60)
            //Tiempo de espera de respuesta: el tiempo máximo que esperamos para recibir una respuesta después de enviar una solicitud
            .responseTimeout(Duration.ofSeconds(1))
            // Tiempo de espera de lectura y escritura: un tiempo de espera de lectura se produce cuando no se leen datos dentro de un cierto período.
            //período de tiempo, mientras que el tiempo de espera de escritura cuando una operación de escritura no puede finalizar en un momento específico
            .doOnConnected(connection -> {
                connection.addHandlerLast(new ReadTimeoutHandler(5000, TimeUnit.MILLISECONDS));
                connection.addHandlerLast(new WriteTimeoutHandler(5000, TimeUnit.MILLISECONDS));
            });
    
     */
  
    //forma antigua
    // @Value("${custom.activeprofileName}")
    // private String profile;

    //forma moderna
    @Autowired
    private Environment env;

    @GetMapping("/check")
    public String check() {
        return "Hello your property value is: " + env.getProperty("custom.activeprofileName");

    }

    //buscar todos los customer
    @GetMapping()
    public ResponseEntity<?> list() {
      List<Customer> findAll = customerRepository.findAll();
      if(findAll.isEmpty()){
          return ResponseEntity.noContent().build();
      }else {
          return ResponseEntity.ok(findAll);
      }
          
    }

    //buscar un customer por el id
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable("id") Long id) {

        Optional<Customer> findById = customerRepository.findById(id);
        if (findById.isPresent()) {
            return ResponseEntity.ok(findById);
        } else {
            //la forma mas transparante
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    //actualizar customer por el id
    @PutMapping("/{id}")
    public ResponseEntity<?> put(@PathVariable("id") Long id, @RequestBody Customer input) {
        return customerRepository.findById(id)
                .map(existing -> {
                    existing.setCode(input.getCode());
                    existing.setName(input.getName());
                    existing.setPhone(input.getPhone());
                    existing.setIban(input.getIban());
                    existing.setSurname(input.getSurname());
                    existing.setAddress(input.getAddress());
                    Customer saved = customerRepository.save(existing);
                    return ResponseEntity.ok(saved);
                })
                .orElse(ResponseEntity.notFound().build());

    }

    //guardar customer
    @PostMapping
    public ResponseEntity<?> post(@RequestBody Customer input) throws BussinesRuleException, UnknownHostException {
     
        Customer post = bussinesTransaction.post(input);      
        return ResponseEntity.status(HttpStatus.CREATED).body(post);
    }

    //eliminar customer por id
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        Optional<Customer> customerDelete = customerRepository.findById(id);
        if (customerDelete.get() != null) {
            customerRepository.delete(customerDelete.get());
        }

        return ResponseEntity.ok().build();
    }
    
      @GetMapping("/full")
    public Customer getByCode(@RequestParam(name = "code") String code) {
        //LLAMAMOS AL METODO GET DE LA CLASE BussinesTransaction
        Customer customer = bussinesTransaction.get(code);
        return customer;

    }

  
   
}
