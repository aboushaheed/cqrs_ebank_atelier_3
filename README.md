# E-Bank : Event Sourcing et CQRS en microservices

Gestion de comptes bancaires avec Java 21, Spring Boot, Spring Cloud, Axon Framework et Axon Server.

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

Seul Docker est nécessaire. La gateway répond environ 30 secondes après le démarrage des conteneurs.

| Interface | Adresse |
|---|---|
| Gateway | http://localhost:9999/query/accounts/all |
| Swagger (commandes) | http://localhost:8077/swagger-ui/index.html |
| Swagger (lecture) | http://localhost:8078/swagger-ui/index.html |
| Eureka | http://localhost:8761 |
| Axon Server | http://localhost:8024 |
| pgAdmin | http://localhost:5050 (`admin@example.com` / `1234`) |

Dans pgAdmin, ajouter un serveur avec l'hôte `postgres`, la base `ebank`, l'utilisateur `admin` et le mot de passe `1234`.

## Commandes pour arrêter le projet

```bash
docker compose down
```

Les données sont conservées. Pour les effacer aussi :

```bash
docker compose down -v
```

## Commandes pour lancer les services sans Docker

Prérequis : Java 21. PostgreSQL, pgAdmin et Axon Server restent dans Docker.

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

## Commande pour lancer les tests

```bash
./mvnw test
```

## API

Les chemins sont accessibles par la gateway, sur http://localhost:9999.

| Méthode | Chemin | Description |
|---|---|---|
| POST | `/commands/accounts/add` | Créer et activer un compte |
| POST | `/commands/accounts/credit` | Créditer un compte |
| POST | `/commands/accounts/debit` | Débiter un compte |
| PUT | `/commands/accounts/updateStatus` | Modifier le statut |
| GET | `/commands/accounts/eventStore/{accountId}` | Événements du compte |
| GET | `/query/accounts/all` | Liste des comptes |
| GET | `/query/accounts/accountStatement/{accountId}` | Relevé du compte |
| GET | `/query/accounts/watch/{accountId}` | Opérations en temps réel (SSE) |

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

## Limites

Projet de démonstration : l'API n'a pas d'authentification, les mots de passe sont des valeurs de développement et les services ne sont accessibles que depuis la machine locale.

## Référence

D'après la démonstration de Mohamed Youssfi : [demo-es-cqrs-enset](https://github.com/mohamedYoussfi/demo-es-cqrs-enset).
