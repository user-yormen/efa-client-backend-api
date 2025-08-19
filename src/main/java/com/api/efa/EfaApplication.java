package com.api.efa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
//@ComponentScan({
//    "com.api.efa"
//})
@EntityScan(basePackages = "com.api.efa")
@EnableJpaRepositories("com.api.efa.repository")
public class EfaApplication {

	public static void main(String[] args) {
		SpringApplication.run(EfaApplication.class, args);
	}

}
