# Règles de travail de l'équipe Savoir+

Ces règles s'appliquent aux deux dépôts : `savoir-plus-backend` et `savoir-plus-frontend`.

## 1. Les branches

| Branche | Rôle | Qui écrit dedans ? |
|---|---|---|
| `main` | Version finale, présentée à l'enseignant | Personne directement : uniquement par Pull Request depuis `dev` |
| `dev` | Travail commun de l'équipe, on y teste l'ensemble | Personne directement : uniquement par Pull Request |
| `type/nom-fonctionnalite` | Le travail d'un membre sur une fonctionnalité | Le membre responsable |

**Nommer sa branche :** `type/nom-de-la-fonctionnalite`, en minuscules avec des tirets.

Exemples : `feat/connexion`, `feat/commentaires`, `fix/recherche-accents`, `docs/readme`.

Une branche = une fonctionnalité (pas une branche par personne).

## 2. Les messages de commit

Format : `type(fonctionnalité): message court`

| Type | Quand l'utiliser |
|---|---|
| `feat` | Nouvelle fonctionnalité |
| `fix` | Correction de bug |
| `docs` | Documentation (README, commentaires) |
| `style` | Mise en forme, sans changer le fonctionnement |
| `refactor` | Réorganisation du code, sans changer le fonctionnement |
| `test` | Ajout ou modification de tests |
| `chore` | Configuration, dépendances, fichiers techniques |

Exemples :
- `feat(connexion): ajout du formulaire de connexion`
- `fix(recherche): correction du filtre par matière`

Faites des **petits commits réguliers** (au moins un par séance de travail) : l'enseignant regarde
les commits de chaque membre.

## 3. Le circuit de travail

1. Se placer sur `dev` et récupérer la dernière version : `git checkout dev` puis `git pull`
2. Créer sa branche : `git checkout -b feat/ma-fonctionnalite`
3. Coder, puis enregistrer : `git add .` puis `git commit -m "feat(...): ..."`
4. Envoyer sa branche sur GitHub : `git push -u origin feat/ma-fonctionnalite`
5. Sur GitHub, ouvrir une **Pull Request** de sa branche vers `dev`
6. Demander une relecture à un autre membre ; corriger si besoin
7. Une fois la PR approuvée (1 approbation), la fusionner, puis supprimer la branche

Une fonctionnalité qui touche le back-end ET le front-end = une branche du même nom dans
chaque dépôt, et une Pull Request dans chaque dépôt (indiquer le lien de l'autre PR dans la description).

## 4. Interdits

- Ne jamais envoyer de mot de passe, de clé ou de fichier `.env` (les dépôts sont publics).
  Mettre un fichier `.env.example` avec des valeurs factices à la place.
- Ne jamais approuver sa propre Pull Request « pour aller vite ».
- Ne pas fusionner une PR qui casse le lancement du projet.

## 5. Code produit avec l'IA

L'énoncé l'autorise si on sait l'expliquer. Si une partie importante de votre code vient d'un
outil d'IA, indiquez-le dans la description de votre Pull Request pour qu'on puisse le déclarer
dans le rapport.
