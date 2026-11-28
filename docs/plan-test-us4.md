# Plan de test automatisé — User story 4 : Changer le statut d'une tâche

## Objectif

Vérifier les transitions permises par la spécification, le refus des statuts invalides et le gel définitif du statut « terminé ».

## Fichiers et classes concernés

| Fichier / classe | Rôle |
|---|---|
| `src/main/java/fr/usms/gestitaches/service/TacheService.java` | Validation du statut et des transitions |
| `src/main/java/fr/usms/gestitaches/dao/TacheDAO.java` | Mise à jour conditionnelle du statut en SQLite |
| `src/main/java/fr/usms/gestitaches/ui/TachePanel.java` | Présentation des transitions disponibles |
| `src/test/java/fr/usms/gestitaches/service/TacheServiceTest.java` | Tests des transitions et refus métier |
| `src/test/java/fr/usms/gestitaches/dao/TacheDAOTest.java` | Tests de persistance et de mise à jour conditionnelle |

## Tests automatisés

### `TacheServiceTest`

- « à faire » → « en cours » : accepter et relire le nouveau statut.
- « à faire » → « terminé » : accepter.
- « en cours » → « terminé » : accepter.
- « en cours » → « à faire » : refuser et conserver « en cours ».
- Statut hors des trois valeurs autorisées : refuser et conserver le statut initial.
- Après passage à « terminé », demander « en cours » : refuser et conserver « terminé ».
- Tâche inexistante : refuser le changement.

### `TacheDAOTest`

- Modifier le statut en conditionnant la requête au statut actuel; vérifier que le statut est persisté.
- Vérifier que titre, description et projet restent identiques après changement de statut.
- Simuler un statut actuel devenu obsolète; vérifier que la mise à jour conditionnelle échoue et ne remplace pas le statut concurrent.

## Résultat attendu

Les transitions valides correspondent exactement à `spec.md`; toute tentative invalide laisse la tâche intacte. Exécuter `mvn clean test`; les tests de l'US4 doivent réussir.

La logique service/DAO est testée. L'état désactivé du contrôle Swing pour une tâche terminée n'a pas encore de test automatisé UI dédié.
