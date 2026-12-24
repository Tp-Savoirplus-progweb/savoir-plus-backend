# Savoir+ — Modèle de données (version finale, M3)

Une seule base PostgreSQL 16, un schéma par service. Chaque service applique ses migrations Flyway sur son propre schéma.

| Service | Schéma | Responsable | Contenu |
|---|---|---|---|
| Authentification | `auth` | M4 (avec M2) | comptes, rôles, jetons révoqués |
| Catalogue | `catalogue` | M5 et M3 | pays, systèmes, cycles, classes, matières, chapitres, leçons, recherche |
| Interactions | `interactions` | M6, M9, M10 | reprise de lecture, progression, vues, j'aime, à regarder plus tard, commentaires, modération |
| Abonnement | `abonnement` | M7 et M1 | formules, abonnements, paiements simulés, notifications |

Les statistiques du tableau de bord (M1) n'ont pas de table : elles sont calculées à la demande à partir des schémas `catalogue` et `interactions`.

## 1. Règle d'architecture : pas de clé étrangère entre services

Une clé étrangère ne peut pas traverser un schéma appartenant à un autre service sans rendre les services dépendants au niveau de la base. Les identifiants inter-services sont donc de simples colonnes entières (par exemple `interactions.lesson_progress.lesson_id`), vérifiées par l'API. Les clés étrangères restent utilisées à l'intérieur de chaque schéma.

Conséquence à gérer dans le code : lorsqu'une leçon est supprimée dans `catalogue`, le service doit appeler `interactions` et `abonnement` pour nettoyer les lignes qui la référencent (progression, likes, commentaires, notifications). Le même principe s'applique à la suppression d'un compte.

## 2. Schéma `auth`

| Table | Rôle | Points clés |
|---|---|---|
| `app_user` | Élèves et administrateurs | e-mail unique sans casse, mot de passe BCrypt, `role` (eleve/admin), `class_id` obligatoire pour un élève, `langue` (fr/en), `is_active` |
| `revoked_token` | Jetons JWT révoqués à la déconnexion | `jti` clé primaire, purgée après `expires_at` |

## 3. Schéma `catalogue`

Hiérarchie : Pays > Système éducatif > Cycle > Classe ; Matière ; Classe + Matière > Chapitre > Leçon.

| Table | Rôle | Points clés |
|---|---|---|
| `country` | Pays | code ISO (CM), nom FR et EN |
| `educational_system` | Système (francophone, anglophone) | rattaché à un pays |
| `cycle` | Cycle | rattaché à un système, ordre d'affichage |
| `class` | Classe (3e, 4e…) | rattachée à un cycle |
| `subject` | Matière | couleur d'affichage (`color_hex`) |
| `class_subject` | Matière enseignée dans une classe | clé composée |
| `chapter` | Chapitre | unique par classe, matière et titre |
| `lesson` | Leçon | statut `brouillon` ou `publiee` ; vidéo et miniatures stockées sur le serveur ; `is_premium` ; `view_count` ; recherche plein texte |

Règles :
- Une leçon publiée a une date de publication et une vidéo. Un brouillon n'est visible que par l'administrateur (filtre côté API).
- La recherche utilise `search_vector` (français, titre pondéré plus que la description), indexé en GIN. `pg_trgm` accélère la correspondance partielle sur le titre.
- Les libellés des taxonomies ont une version anglaise (`name_en`). Les titres et descriptions des leçons restent en français : c'est du contenu, pas de l'interface.

## 4. Schéma `interactions`

| Table | Rôle | Points clés |
|---|---|---|
| `lesson_progress` | Reprise de lecture, progression | clé (utilisateur, leçon) ; `chapter_id` pour la progression par chapitre ; `is_completed` |
| `lesson_view` | Journal des visionnages | alimente le compteur et les statistiques ; `user_id` nul pour un visiteur |
| `lesson_like` | J'aime | clé (utilisateur, leçon) |
| `watch_later` | « À regarder plus tard » | clé (utilisateur, leçon) |
| `comment` | Commentaires | `status` : publie, masque, supprime (jamais supprimé physiquement) |
| `moderation_action` | Trace des actions de modération | masquer, supprimer ou rétablir, avec l'administrateur et le motif |

