# Plan de test automatisé — User story 3 : Assigner une tâche à un membre

## Objectif

Vérifier qu'une tâche peut recevoir un seul membre existant comme responsable, qu'un second membre remplace le premier et qu'une tâche peut rester sans responsable. L'assignation à un membre inconnu doit échouer sans altérer l'assignation précédente.

## Fichiers et classes concernés

| Fichier / classe | Rôle |
|---|---|
| `src/main/java/fr/usms/gestitaches/model/Utilisateur.java` | Modèle d'un membre |
| `src/main/java/fr/usms/gestitaches/dao/UtilisateurDAO.java` | Lecture des membres disponibles et recherche par identifiant |
| `src/main/java/fr/usms/gestitaches/dao/TacheDAO.java` | Lecture et mise à jour du responsable d'une tâche |
| `src/main/java/fr/usms/gestitaches/service/TacheService.java` | Validation de l'existence de la tâche et du membre |
| `src/main/java/fr/usms/gestitaches/ui/TachePanel.java` | Liste Swing des tâches et sélection du responsable |
| `src/test/java/fr/usms/gestitaches/service/TacheServiceTest.java` | Tests des règles d'assignation avec membres de test |

## Tests automatisés

### `TacheServiceTest`

- Lister les membres disponibles et vérifier que les membres de test y figurent.
- Assigner un membre existant à une tâche non assignée; vérifier l'identifiant du membre relu.
- Assigner un premier puis un second membre à la même tâche; vérifier que seul le second est responsable.
- Passer une tâche assignée à l'état non assigné (`utilisateur_id = NULL`).
- Tenter d'assigner un identifiant de membre inexistant; vérifier l'exception et la conservation du responsable précédent.
- Tenter d'assigner une tâche inexistante; vérifier le refus sans affecter d'autre tâche.

Les tests créent leurs propres membres dans une base SQLite temporaire. Ils ne doivent pas dépendre des noms ou identifiants présents dans la base de développement.

## Résultat attendu

La tâche conserve toujours au plus un responsable. Chaque refus laisse les données inchangées. Exécuter `mvn clean test`; les tests de l'US3 doivent réussir.

La logique du service est couverte par `TacheServiceTest`. La vérification automatisée du rendu du responsable et de la sélection Swing dans `TachePanel` reste à ajouter si une couverture UI automatisée est requise.
