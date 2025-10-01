package com.paymentchain.customer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

@SpringBootApplication
public class CustomerApplication {

	public static void main(String[] args) {
		SpringApplication.run(CustomerApplication.class, args);
	}
        
  
    //Redefinimos es el metodo
    @Bean // nos permite a nosotros a invocar este metodo como una instancia de un objeto 
    @LoadBalanced // utilizamos el balanceador de carga del lado del cliente
    public WebClient.Builder LoadBalancedWebClientBuilder(){
        return WebClient.builder();
    }

}
