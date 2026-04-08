# TascaEats — Delivery de Comida 🍽️

**Construção de Sistemas de Software — Fase 1**
Faculdade de Ciências da Universidade de Lisboa · Engenharia Informática · 2025/2026

---

## Equipa

| Nome             | Nº Aluno |
|------------------|----------|
| Tiago Leite      | 61863    |
| Rodrigo Frutuoso | 61865    |
| Simão Alexandre  | 61874    |

---

## Vídeos Demonstrativos

<!-- TODO: Adicionar links dos vídeos antes da entrega -->

| Vídeo                                  | Link           |
|----------------------------------------|----------------|
| Demonstração completa dos Casos de Uso | [ver vídeo](#) |

> Os vídeos demonstram o envio de pedidos REST via Swagger e as respetivas respostas / alterações na base de dados.

---

## Contextualização

A consultoria espanhola **Compadres Sempre Saciados (CSS)** identificou uma oportunidade no mercado de entregas ao domicílio em Portugal e decidiu criar o **TascaEats**, um sistema de delivery de comida. O objetivo é desenvolver uma plataforma robusta que conecte clientes, restaurantes e entregadores.

Um utilizador pode interagir com o sistema com diferentes perfis: como **Cliente**, como **Administrador do Restaurante** ou como **Entregador**. Todos partilham dados base de autenticação e identificação, mas têm permissões e papéis distintos. Para já, um cliente terá só uma morada (no futuro poderá ter várias). O sistema deve permitir o registo, a atualização e a remoção de utilizadores, bem como a autenticação.

Para a gestão de restaurantes, o sistema permite a um administrador criar e gerir estabelecimentos (nome, NIF e morada). O restaurante possui um cardápio composto por vários produtos (nome, descrição, preço e estado de disponibilidade) e pode abrir e fechar para receber pedidos. 

No processo de compra, o cliente seleciona produtos e cria um pedido (associado a data/hora, valor total, endereço de entrega e estado atual). É obrigatório que cada pedido tenha um pagamento associado (Multibanco, MBWay, Dinheiro, etc.). Por fim, a plataforma gere a logística: aloca entregadores disponíveis a pedidos prontos e mantém o registo das entregas (entregador, pedido e horários de retirada e entrega).

Nesta **Fase 1**, o foco é o desenvolvimento do backend como um sistema monolítico, expondo a lógica de negócio exclusivamente através de uma **API REST**.

---

## Casos de Uso Implementados

| #     | Caso de Uso                                 | Endpoint(s) REST |
|-------|---------------------------------------------|-------------------------------------------------------------------------------------------------------|
| **A** | Login com autenticação (mock)               | `POST /api/auth/login`, `POST /api/auth/logout`, `GET /api/auth/me`                                   |
| **B** | Registo de utilizadores                     | `POST /api/users`                                                                                     |
| **C** | Gerir utilizadores (ver, atualizar, remover)| `GET /api/users`, `GET /api/users/{id}`, `PUT /api/users/{id}`, `DELETE /api/users/{id}`              |
| **D** | Buscar restaurantes (por nome/cidade)       | `GET /api/restaurants/search?name=…&city=…`                                                           |
| **E** | Gestão de restaurantes e estado             | `POST /api/restaurants`, `PATCH /api/restaurants/{id}/status`                                         |
| **F** | Gestão de cardápio                          | `POST /api/products/restaurant/{restaurantId}`, `PUT /api/products/{id}`, `DELETE /api/products/{id}` |
| **G** | Buscar produtos de um restaurante           | `GET /api/products/restaurant/{restaurantId}`                                                         |
| **H** | Criação de pedido                           | `POST /api/orders`                                                                                    |
| **I** | Processar pagamento                         | `POST /api/payments/order/{orderId}`, `GET /api/payments/order/{orderId}`                             |
| **J** | Atualizar estado do pedido                  | `PATCH /api/orders/{id}/status`                                                                       |
| **K** | Alocação logística (entregador → pedido)    | `POST /api/deliveries/order/{orderId}/assign`                                                         |
| **L** | Cancelar pedido                             | `PATCH /api/orders/{id}/cancel`                                                                       |

---

## Regras de Negócio

As seguintes regras de negócio estão implementadas e validadas:

1. **Cancelamento restritivo** — Um pedido não pode ser cancelado se já estiver em preparo ou posterior (`PREPARING`, `READY`, `IN_DELIVERY`, `DELIVERED`). Só pode ser cancelado nos estados `CREATED` ou `PAID`.
2. **Soft-delete de produtos** — Um produto associado a pedidos antigos não pode ser completamente removido do cardápio; é aplicado soft-delete para manter o histórico.
3. **Restaurante fechado** — Não é possível fazer pedido a restaurantes com estado `CLOSED`.
4. **Produto indisponível** — Não é possível adicionar produtos indisponíveis ou eliminados ao pedido.
5. **Entregador indisponível** — Não é possível associar uma entrega a um entregador que não está disponível.
6. **Entregador com entrega ativa** — Um entregador não pode ter mais do que uma entrega ativa em simultâneo.
7. **Pagamento antes de preparação** — Um pedido não avança para a cozinha (`PREPARING`) sem estar pago.
8. **Pagamento único** — Um pedido só pode ter um pagamento associado.
9. **Valor correto** — O valor do pagamento deve corresponder exatamente ao total do pedido.
10. **Pedido só pode ser pago no estado `CREATED`.**
11. **E-mail único** — Não pode existir mais do que um utilizador com o mesmo e-mail.
12. **Permissões por role** — Apenas `CUSTOMER` pode criar pedidos, apenas `RESTAURANT_ADMIN` pode criar restaurantes, apenas `COURIER` pode ser atribuído a entregas.
13. **Utilizadores inativos** — Utilizadores desativados não podem fazer login nem criar pedidos.
14. **Pedido com itens** — Um pedido deve conter pelo menos um item com quantidade positiva.
15. **Produtos do mesmo restaurante** — Todos os produtos de um pedido devem pertencer ao restaurante selecionado.

---

## Testes

O projeto inclui testes de integração (`@SpringBootTest`) que validam a lógica de negócio e os cenários de exceção de cada serviço, utilizando uma base de dados H2 em memória:

| Classe de Teste            | Serviço Testado      | Casos de Uso Cobertos                                    |
|----------------------------|----------------------|----------------------------------------------------------|
| `AuthServiceTest`          | `AuthService`        | A — Login mock                                           |
| `UserServiceTest`          | `UserService`        | B, C — Registo e gestão de utilizadores                  |
| `RestaurantServiceTest`    | `RestaurantService`  | D, E — Busca e gestão de restaurantes                    |
| `ProductServiceTest`       | `ProductService`     | F, G — Gestão de cardápio e busca de produtos            |
| `OrderServiceTest`         | `OrderService`       | H, J, L — Criação, atualização e cancelamento de pedidos |
| `PaymentServiceTest`       | `PaymentService`     | I — Processamento de pagamentos                          |
| `DeliveryServiceTest`      | `DeliveryService`    | K — Atribuição de entregador                             |

### Exemplos de cenários validados

- Login com utilizador válido / inexistente / inativo
- Registo com e-mail duplicado
- Criação de pedido a restaurante fechado → `BusinessException`
- Adição de produto indisponível ao pedido → `BusinessException`
- Cancelamento de pedido em preparo → `BusinessException`
- Pagamento com valor incorreto → `BusinessException`
- Atribuição de entregador indisponível → `BusinessException`
- Entregador com entrega ativa → `BusinessException`

---

## Arquitetura do Projeto

```
src/main/java/pt/ul/fc/css/tascaeats/
├── config/          # Configurações (DataLoader, OpenAPI/Swagger)
├── domain/          # Entidades JPA (AppUser, Restaurant, Product, Order, OrderItem, Payment, Delivery)
├── repository/      # Repositórios Spring Data JPA
├── service/         # Camada de serviço com lógica de negócio
├── services/        # Exceções: BusinessException, NotFoundException
├── web/             # Controllers REST
└── web_dto/         # DTOs de request e response
```

### Entidades de Domínio

| Entidade     | Descrição                                             |
|--------------|-------------------------------------------------------|
| `AppUser`    | Utilizador da plataforma (Cliente, Admin, Entregador) |
| `Restaurant` | Restaurante gerido por um administrador               |
| `Product`    | Produto no cardápio de um restaurante                 |
| `Order`      | Pedido de um cliente a um restaurante                 |
| `OrderItem`  | Linha de item de um pedido (produto + quantidade)     |
| `Payment`    | Pagamento associado a um pedido                       |
| `Delivery`   | Entrega associada a um pedido e entregador            |

### Enumerados

| Enum               | Valores                                                                          |
|--------------------|----------------------------------------------------------------------------------|
| `UserRole`         | `CUSTOMER`, `RESTAURANT_ADMIN`, `COURIER`                                        |
| `OrderStatus`      | `CREATED`, `PAID`, `PREPARING`, `READY`, `IN_DELIVERY`, `DELIVERED`, `CANCELLED` |
| `RestaurantStatus` | `OPEN`, `CLOSED`                                                                 |
| `DeliveryStatus`   | `ASSIGNED`, `PICKED_UP`, `DELIVERED`                                             |
| `PaymentType`      | `MULTIBANCO`, `MBWAY`, `DINHEIRO`                                                |

### Diagrama de Classes

O diagrama de classes do domínio está disponível na pasta [`docs/`](docs/):
- [`diagrama_classes.png`](docs/diagrama_classes.png) — Diagrama visual
- [`diagrama_classes.mmd`](docs/diagrama_classes.mmd) — Fonte Mermaid

---

## Questões de Negócio (Validação do Modelo de Dados)

O modelo de base de dados gerado permite responder às seguintes questões:

1. **Restaurantes com maior volume de vendas em euros** — `JOIN` entre `orders` e `restaurants`, agrupando por restaurante.
2. **Morada do restaurante com mais vendas / cliente com mais pedidos** — `GROUP BY` + `ORDER BY` + `LIMIT`.
3. **Média de pedidos por mês por cliente** — Extração de mês de `orders.created_at` + `GROUP BY`.
4. **Produtos mais vendidos** — `JOIN` entre `order_items` e `products`, somando quantidades.
5. **Método de pagamento mais utilizado** — `GROUP BY payments.type` + `COUNT`.
6. **Clientes registados sem compras** — `LEFT JOIN` entre `app_users` e `orders` com `WHERE orders.id IS NULL`.

---

## Como Correr o Projeto

### Pré-requisitos

- [Docker](https://www.docker.com/) e Docker Compose instalados

### Arrancar a aplicação

```bash
docker-compose up -d
```

Isto arranca dois containers:

| Container   | Porta  | Descrição                  |
|-------------|--------|----------------------------|
| `pgserver`  | `5432` | Base de dados PostgreSQL   |
| `java_app`  | `8080` | Aplicação Spring Boot      |

### Aceder à API

- **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **API base**: `http://localhost:8080/api/`

| Recurso      | Base URL           |
|--------------|--------------------|
| Autenticação | `/api/auth`        |
| Utilizadores | `/api/users`       |
| Restaurantes | `/api/restaurants` |
| Produtos     | `/api/products`    |
| Pedidos      | `/api/orders`      |
| Pagamentos   | `/api/payments`    |
| Entregas     | `/api/deliveries`  |

### Aceder à Base de Dados

```bash
docker exec -it pgserver psql -U user -d postgres
```

#### Comandos úteis dentro do `psql`

| Comando                    | Descrição                                           |
|----------------------------|-----------------------------------------------------|
| `\dt`                      | Lista todas as tabelas                              |
| `\d nome_tabela`           | Mostra estrutura de uma tabela (ex: `\d app_users`) |
| `SELECT * FROM app_users;` | Consulta todos os registos de uma tabela            |
| `\q`                       | Sair do psql                                        |

### Parar a aplicação

```bash
docker-compose down
```

> **Nota:** `docker-compose down` remove os containers e os dados. Para manter os dados entre reinícios, usar `docker-compose stop` em vez de `down`.

### Reconstruir após alterações no código

```bash
docker-compose up -d --build
```