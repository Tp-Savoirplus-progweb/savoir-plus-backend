# learning-service (Interactions & suivi)

Service des interactions élèves (j'aime, commentaires, « À regarder plus tard », reprise de lecture).
Port interne : `8083`. Base PostgreSQL, schéma `interactions` (Flyway `V1__init.sql`).

## Contrat des appels

Comme pour tous les services : le frontend n'appelle **jamais** ce service directement. Il passe par la passerelle (`http://localhost:8080`) sur `/api/learning/**` (`StripPrefix=1`).

L'utilisateur courant est identifié par l'en-tête `X-User-Id` (transmis par la passerelle après validation du JWT, même convention que `X-User-Role`). En test local direct, on peut l'envoyer soi-même ; en production ce rôle revient à la passerelle, qui doit **supprimer tout `X-User-Id` fourni par le client** avant de le réinjecter pour éviter l'usurpation d'identité.

## J'aime (M6)

Réponse type `LikeResponse` :

```json
{ "lessonId": 1, "liked": true, "likeCount": 3 }
```

| Méthode | Service direct (`:8083`) | Via passerelle (`:8080`) | Accès | Effet |
|---|---|---|---|---|
| GET | `/learning/lessons/{lessonId}/likes` | `/api/learning/lessons/{lessonId}/likes` | Public (ou `X-User-Id`) | Nombre total de j'aime + état `liked` de l'utilisateur |
| PUT | `/learning/lessons/{lessonId}/likes` | `/api/learning/lessons/{lessonId}/likes` | Protégé (`X-User-Id` requis) | Ajouter « j'aime » (idempotent : pas de doublon) |
| DELETE | `/learning/lessons/{lessonId}/likes` | `/api/learning/lessons/{lessonId}/likes` | Protégé (`X-User-Id` requis) | Retirer « j'aime » (« je n'aime plus », idempotent) |

- `401` si `PUT`/`DELETE` sans `X-User-Id`.
- `400` si `lessonId` ou `X-User-Id` est invalide (`<= 0` ou non numérique).
- Erreurs au format JSON : `{ "status": 400, "error": "...", "message": "...", "timestamp": "..." }`.

Route à ajouter dans `api-gateway` (responsable M2) : `/api/learning/**` vers `lb://learning-service` avec `StripPrefix=1`.

## Commentaires (M6)

| Méthode | Service direct (`:8083`) | Via passerelle (`:8080`) | Accès | Effet |
|---|---|---|---|---|
| GET | `/learning/lessons/{lessonId}/comments` | `/api/learning/lessons/{lessonId}/comments` | Public (ou `X-User-Id`) | Liste des commentaires `publie`, du plus ancien au plus récent |
| POST | `/learning/lessons/{lessonId}/comments` | `/api/learning/lessons/{lessonId}/comments` | Protégé (`X-User-Id` requis) | Ajoute un commentaire (`{"body": "..."}`, 1 à 1000 caractères) → `201` |
| DELETE | `/learning/lessons/{lessonId}/comments/{commentId}` | `/api/learning/lessons/{lessonId}/comments/{commentId}` | Auteur uniquement | Suppression logique (`status = supprime`) → `204` |

Réponse d'un commentaire : `{ "id": 1, "lessonId": 1, "userId": 10, "body": "...", "createdAt": "..." }`.
- `401` sans `X-User-Id` sur `POST`/`DELETE`, `403` si le commentaire appartient à un autre utilisateur, `404` s'il est introuvable ou déjà masqué/supprimé, `400` si le texte ou un identifiant est invalide.
- Les lignes restent en base avec `status` (`publie`, `masque`, `supprime`) pour la modération (M10).

## À regarder plus tard (M6)

| Méthode | Service direct (`:8083`) | Via passerelle (`:8080`) | Accès | Effet |
|---|---|---|---|---|
| GET | `/learning/watch-later` | `/api/learning/watch-later` | Protégé (`X-User-Id` requis) | Liste des leçons enregistrées par l'utilisateur, plus récentes en premier |
| PUT | `/learning/lessons/{lessonId}/watch-later` | `/api/learning/lessons/{lessonId}/watch-later` | Protégé | Ajoute à la liste (idempotent) → `200` avec `{ "lessonId": 1, "addedAt": "..." }` |
| DELETE | `/learning/lessons/{lessonId}/watch-later` | `/api/learning/lessons/{lessonId}/watch-later` | Protégé | Retire de la liste (idempotent) → `204` |

- `401` sans `X-User-Id`, `400` si `lessonId` ou `X-User-Id` est invalide.

## Reprise de lecture (M6)

| Méthode | Service direct (`:8083`) | Via passerelle (`:8080`) | Accès | Effet |
|---|---|---|---|---|
| GET | `/learning/lessons/{lessonId}/progress` | `/api/learning/lessons/{lessonId}/progress` | Protégé | Renvoie la dernière position enregistrée (`lastPositionSeconds: 0` si jamais visionnée) |
| PUT | `/learning/lessons/{lessonId}/progress` | `/api/learning/lessons/{lessonId}/progress` | Protégé | Enregistre/met à jour la position → `200` |

Corps du `PUT` : `{ "chapterId": 3, "lastPositionSeconds": 125 }`.
Réponse : `{ "lessonId": 1, "chapterId": 3, "lastPositionSeconds": 125, "completed": false, "lastViewedAt": "..." }` (`chapterId` et `lastViewedAt` à `null` si aucune progression).
- `watched_seconds` et `is_completed` restent gérés par M9 (historique et progression par chapitre).

## Lancer et tester

```bash
cd learning-service
mvn test
DB_URL=jdbc:postgresql://localhost:5432/savoirplus DB_USER=postgres DB_PASSWORD=postgres mvn spring-boot:run
```
