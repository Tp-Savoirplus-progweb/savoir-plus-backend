# Tests Postman — Savoir+

Collection Postman officielle (M3) couvrant l'ensemble du contrat d'API via la passerelle (`http://localhost:8080`).

## Utilisation

1. Importer dans Postman :
   - `savoir-plus.postman_collection.json`
   - `savoir-plus.local.postman_environment.json`
2. Sélectionner l'environnement **Savoir+ (Local)**.
3. Lancer les requêtes dans l'ordre (ou via *Collection Runner*).
4. La requête `01 - Auth Service → Login` enregistre automatiquement le jeton JWT dans la variable `{{token}}`, réutilisée par toutes les routes protégées.

## Couverture

- **00 - Passerelle** : `GET /actuator/health`
- **01 - Auth Service** : `register`, `login`, `me`, `refresh`
- **02 - Catalog Service** : `countries`, `systems`, `years`, `subjects`, `lessons/search` (mot-clé + filtres matière/chapitre)
- **03 - Learning Service** : `parcours`, `parcours/{id}`, `parcours/{id}/lecons`, `lecons/{id}`
- **04 - Billing Service** : `subscriptions` (GET/POST), `subscriptions/{id}`, `invoices`
