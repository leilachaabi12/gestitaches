# Plan de test automatisé — User story 2 : Créer une tâche

## Objectif

Vérifier la création d'une tâche rattachée à un projet existant, avec le titre demandé, le statut initial « à faire » et aucun membre assigné. Une nouvelle tâche doit s'ajouter sans modifier les tâches déjà présentes. L'échéance est facultative.

## Fichiers et classes concernés

| Fichier / classe | Rôle |
|---|---|
| `src/main/java/fr/usms/gestitaches/model/Tache.java` | Modèle des données d'une tâche |
| `src/main/java/fr/usms/gestitaches/dao/TacheDAO.java` | Insertion et lecture des tâches par projet |
| `src/main/java/fr/usms/gestitaches/service/TacheService.java` | Validation du titre, du projet et du statut initial |
| `src/main/java/fr/usms/gestitaches/ui/TachePanel.java` | Formulaire Swing de création et liste des tâches |
| `src/test/java/fr/usms/gestitaches/service/TacheServiceTest.java` | Tests automatisés des règles métier de création |
| `src/test/java/fr/usms/gestitaches/dao/TacheDAOTest.java` | Tests automatisés de persistance SQLite |

## Tests automatisés

### `TacheServiceTest`

- Créer « Maquette de la page d'accueil » dans un projet existant : titre conservé, projet correct, statut « à faire », `utilisateur_id` nul.
- Créer avec une échéance nulle : opération acceptée.
- Créer avec description et échéance : valeurs retrouvées.
- Refuser un titre nul ou composé uniquement d'espaces : aucune tâche n'est ajoutée.
- Refuser un statut initial autre que « à faire » : aucune tâche n'est ajoutée.
- Refuser un identifiant de projet inconnu : aucune tâche n'est ajoutée.

### `TacheDAOTest`

- Insérer puis lire une tâche et vérifier l'identifiant généré et les champs stockés.
- Confirmer que `trouverParProjet` ne retourne que les tâches du projet demandé.
- Ajouter une deuxième tâche et vérifier que la première conserve son identifiant et son contenu.
- Vérifier le stockage d'une échéance nulle et la lecture d'une échéance renseignée.

## Résultat attendu

Les refus ne doivent insérer aucune tâche. L'insertion doit uniquement ajouter la nouvelle ligne; aucune tâche existante ne doit être mise à jour ou supprimée. Exécuter `mvn clean test`; les tests de l'US2 doivent réussir.

Les règles du service et les accès DAO sont couverts par des tests automatisés existants. La validation automatisée de l'interaction Swing de `TachePanel` reste à ajouter si une couverture UI automatisée est requise.
