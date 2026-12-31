# learning-service (Interactions & suivi)

Service des interactions élèves (j'aime, commentaires, « À regarder plus tard », reprise de lecture).
Port interne : `8083`. Base PostgreSQL, schéma `interactions` (Flyway `V1__init.sql`).

## Contrat des appels

Comme pour tous les services : le frontend n'appelle **jamais** ce service directement. Il passe par la passerelle (`http://localhost:8080`) sur `/api/learning/**`.

L'utilisateur courant est lu dans le jeton JWT (`Authorization: Bearer <jeton>`, champ `sub` = identifiant numérique), vérifié avec `JWT_SECRET` par `JwtAuthenticationFilter` et `SecurityConfig`, comme dans `billing-service`. Aucun en-tête `X-User-Id` n'est utilisé : l'identité ne peut pas être usurpée par le client.

La lecture des commentaires et du nombre de j'aime reste publique. Les autres routes exigent un JWT valide (`401` sinon).

## J'aime (M6)

Réponse type `LikeResponse` :

```json
{ "lessonId": 1, "liked": true, "likeCount": 3 }
```

| Méthode | Route | Accès | Effet |
|---|---|---|---|
| GET | `/api/learning/lessons/{lessonId}/likes` | Public (ou JWT pour `liked`) | Nombre total de j'aime + état `liked` de l'utilisateur |
| PUT | `/api/learning/lessons/{lessonId}/likes` | JWT requis | Ajouter « j'aime » (idempotent : pas de doublon) |
| DELETE | `/api/learning/lessons/{lessonId}/likes` | JWT requis | Retirer « j'aime » (« je n'aime plus », idempotent) |

- `401` si `PUT`/`DELETE` sans JWT valide.
- `400` si `lessonId` est invalide (`<= 0` ou non numérique).
- Erreurs au format JSON : `{ "status": 400, "error": "...", "message": "...", "timestamp": "..." }`.

Route à ajouter dans `api-gateway` (responsable M2) : `/api/learning/**` vers `lb://learning-service` (sans `StripPrefix`).

## Commentaires (M6)

| Méthode | Route | Accès | Effet |
|---|---|---|---|
| GET | `/api/learning/lessons/{lessonId}/comments` | Public | Liste des commentaires `publie`, du plus ancien au plus récent |
| POST | `/api/learning/lessons/{lessonId}/comments` | JWT requis | Ajoute un commentaire (`{"body": "..."}`, 1 à 1000 caractères) → `201` |
| DELETE | `/api/learning/lessons/{lessonId}/comments/{commentId}` | Auteur uniquement | Suppression logique (`status = supprime`) → `204` |

Réponse d'un commentaire : `{ "id": 1, "lessonId": 1, "userId": 10, "body": "...", "createdAt": "..." }`.
- `401` sans JWT sur `POST`/`DELETE`, `403` si le commentaire appartient à un autre utilisateur, `404` s'il est introuvable ou déjà masqué/supprimé, `400` si le texte ou un identifiant est invalide.
- Les lignes restent en base avec `status` (`publie`, `masque`, `supprime`) pour la modération (M10).

## À regarder plus tard (M6)

| Méthode | Route | Accès | Effet |
|---|---|---|---|
| GET | `/api/learning/watch-later` | JWT requis | Liste des leçons enregistrées par l'utilisateur, plus récentes en premier |
| PUT | `/api/learning/lessons/{lessonId}/watch-later` | JWT requis | Ajoute à la liste (idempotent) → `200` avec `{ "lessonId": 1, "addedAt": "..." }` |
| DELETE | `/api/learning/lessons/{lessonId}/watch-later` | JWT requis | Retire de la liste (idempotent) → `204` |

- `401` sans JWT valide, `400` si `lessonId` est invalide.

## Reprise de lecture (M6)

| Méthode | Route | Accès | Effet |
|---|---|---|---|
| GET | `/api/learning/lessons/{lessonId}/progress` | JWT requis | Renvoie la dernière position enregistrée (`lastPositionSeconds: 0` si jamais visionnée) |
| PUT | `/api/learning/lessons/{lessonId}/progress` | JWT requis | Enregistre/met à jour la position → `200` |

Corps du `PUT` : `{ "chapterId": 3, "lastPositionSeconds": 125 }`.
Réponse : `{ "lessonId": 1, "chapterId": 3, "lastPositionSeconds": 125, "completed": false, "lastViewedAt": "..." }` (`chapterId` et `lastViewedAt` à `null` si aucune progression).
- `watched_seconds` et `is_completed` restent gérés par M9 (historique et progression par chapitre).

## Lancer et tester

```bash
cd learning-service
mvn test
JWT_SECRET=secret-local-dev-a-changer-en-au-moins-32-caracteres DB_URL=jdbc:postgresql://localhost:5432/savoirplus DB_USER=postgres DB_PASSWORD=postgres mvn spring-boot:run
```
