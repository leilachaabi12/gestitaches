# Plan de test automatisé — User story 5 : Filtrer les tâches

## État de l'implémentation

À la rédaction de ce plan, `spec.md` décrit le filtrage par statut ou par membre, mais `TacheDAO`, `TacheService` et `TachePanel` n'exposent pas encore de fonctions de filtre dédiées. Les tests ci-dessous sont donc les tests à créer avec l'implémentation de l'US5; ils ne doivent pas être considérés comme déjà exécutés.

## Fichiers et classes concernés

| Fichier / classe | Rôle |
|---|---|
| `src/main/java/fr/usms/gestitaches/dao/TacheDAO.java` | Requêtes de filtrage paramétrées par projet, statut et membre |
| `src/main/java/fr/usms/gestitaches/service/TacheService.java` | Validation et délégation des filtres |
| `src/main/java/fr/usms/gestitaches/ui/TachePanel.java` | Contrôles de filtre et affichage des résultats |
| `src/test/java/fr/usms/gestitaches/dao/TacheDAOTest.java` | Tests d'intégration SQLite des résultats filtrés |
| `src/test/java/fr/usms/gestitaches/service/TacheServiceTest.java` | Tests de validation et de délégation |

## Tests automatisés à ajouter

### `TacheDAOTest`

- Créer dans un même projet des tâches « à faire », « en cours » et « terminé »; filtrer sur « en cours » et vérifier que seule cette tâche est retournée.
- Créer des tâches affectées à deux membres; filtrer sur le premier membre et vérifier qu'aucune tâche de l'autre membre ni tâche non assignée n'est retournée.
- Vérifier que les filtres restent limités au projet demandé.
- Vérifier qu'un filtre sans résultat renvoie une liste vide.
- Vérifier que les valeurs de statut, membre et projet sont passées par `PreparedStatement`.

### `TacheServiceTest`

- Vérifier que le service renvoie les tâches correspondant au statut demandé.
- Vérifier que le service renvoie uniquement les tâches assignées au membre demandé.
- Vérifier qu'un projet ou membre inexistant est traité explicitement selon la règle métier définie pour le filtre.
- Vérifier que le filtrage ne modifie aucune tâche.

## Interface

Le comportement de `TachePanel` doit être vérifié par un test Swing automatisé si l'infrastructure UI est ajoutée : sélectionner un statut ou un membre actualise la liste visible, et la remise à zéro du filtre restaure toutes les tâches du projet. À défaut, documenter ces scénarios comme tests manuels plutôt que les présenter comme automatisés.

## Résultat attendu

Chaque filtre ne retourne que les tâches qui satisfont le critère choisi, sans effet de bord sur les données. Les tests seront lancés avec `mvn clean test` après l'implémentation de l'US5.
