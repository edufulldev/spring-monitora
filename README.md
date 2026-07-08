# API REST com Spring Boot + Observabilidade

Projeto Gestao de vendas: sistema de cadastro de produto e vendas. 
## 🚀 Tecnologias Utilizadas

* Java 11
* Spring Boot
* Spring Data JPA
* Bean Validation
* Flyway
* MySQL
* Docker
* Docker Compose
* Swagger / OpenAPI
* Jaeger (Distributed Tracing)
* Prometheus
* Grafana

## 📋 Funcionalidades

* Desenvolvimento de API REST com Spring Boot.
* Persistência de dados utilizando Spring Data JPA.
* Mapeamento de entidades com JPA.
* Validação de requisições utilizando Bean Validation.
* Tratamento centralizado de exceções com Exception Handler.
* Versionamento do banco de dados utilizando Flyway.
* Documentação automática da API com Swagger/OpenAPI.
* Conteinerização da aplicação e serviços com Docker e Docker Compose.
* Rastreamento das requisições utilizando Jaeger (Distributed Tracing).
* Exposição de métricas para monitoramento com Prometheus.
* Dashboards de monitoramento utilizando Grafana.

## 🏗️ Arquitetura

O projeto é composto por:

* Aplicação Spring Boot
* Banco de dados MySQL
* Jaeger para rastreamento distribuído
* Prometheus para coleta de métricas
* Grafana para visualização das métricas

Todos os serviços são inicializados através do **Docker Compose**.

## 📊 Observabilidade

A aplicação possui recursos de observabilidade para facilitar o monitoramento e análise de desempenho.

### Tracing

* Jaeger

Permite visualizar o fluxo completo das requisições e identificar gargalos de desempenho.

### Métricas

* Prometheus
* Grafana

As métricas da aplicação são expostas pelo Spring Boot Actuator e coletadas pelo Prometheus. O Grafana é utilizado para criação de dashboards de monitoramento.

## 📖 Documentação da API

A documentação da API é disponibilizada através do Swagger/OpenAPI após a execução da aplicação.


## 🛠️ Recursos implementados

* ✅ API REST
* ✅ Spring Boot
* ✅ Spring Data JPA
* ✅ Bean Validation
* ✅ Exception Handler
* ✅ Flyway
* ✅ Docker
* ✅ Docker Compose
* ✅ MySQL
* ✅ Swagger/OpenAPI
* ✅ Jaeger
* ✅ Prometheus
* ✅ Grafana

## 👨‍💻 Autor

Desenvolvido por **Eduardo César**.
