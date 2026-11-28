# Plan de test — User story 1 : Créer un projet

## Objectif

Vérifier qu'un projet peut être créé avec un nom obligatoire, qu'il est persisté et visible dans l'application, qu'une description est facultative, et que les entrées invalides ou les doublons sont refusés sans créer de ligne supplémentaire.

## Modifications et classes concernées

| Fichier / classe | Rôle dans l'US1 | Vérifications associées |
|---|---|---|
| `src/main/java/fr/usms/gestitaches/model/Projet.java` | Modèle de projet contenant l'identifiant, le nom et la description facultative | Les valeurs sont conservées lors de la création et de la lecture |
| `src/main/java/fr/usms/gestitaches/dao/ProjetDAO.java` | Initialise et accède à la table `projet`; crée, recherche et liste les projets avec JDBC paramétré | Insertion, identifiant généré, lecture par identifiant, liste et doublon |
| `src/main/java/fr/usms/gestitaches/service/ProjetService.java` | Valide et normalise le nom et la description; refuse les doublons avant insertion | Nom vide, espaces de bord, description facultative et doublon |
| `src/main/java/fr/usms/gestitaches/ui/MainFrame.java` | Formulaire Swing du nom et de la description, liste et fiche de projet | Affichage après création et messages d'erreur |
| `src/main/java/fr/usms/gestitaches/App.java` | Point d'entrée Swing de l'application | Démarrage de l'interface sur l'EDT |
| `schema.sql` | Déclare la table des projets, dont le nom obligatoire et unique | Cohérence des contraintes de persistance |
| `src/test/java/fr/usms/gestitaches/service/ProjetServiceTest.java` | Tests automatisés des règles métier avec une base SQLite temporaire | Cas métier et limites décrits ci-dessous |
| `src/test/java/fr/usms/gestitaches/dao/ProjetDAOTest.java` | Tests automatisés des opérations DAO avec une base SQLite temporaire | Création, lectures et liste |

## Tests automatisés

### `ProjetServiceTest`

| Test | Préparation et action | Résultat attendu |
|---|---|---|
| Création avec nom valide | Créer « Site web » sans description | Le projet porte ce nom, sa description vaut `NULL` et il apparaît dans la liste |
| Description fournie | Créer « Site web » avec « Refonte du site vitrine » entourée d'espaces | La description est normalisée et retrouvée après lecture depuis la base |
| Description vide | Créer un projet avec une description composée d'espaces | La description est stockée comme `NULL` |
| Normalisation du nom | Créer avec «  Inventaire  » | Le nom est enregistré comme « Inventaire » |
| Nom vide | Créer avec une chaîne vide | `IllegalArgumentException`; aucune ligne créée |
| Nom composé d'espaces | Créer avec «   » | `IllegalArgumentException`; aucune ligne créée |
| Nom déjà utilisé | Créer deux fois « Site web » | Le second appel lève `IllegalArgumentException`; une seule ligne subsiste |

### `ProjetDAOTest`

| Test | Action | Résultat attendu |
|---|---|---|
| Création et lecture | Créer un projet puis le relire par identifiant | Identifiant généré, nom et description identiques |
| Description absente | Créer sans description | La lecture retourne une description `NULL` |
| Liste de projets | Insérer deux projets puis lister | La liste contient les deux projets |
| Recherche de doublon | Insérer un projet puis appeler `existeParNom` | La recherche retourne `true` |
| Liste initialement vide | Ne créer aucun projet puis lister | La liste est vide |

## Vérifications manuelles de l'interface

1. Lancer l'application et créer un projet avec un nom et une description.
2. Vérifier que le projet apparaît dans la liste et que sa fiche affiche le nom et la description.
3. Créer un projet sans description; vérifier que l'opération réussit et que la fiche indique qu'il n'a pas de description.
4. Tenter de créer un projet sans nom puis un doublon; vérifier le message de refus et l'absence de nouvelle entrée.
5. Fermer puis relancer l'application et vérifier que les projets sont toujours présents.

## Exécution et critères de réussite

Lancer la suite automatisée depuis la racine du dépôt :

```text
mvn clean test
```

Le plan est réussi si les tests `ProjetServiceTest` et `ProjetDAOTest` passent, qu'aucun projet supplémentaire n'est créé lors d'un refus, et que les vérifications manuelles de l'interface correspondent aux critères de l'US1 dans `spec.md`.