Progression par chapitre : nombre de leçons terminées du chapitre / nombre total de leçons publiées du chapitre (ce total vient du service catalogue).

## 5. Schéma `abonnement`

| Table | Rôle | Points clés |
|---|---|---|
| `subscription_plan` | Formules (mensuel, annuel) | prix et durée modifiables par l'admin ; `is_active` |
| `subscription` | Abonnement d'un élève | statut active, resiliee, expiree ; `cancelled_at` obligatoire si résiliée |
| `simulated_payment` | Paiement fictif | fournisseur MTN MoMo ou Orange Money ; numéro masqué ; aucune transaction réelle |
| `notification` | « Nouvelle leçon dans ma classe » | unique par (utilisateur, leçon, type) pour éviter les doublons ; `read_at` pour la pastille |

Règle : un élève n'a qu'un seul abonnement en cours (actif, ou résilié mais encore valable). Contrainte : index unique partiel.

## 6. Décisions à valider avec l'équipe

1. **Les 6 bonus** : le sujet limite à deux ou trois bonus bien réalisés. Le modèle couvre tous les bonus, mais chaque table de bonus peut être supprimée sans toucher au reste. Tables concernées : `lesson_view` et les statistiques (tableau de bord), `lesson_progress` avec `chapter_id` (progression), `moderation_action` (modération), `subscription*` et `simulated_payment` (abonnement), `notification` (notifications), `lesson.thumbnail_small_path` (économie de données).
2. **Qualité vidéo** : le sujet interdit le transcodage multi-résolutions. Il n'y a donc pas de table de qualités. Le mode économie de données repose sur les miniatures allégées et le chargement à la demande.
3. **Authentification** : le modèle ne suppose pas JWT ou sessions. `revoked_token` ne sert qu'à la déconnexion par JWT ; si le choix est la session, cette table peut être supprimée.
4. **Compteur de vues** : `lesson.view_count` est mis à jour par le service interactions lors de chaque lecture, à partir de `lesson_view`. Les deux doivent être cohérents : en cas d'écart, `lesson_view` fait foi.

## 7. Mise en place dans les services

Dans chaque service Spring Boot (exemple pour `catalogue`) :

```properties
spring.datasource.url=${DB_URL}
spring.flyway.schemas=catalogue
spring.flyway.create-schemas=true
spring.jpa.properties.hibernate.default_schema=catalogue
spring.jpa.hibernate.ddl-auto=validate
```

Les fichiers à copier :
- `migrations/<service>/V1__init.sql` vers `src/main/resources/db/migration/` du service ;
- `seed/*.sql` vers un dossier `db/seed/` à n'exécuter qu'avec le profil `dev` (jamais en production).

Ordre des données de démonstration : catalogue, puis auth, interactions, abonnement. Les identifiants sont fixes pour que les seeds restent cohérents entre services.

## 8. Vérification effectuée

- Migrations des quatre schémas appliquées sans erreur sur PostgreSQL 16.
- Données de démonstration chargées : 11 leçons, 3 comptes, 2 formules, 5 visionnages, 2 commentaires.
- Recherche plein texte en français : « triangle » renvoie les deux leçons du chapitre, « tension » renvoie les deux leçons d'électricité.
- Contraintes vérifiées : leçon publiée sans vidéo refusée, élève sans classe refusé, commentaire vide refusé, deuxième abonnement en cours refusé, double progression refusée.
- L'extension `pg_trgm` n'était pas disponible dans l'environnement de test. Elle est incluse dans PostgreSQL standard, mais à vérifier sur la base hébergée (Neon) avant la démonstration.
