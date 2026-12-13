# E-Bank : Event Sourcing et CQRS avec Axon

Gestion de comptes bancaires avec Spring Boot 4, Java 21, Axon Framework 4 et Axon Server.

## Architecture

```mermaid
flowchart LR
    C[Client] -->|POST / PUT| CC[AccountCommandController]
    CC -->|CommandGateway| AG[AccountAggregate]
    AG -->|événements| AS[(Axon Server)]
    AS --> EH[AccountEventHandler]
    EH --> DB[(PostgreSQL)]
    C -->|GET| QC[AccountQueryController]
    QC -->|QueryGateway| QH[AccountQueryHandler]
    QH --> DB
    EH -->|QueryUpdateEmitter| QC
    QC -->|SSE| C
```

| Package | Rôle |
|---|---|
| `commands` | Contrôleur, commandes, DTO et agrégat (écriture) |
| `commons` | Événements et statuts partagés |
| `query` | Entités JPA, projection, requêtes et contrôleur (lecture) |

## Démarrage

Prérequis : Java 21 et Docker.

```bash
docker compose up -d
./mvnw spring-boot:run
```

| Service | Adresse |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| Axon Server | http://localhost:8024 |
| pgAdmin | http://localhost:5050 (`admin@example.com` / `1234`) |

Dans pgAdmin, l'hôte de la base est `postgres`, l'utilisateur `admin` et le mot de passe `1234`.

## API

| Méthode | Chemin | Description |
|---|---|---|
| POST | `/commands/accounts/add` | Créer et activer un compte |
| POST | `/commands/accounts/credit` | Créditer |
| POST | `/commands/accounts/debit` | Débiter |
| PUT | `/commands/accounts/updateStatus` | Modifier le statut |
| GET | `/commands/accounts/eventStore/{accountId}` | Événements du compte |
| GET | `/query/accounts/all` | Liste des comptes |
| GET | `/query/accounts/accountStatement/{accountId}` | Relevé du compte |
| GET | `/query/accounts/watch/{accountId}` | Opérations en temps réel (SSE) |

### Exemple

```bash
ID=$(curl -s -X POST localhost:8080/commands/accounts/add \
  -H 'Content-Type: application/json' \
  -d '{"initialBalance":1000,"currency":"MAD"}')

curl -N localhost:8080/query/accounts/watch/$ID
```

Dans un autre terminal, avec le même identifiant :

```bash
curl -X POST localhost:8080/commands/accounts/credit \
  -H 'Content-Type: application/json' \
  -d "{\"accountId\":\"$ID\",\"amount\":500,\"currency\":\"MAD\"}"
```

## Règles métier

- Le solde initial et les montants sont positifs, avec deux décimales au maximum.
- Un crédit ou un débit exige un compte activé et la devise du compte.
- Un débit ne peut pas dépasser le solde.

## Tests

```bash
./mvnw test
```

Les tests utilisent H2 et ne nécessitent pas Docker.

## Limites

Ce projet est une démonstration : l'API n'a pas d'authentification et les mots de passe sont des valeurs de développement.

## Référence

D'après la démonstration de Mohamed Youssfi : [demo-es-cqrs-enset](https://github.com/mohamedYoussfi/demo-es-cqrs-enset).
