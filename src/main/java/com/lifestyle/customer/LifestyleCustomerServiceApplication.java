package com.lifestyle.customer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.PropertySource;

@PropertySource({"file:/u01/app/lifestyle-customer.properties"})
@SpringBootApplication
public class LifestyleCustomerServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(LifestyleCustomerServiceApplication.class, args);
	}

}
