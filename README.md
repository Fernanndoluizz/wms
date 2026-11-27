# WMS – Warehouse Management System

![CI](https://github.com/Fernanndoluizz/wms/actions/workflows/ci.yml/badge.svg)

API REST de gestão de inventário desenvolvida em Java com Spring Boot e PostgreSQL.

## Tecnologias

- Java 21
- Spring Boot (Web MVC, Data JPA, Validation)
- PostgreSQL (H2 em memória nos testes)
- Maven
- JUnit 5, Mockito e MockMvc
- GitHub Actions

## Arquitetura

```
Controller → Service → Repository → PostgreSQL
```

## Endpoints

### Produtos

| Método | Rota | Descrição |
|---|---|---|
| GET | `/produtos` | Lista todos os produtos |
| GET | `/produtos/{id}` | Procura produto por ID (404 se não existir) |
| POST | `/produtos` | Cria um produto (400 se os dados forem inválidos) |
| PUT | `/produtos/{id}` | Atualiza um produto |

### Localizações

| Método | Rota | Descrição |
|---|---|---|
| GET | `/localizacoes` | Lista todas as localizações |
| GET | `/localizacoes/{id}` | Procura localização por ID |
| POST | `/localizacoes` | Cria uma localização |
| PUT | `/localizacoes/{id}` | Atualiza uma localização |

## Como executar

1. Crie uma base de dados PostgreSQL chamada `wms`.
2. Defina as variáveis de ambiente:
   - `DB_PASSWORD` – password do PostgreSQL (obrigatória)
   - `DB_URL` e `DB_USER` – opcionais (padrão: `jdbc:postgresql://localhost:5432/wms` e `postgres`)
3. Execute:

```bash
./mvnw spring-boot:run
```

A API fica disponível em `http://localhost:8081`.

## Testes

```bash
./mvnw test
```

- **Unitários** (`ProdutoServiceTest`): regras do serviço com o repositório simulado em Mockito, incluindo produto inexistente.
- **Camada web** (`ProdutoControllerTest`): MockMvc valida códigos HTTP 200, 400 e 404 e a validação dos dados de entrada.
- **Contexto** (`WmsApplicationTests`): arranque da aplicação com base de dados H2 em memória.

Os testes correm automaticamente no GitHub Actions a cada push e pull request.

## Próximos passos

- Testes das localizações
- Movimentação de stock (entradas e saídas)
- Testes de integração da API
- Autenticação JWT

## Autor

Luiz Antônio – [LinkedIn](https://www.linkedin.com/in/luiz-antoniodev)
