# Product API

Uma API RESTful desenvolvida em Java 21 / Spring Boot 3.2.5 para o gerenciamento e comparação de produtos, construída 
seguindo os princípios de Clean Architecture, SOLID e boas práticas de design de software.

A aplicação separa claramente as regras de negócio (use cases) da camada de infraestrutura, mantendo um código 
altamente testável, modular e de fácil manutenção.

## Tecnologias Principais

* Java 21

* Spring Boot 3.2.5

* Spring Web / Validation

* Lombok

* OpenAPI (springdoc-swagger-ui)

* JUnit 5 / Mockito para testes

## 🚀 Executando o Projeto

O projeto foi desenvolvido em **Java 21 + Spring Boot 3.2.5** e utiliza um **repositório CSV** com **cache local configurável**.

---

### 🧩 Variáveis de Ambiente

Essas variáveis permitem customizar o comportamento do repositório e do cache local:

| Variável | Descrição | Valor Padrão | Exemplo |
|-----------|------------|---------------|----------|
| `LOCAL_CACHE_ENABLED` | Ativa/desativa o cache local de produtos. | `true` | `false` |
| `LOCAL_CACHE_MAX_SIZE` | Quantidade máxima de produtos armazenados no cache. | `100` | `50` |
| `LOCAL_CACHE_TTL_SECONDS` | Tempo de vida (em segundos) dos itens do cache. | `300` | `600` |
| `CSV_REPOSITORY_FILE_PATH` | Caminho absolut/productso ou relativo do arquivo CSV usado como banco de dados. | `/db/products.csv` | `./data/products.csv` |

---

Exemplo:

#### Usando o Maven:
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--app.local-cache.enabled=true --app.local-cache.max-size=100 --app.local-cache.ttl-seconds=300 --app.csv-repository.file-path=./db/api/products.csv"
```

#### Usando o JAR diretamente:
```bash
mvn build
```

```bash
java -jar target/sample-1.0.0.jar \
  --app.local-cache.enabled=true \
  --app.local-cache.max-size=100 \
  --app.local-cache.ttl-seconds=300 \
  --app.csv-repository.file-path=./db/api/products.csv
```

### Executar testes:

```
mvn test
```

## Documentação da API

A documentação Swagger é gerada automaticamente:

- Swagger UI:
http://localhost:8080/api/swagger-ui.html

- OpenAPI JSON:
http://localhost:8080/api/v3/api-docs

## Endpoints Principais
### CRUD de Produtos

| Método | Endpoint | Descrição | Parâmetros | Corpo da Requisição | Resposta | Código HTTP |
|:-------|:----------|:-----------|:-------------|:--------------------|:----------|:-------------|
| **POST** | `/api/products` | Cria um novo produto. | — | `CreateProductCmdDto` (JSON com nome, preço, descrição, rating, etc.) | `{ "id": "UUID" }` | `201 Created` |
| **GET** | `/api/products` | Lista produtos com paginação. | `page` (int, default=0) <br> `size` (int, default=10) | — | `PageResponse<ProductResponseDto>` (lista paginada) | `200 OK` |
| **GET** | `/api/products/{id}` | Retorna detalhes de um produto específico. | `id` (UUID) | — | `ProductResponseDto` | `200 OK` |
| **PATCH** | `/api/products/{id}` | Atualiza parcialmente um produto existente. | `id` (UUID) | `PatchProductCmdDto` (campos a serem atualizados) | `ProductResponseDto` | `202 Accepted` |
| **DELETE** | `/api/products/{id}` | Remove um produto pelo seu ID. | `id` (UUID) | — | — | `204 No Content` |
| **GET** | `/api/products/compare` | Compara múltiplos produtos lado a lado. | `ids` (lista de UUIDs via query param, ex: `/api/products/compare?ids=uuid1,uuid2`) | — | `ProductComparisonResponse` (comparação de atributos e especificações) | `200 OK` |

---

### 🧾 Exemplo de uso do endpoint `/api/products/compare`

**Requisição:**
```bash
GET /api/products/compare?ids=5dfb12e2-7a3a-4b33-8c44-9fbd7f5c62a1,0a97b2f9-2a16-4db4-bc9d-0a3a4e7c1e0f

## Resposta Compare products:
```
```json
{
  "comparedProducts":[
    {
      "id":"123",
      "name":"Produto A",
      "price":"100.00",
      "rating":4.5
    },
    {
      "id":"456",
      "name":"Produto B",
      "price":"120.00",
      "rating":4.7
    }
  ],
  "attributesComparsion":{
    "attributesCompared":[
      "name",
      "price",
      "rating",
      "description"
    ],
    "comparisonItems":[
      {
        "attribute":"price",
        "values":{
          "123":"100.00",
          "456":"120.00"
        }
      }
    ]
  },
  "specificationComparsion":{
    "attributesCompared":[
      "color",
      "memory",
      "battery"
    ],
    "comparisonItems":[
      {
        "attribute":"color",
        "values":{
          "123":"Black",
          "456":"White"
        }
      }
    ]
  }
}
```


## Arquitetura

A arquitetura segue o padrão hexagonal (ports and adapters), dividida nas seguintes camadas:
```
┌────────────────────────────────────────────┐
│              Web Layer (in)                │
│  → Controllers (DTOs, mapeamento REST)     │
└────────────────────────────────────────────┘
┌────────────────────────────────────────────┐
│           Application Layer                │
│  → Use Cases (regras de negócio)           │
│  → Validators (validações de domínio)      │
│  → Exception mappers                       │
└────────────────────────────────────────────┘
┌────────────────────────────────────────────┐
│              Domain Layer                  │
│  → Entidades puras (Product, etc)          │
│  → Exceptions de domínio                   │
│  → Regras imutáveis de negócio             │
└────────────────────────────────────────────┘
┌────────────────────────────────────────────┐
│           Infrastructure Layer             │
│  → Persistence (CSV Repository)            │
│  → Out Ports (interfaces do domínio)       │
└────────────────────────────────────────────┘
```

## Camada de Exceções

A aplicação trata erros de forma estruturada e semântica, respeitando a origem e impacto da falha:

Tipo de Exceção	Origem	Tratamento

DomainException	Regras de negócio violadas (ex: formato inválido, atributos obrigatórios)	Traduzida em ApplicationException com tipo DOMAIN_VALIDATION

ApplicationException	Falhas conhecidas no fluxo da aplicação (ex: produto não encontrado, ID inválido)	Retornada como resposta estruturada para o cliente

PersistenceException	Falhas na camada de persistência (I/O, CSV, banco, cache)	Tratada como APPLICATION e registrada no log

Essas exceções propagam-se de forma controlada até o controller, garantindo mensagens consistentes na API e logs claros no backend.

## Testes

A cobertura de testes é feita via JUnit 5 e Mockito, com foco em:

* Casos de uso (UseCases)

* Regras de negócio (validações e exceções)

* Repositórios CSV

* Testes unitários isolados de infraestrutura

Para rodar os testes:
```
mvn test
```