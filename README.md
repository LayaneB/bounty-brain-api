# bounty_brain_api — Projeto de Testes Automatizados com Java

Aplicação RESTful para gerenciar **Flashcards** e **Decks**.  
Foco em qualidade de testes: **JUnit 5 + Mockito**, `@DataJpaTest` para repositórios e **Testcontainers (MySQL)** para testes de integração.

---

## Índice

- [Pré-requisitos](#pré-requisitos)  
- [Instalação](#instalação)    
- [Como rodar localmente](#como-rodar-localmente)  
- [Testes](#testes)  
  - [Testes unitários](#testes-unitários)  
  - [Testes de repositório (`@DataJpaTest`)](#testes-de-repositório-datajpatest)  
  - [Testes de integração (Testcontainers + MySQL)](#testes-de-integração-testcontainers--mysql)
- [Documentação](#documentação)
---

## Pré-requisitos

- Java JDK 21+  
- Maven 
- Docker Desktop
- IDE (IntelliJ, VS Code, Eclipse, etc.)

> **Observação:** Testcontainers exige que o Docker esteja disponível no host (Docker Desktop aberto).

---

## Instalação

```
git clone https://github.com/LayaneB/java-automated-tests.git
cd bounty_brain_api
```

## Como rodar localmente
Build:
```
mvn clean package
```

Rodar a aplicação:
```
mvn spring-boot:run
```

> A API estará disponível em: http://localhost:8080.

## Testes
### Testes unitários
Ferramentas: JUnit 5 + Mockito

Escopo: Service e Controller (mock de dependências).

Execução:
```
mvn test
```

### Testes de repositório (@DataJpaTest)
Verificam persistência e consultas do Spring Data JPA.
Podem usar banco em memória ou Testcontainers (Utilizado nesse projeto para equivalência com MySQL real).

###  Testes de integração (Testcontainers + MySQL)
Implementados com Testcontainers. A classe base (AbstractIntegrationTest) instancia um MySQLContainer<?> e injeta spring.datasource.* no contexto Spring.

*Versão de imagem usada*: mysql:8.0.28 (conforme configuração).

*Requisitos*: Docker Desktop em execução.

O fluxo do Testcontainers:

- Baixar a imagem MySQL (se ainda não existir).
- Subir container.
- Executar testes que dependem do DB.
- Encerrar e remover o container.

## Documentação
A documentação da API pode ser acessada após a inicialização da mesma em:
```
http://localhost:8080/swagger-ui/index.htm
```
