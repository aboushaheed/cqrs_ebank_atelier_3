## Microservices

| Service | Port | Rôle |
|---|---|---|
| `discovery-service` | 8761 | Annuaire Eureka |
| `config-service` | 8888 | Configuration centralisée (Spring Cloud Config) |
| `gateway-service` | 9999 | Point d'entrée (Spring Cloud Gateway) |
| `ebank-command-service` | 8077 | Écriture : commandes et agrégat |
| `ebank-query-service` | 8078 | Lecture : projection, requêtes et SSE |
| `ebank-commons-api` | | Événements partagés |

## Commandes pour lancer le projet

```bash
docker compose up -d --build
```

La gateway répond sur http://localhost:9999 environ 30 secondes après le démarrage.

## Commandes pour lancer les services sans Docker

```bash
docker compose up -d postgres pgadmin axonserver
./mvnw clean install
```

Puis, dans cet ordre, chaque service dans son terminal :

```bash
./mvnw -pl discovery-service spring-boot:run
./mvnw -pl config-service spring-boot:run
./mvnw -pl ebank-command-service spring-boot:run
./mvnw -pl ebank-query-service spring-boot:run
./mvnw -pl gateway-service spring-boot:run
```

## Eureka
<img src="captures/eureka.png">

## Test de la command AddAccount
<img src="captures/add-account.png">

## Test de la command CreditAccount
<img src="captures/credit-account.png">

## Test de la command DebitAccount
<img src="captures/debit-account.png">

## Test de la command DebitAccount avec un solde insuffisant
<img src="captures/debit-refused.png">

## Test de la command UpdateAccountStatus
<img src="captures/update-status.png">

## Consultation de l'Event Store
<img src="captures/event-store.png">

## Test de la query GetAllAccounts
<img src="captures/all-accounts.png">

## Test de la query GetAccountStatement
<img src="captures/account-statement.png">

## Suivi des opérations en temps réel (SSE)
<img src="captures/watch.png">

## Axon Server
<img src="captures/axon-server.png">

## Accès par la gateway
<img src="captures/gateway.png">
