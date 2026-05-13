# TascaEats - Delivery de Comida 🍽️

**Construção de Sistemas de Software - Fase 3 **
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

| Vídeo                                             | Link           |
|---------------------------------------------------|----------------|
| Demonstração completa dos Casos de Uso da Fase 1  | [ver vídeo](https://youtu.be/qX6VBcA2L3c) |
| Demonstração completa dos Casos de Uso da Fase 2  | [ver vídeo](https://youtu.be/iMTtWbE4Zqc) |
| Migração e Arquitetura de Microserviços (Fase 3)  | [link em breve] |

---

## Contextualização

A consultoria espanhola **Compadres Sempre Saciados (CSS)** identificou uma oportunidade no mercado de entregas ao domicílio em Portugal e decidiu criar o **TascaEats**, um sistema de delivery de comida.

Na **Fase 1**, o foco foi o desenvolvimento do backend como um sistema monolítico, expondo a lógica de negócio exclusivamente através de uma **API REST**.

Na **Fase 2**, o foco é a **revisão do backend** e o **desenvolvimento de duas interfaces gráficas**:

- **Interface Web (Thymeleaf)** -Renderização server-side para consultas e operações de cliente.
- **Interface Nativa (JavaFX + gRPC)** -Aplicação desktop para inserção e gestão de dados administrativos.

### Novidades da Fase 3: Migração para Microserviços

Com o crescimento do sistema, foi realizada a migração de um Monólito para uma **Arquitetura de Microserviços**, focando na extração do domínio de **Gestão de Entregas**.

- **Separação de Domínios**: O domínio de Entregas foi movido para o microserviço `tascaeats-delivery`.
- **Comunicação Assíncrona**: Uso de **Apache Kafka** para comunicação baseada em eventos (Event-Driven Architecture).
- **Isolamento de Dados**: Cada serviço possui a sua própria base de dados PostgreSQL.
- **Reverse Proxy**: Configuração do **Nginx** para roteamento centralizado de pedidos REST e gRPC.
- **Consistência Eventual**: Sincronização de estados entre serviços via mensagens.

---

O projeto está organizado em 4 módulos Maven:

```
tascaeats/
├── pom.xml                  # POM pai (multi-módulo)
├── nginx.conf               # Configuração do Reverse Proxy
├── tascaeats-api/           # Contratos gRPC (.proto) e classes geradas
├── tascaeats-server/        # Monólito (Catálogo, Pedidos, Utilizadores)
├── tascaeats-delivery/      # NOVO: Microserviço de Entregas (Kafka + DB Isolada)
└── tascaeats-client/        # Cliente JavaFX (interface nativa)
```

### Tecnologias de Infraestrutura (Fase 3)

| Componente | Tecnologia | Descrição |
|------------|------------|-----------|
| **Reverse Proxy** | Nginx | Ponto de entrada único (Porta 80) |
| **Messaging** | Apache Kafka | Comunicação assíncrona entre serviços |
| **Orquestração** | Docker Compose | Gestão de containers e rede interna |
| **Bases de Dados** | PostgreSQL | Duas instâncias isoladas (Monolith e Delivery) |

### Comunicação

| Interface     | Tecnologia | Comunicação com o Backend |
|---------------|------------|---------------------------|
| Web           | Thymeleaf  | Endpoints REST (server-side rendering) |
| Nativa        | JavaFX     | gRPC (porta `9090`)       |
| API REST      | Swagger    | HTTP (porta `8080`)       |

---

## Casos de Uso -Distribuição por Interface

### Interface Web (Thymeleaf)

| #     | Caso de Uso                                  |
|-------|----------------------------------------------|
| **B** | Registo de Clientes                          |
| **I** | Buscar produtos de um restaurante (filtros)  |
| **J** | Criação de um pedido                         |

### Ambas as Interfaces

| #     | Caso de Uso                                  |
|-------|----------------------------------------------|
| **A** | Login com autenticação (mock)                |
| **E** | Buscar por restaurantes (filtros)            |
| **N** | Cancelamento de um pedido                    |

### Interface Nativa (JavaFX + gRPC)

| #     | Caso de Uso                                      |
|-------|--------------------------------------------------|
| **C** | Registo de Administradores e Entregadores        |
| **D** | Verificar, remover e atualizar utilizadores      |
| **F** | Gerir Restaurantes                               |
| **G** | Gerir Menus                                      |
| **H** | Gerir Produtos                                   |
| **K** | Registo e processamento de pagamento             |
| **L** | Atualização do estado do pedido                  |
| **M** | Atribuição de um entregador a um pedido          |

### API REST (Swagger)

Todos os casos de uso da Fase 1 continuam disponíveis via API REST:

| Recurso      | Base URL           |
|--------------|--------------------|
| Autenticação | `/api/auth`        |
| Utilizadores | `/api/users`       |
| Restaurantes | `/api/restaurants` |
| Produtos     | `/api/products`    |
| Menus        | `/api/menus`       |
| Pedidos      | `/api/orders`      |
| Pagamentos   | `/api/payments`    |
| Entregas     | `/api/deliveries`  |
| Moradas      | `/api/addresses`   |
| Avaliações   | `/api/reviews`     |

---

## Filtros Implementados

### Filtros de Utilizador
- Por nome, tipo de utilizador, nº de pedidos (clientes), nº de entregas (entregadores)

### Filtros de Restaurante
- Por nome, morada, tipo de cozinha, horário (aberto/fechado), nº de pedidos, nº de avaliações, preço médio

### Filtros de Produtos
- Por nome, preço (min/max), categoria, disponibilidade, popularidade (nº de pedidos num intervalo de tempo)

### Filtros de Menu
- Por nome, nº de produtos associados, preço médio dos produtos

---

## Regras de Negócio

1. **Cancelamento restritivo** -Só é possível cancelar pedidos no estado `CREATED` ou `PAID`.
2. **Soft-delete de produtos** -Produtos com histórico de pedidos são desativados (não eliminados).
3. **Restaurante fechado** → Não aceita pedidos.
4. **Produto indisponível** → Não pode ser adicionado a pedidos.
5. **Pagamento antes de preparação** -O pedido não avança para `PREPARING` sem pagamento.
6. **Pagamento único** -Um pedido só pode ter um pagamento.
7. **Valor correto** -O valor pago deve corresponder ao total do pedido.
8. **E-mail único** -Não pode existir mais do que um utilizador com o mesmo e-mail.
9. **Permissões por role** -`CUSTOMER` cria pedidos, `RESTAURANT_ADMIN` gere restaurantes, `COURIER` entrega.
10. **Utilizadores inativos** → Não fazem login nem criam pedidos.
11. **Atribuição automática de entregador** -O sistema seleciona um entregador disponível.
12. **Menus partilhados** -Alterações num menu refletem-se em todos os restaurantes que o partilham.
13. **Múltiplas moradas** -O cliente pode ter várias moradas e escolher uma para cada pedido.
14. **Pedidos multi-restaurante** -Um pedido pode conter produtos de diferentes restaurantes.

---

## Testes

Testes de integração (`@SpringBootTest`) com base H2 em memória:

| Classe de Teste            | Serviço Testado      | Casos de Uso Cobertos                                    |
|----------------------------|----------------------|----------------------------------------------------------|
| `AuthServiceTest`          | `AuthService`        | A -Login mock                                           |
| `UserServiceTest`          | `UserService`        | B, C, D -Registo e gestão de utilizadores               |
| `RestaurantServiceTest`    | `RestaurantService`  | E, F -Busca e gestão de restaurantes                    |
| `ProductServiceTest`       | `ProductService`     | H, I -Gestão de cardápio e busca de produtos            |
| `OrderServiceTest`         | `OrderService`       | J, L, N -Criação, atualização e cancelamento de pedidos |
| `PaymentServiceTest`       | `PaymentService`     | K -Processamento de pagamentos                          |
| `DeliveryServiceTest`      | `DeliveryService`    | M -Atribuição de entregador                             |

Para correr os testes:

```bash
mvn test -pl tascaeats-server
```

---

## Entidades de Domínio

| Entidade            | Descrição                                                    |
|---------------------|--------------------------------------------------------------|
| `AppUser`           | Utilizador (Cliente, Admin, Entregador) com múltiplas moradas |
| `Address`           | Morada associada a um utilizador                             |
| `Restaurant`        | Restaurante com tipo de cozinha, horários e avaliações        |
| `Product`           | Produto no cardápio (com categoria)                          |
| `Menu`              | Menu partilhável entre restaurantes                          |
| `Order`             | Pedido multi-restaurante com endereço de entrega             |
| `OrderItem`         | Linha de item (produto + quantidade)                         |
| `Payment` (abstract)| Pagamento base (subtipos: Multibanco, MBWay, Cash)           |
| `Review`            | Avaliação de um restaurante por um cliente                   |
| `Delivery`          | Entrega associada a pedido e entregador                      |

### Diagrama de Classes

O diagrama de classes do domínio está disponível na pasta [`docs/`](docs/):
- [`diagrama_classes.png`](docs/diagrama_classes.png) -Diagrama visual
- [`diagrama_classes.mmd`](docs/diagrama_classes.mmd) -Fonte Mermaid

---

## Como Correr o Projeto

### Pré-requisitos

- [Docker](https://www.docker.com/) e Docker Compose instalados
- Java 17+ e Maven 3.9+ (para o cliente JavaFX)

### 1. Arrancar o Servidor (Docker)

```bash
docker-compose up -d --build
```

Isto arranca toda a infraestrutura necessária:

| Serviço         | Porta (Ext) | Descrição                                  |
|-----------------|-------------|--------------------------------------------|
| `nginx`         | `80`        | Entry point para REST (Thymeleaf/Swagger)  |
| `nginx`         | `9090`      | Entry point para gRPC (JavaFX)             |
| `pgserver`      | `5432`      | DB do Monólito                             |
| `pgdelivery`    | `5433`      | DB do Microserviço de Entregas             |
| `kafka`         | `9092`      | Broker de mensagens                        |
| `springbootapp` | `8080`      | Monólito (Interno)                         |
| `deliveryapp`   | `8081`      | Microserviço de Entregas (Interno)         |

### 2. Aceder às Interfaces

- **Web (via Proxy)**: [http://localhost/](http://localhost/)
- **Swagger (via Proxy)**: [http://localhost/swagger-ui.html](http://localhost/swagger-ui.html)
- **Cliente JavaFX**: Continua a apontar para `localhost:9090` (agora gerido pelo Nginx).

### 2. Aceder à Interface Web (Thymeleaf)

Abrir no browser:

- **Página inicial**: [http://localhost:8080/](http://localhost:8080/)
- **Login**: [http://localhost:8080/login](http://localhost:8080/login)
- **Pesquisa de restaurantes**: [http://localhost:8080/search](http://localhost:8080/search)

> A interface web permite: registo de clientes, pesquisa de restaurantes e produtos (com filtros), criação de pedidos e cancelamento.

### 3. Aceder à API REST (Swagger)

- **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

### 4. Executar o Cliente JavaFX (Interface Nativa)

> **Nota:** O servidor Docker deve estar a correr antes de lançar o cliente.
> **Importante:** Antes de executar o cliente pela primeira vez (ou após modificar o código da API/Protobuf), certifique-se de que o projeto principal está compilado na sua cache local do Maven executando `mvn clean install -DskipTests` na raiz do projeto.

```bash
mvn clean install -DskipTests
mvn javafx:run -pl tascaeats-client
```

Isto abre a aplicação JavaFX com o **Painel de Gestão**, onde é possível:

| Ecrã                              | Funcionalidade                                  |
|-----------------------------------|--------------------------------------------------|
| C -Registar Admins / Entregadores | Criar utilizadores com role Admin ou Courier     |
| D -Gerir Utilizadores            | Procurar, atualizar e desativar utilizadores      |
| F -Gerir Restaurantes            | Criar restaurantes e alterar estado (abrir/fechar)|
| G -Gerir Menus                   | Criar menus, adicionar produtos, associar a restaurantes |
| H -Gerir Produtos                | Criar e gerir produtos por restaurante           |
| K -Pagamentos                    | Registar pagamento de pedidos                    |
| L -Estado do Pedido              | Atualizar estado (PREPARING → READY → ...)       |
| M -Atribuir Entregador           | Associar entregador a um pedido                  |

### 5. Aceder à Base de Dados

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

> **Nota:** `docker-compose down` remove os containers e os dados. Para manter os dados entre reinícios, usar `docker-compose stop`.

### Reconstruir após alterações no código

```bash
docker-compose up -d --build
```

---