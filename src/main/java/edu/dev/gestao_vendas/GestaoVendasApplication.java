package edu.dev.gestao_vendas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@EntityScan(basePackages = {"edu.dev.gestao_vendas.entity"})
@EnableJpaRepositories(basePackages = {"edu.dev.gestao_vendas.repository"})
@ComponentScan(basePackages = {"edu.dev.gestao_vendas.services", "edu.dev.gestao_vendas.controllers", "edu.dev.gestao_vendas.exceptions"})
@SpringBootApplication
public class GestaoVendasApplication {

	public static void main(String[] args) {
		SpringApplication.run(GestaoVendasApplication.class, args);
	}

}
