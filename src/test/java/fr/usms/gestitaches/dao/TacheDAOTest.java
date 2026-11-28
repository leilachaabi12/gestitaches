package fr.usms.gestitaches.dao;

import fr.usms.gestitaches.model.Tache;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TacheDAOTest {

    private static Path baseTemporaire;
    private ProjetDAO projetDAO;
    private TacheDAO tacheDAO;
    private int projetId;

    @BeforeAll
    static void ouvrirBaseTemporaire() throws Exception {
        baseTemporaire = Files.createTempFile("gestitaches-us2-dao-", ".db");
        Files.deleteIfExists(baseTemporaire);
        System.setProperty("gestitaches.db.url",
                "jdbc:sqlite:" + baseTemporaire.toAbsolutePath());
    }

    @AfterAll
    static void fermerBaseTemporaire() throws Exception {
        System.clearProperty("gestitaches.db.url");
        Files.deleteIfExists(baseTemporaire);
    }

    @BeforeEach
    void initialiserDaos() throws Exception {
        Files.deleteIfExists(baseTemporaire);
        projetDAO = new ProjetDAO();
        try (Connection connexion = DatabaseConnection.getConnection();
             Statement instruction = connexion.createStatement()) {
            instruction.execute("""
                    CREATE TABLE utilisateur (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        nom TEXT NOT NULL,
                        email TEXT NOT NULL UNIQUE
                    )
                    """);
        }
        tacheDAO = new TacheDAO();
        projetId = projetDAO.creer("Projet test").getId();
    }

    @Test
    void creerEtRelireUneTacheAvecEcheanceNulle() {
        Tache creee = tacheDAO.creer(new Tache(null, "Maquette", null, "à faire",
                null, null, null, projetId));
        List<Tache> taches = tacheDAO.trouverParProjet(projetId);

        assertNotNull(creee.getId());
        assertEquals(1, taches.size());
        assertEquals("Maquette", taches.get(0).getTitre());
        assertEquals("à faire", taches.get(0).getStatut());
        assertNull(taches.get(0).getEcheance());
        assertNull(taches.get(0).getUtilisateurId());
        assertEquals(projetId, taches.get(0).getProjetId());
    }

    @Test
    void conserverDescriptionEtEcheance() {
        LocalDate echeance = LocalDate.of(2026, 12, 1);
        tacheDAO.creer(new Tache(null, "Maquette", "Créer une première version",
                "à faire", echeance, null, null, projetId));

        Tache tache = tacheDAO.trouverParProjet(projetId).getFirst();

        assertEquals("Créer une première version", tache.getDescription());
        assertEquals(echeance, tache.getEcheance());
    }

    @Test
    void ajouterUneTacheSansModifierLesTachesExistantes() {
        Tache premiere = tacheDAO.creer(new Tache(null, "Première tâche", null,
                "à faire", null, null, null, projetId));
        tacheDAO.creer(new Tache(null, "Nouvelle tâche", null,
                "à faire", null, null, null, projetId));

        List<Tache> taches = tacheDAO.trouverParProjet(projetId);

        assertEquals(2, taches.size());
        assertEquals(premiere.getId(), taches.getFirst().getId());
        assertEquals("Première tâche", taches.getFirst().getTitre());
    }

    @Test
    void changerLeStatutSansModifierLesAutresChamps() {
        Tache creee = tacheDAO.creer(new Tache(null, "Maquette", "Description",
                "à faire", null, null, null, projetId));

        boolean modifiee = tacheDAO.changerStatut(creee.getId(), "à faire", "en cours");
        Tache relue = tacheDAO.trouverParId(creee.getId());

        assertTrue(modifiee);
        assertEquals("en cours", relue.getStatut());
        assertEquals("Maquette", relue.getTitre());
        assertEquals("Description", relue.getDescription());
        assertEquals(projetId, relue.getProjetId());
    }

    @Test
    void refuserLaMiseAJourSiLeStatutCourantEstDevenuObsolete() {
        Tache creee = tacheDAO.creer(new Tache(null, "Maquette", null,
                "à faire", null, null, null, projetId));
        tacheDAO.changerStatut(creee.getId(), "à faire", "en cours");

        boolean modifiee = tacheDAO.changerStatut(creee.getId(), "à faire", "terminé");

        assertFalse(modifiee);
        assertEquals("en cours", tacheDAO.trouverParId(creee.getId()).getStatut());
    }

    @Test
    void filtrerParStatutDansLeProjetSansInclureLesAutresProjets() {
        tacheDAO.creer(new Tache(null, "À faire", null, "à faire",
                null, null, null, projetId));
        tacheDAO.creer(new Tache(null, "En cours", null, "en cours",
                null, null, null, projetId));
        int autreProjetId = projetDAO.creer("Autre projet").getId();
        tacheDAO.creer(new Tache(null, "Autre projet", null, "en cours",
                null, null, null, autreProjetId));

        List<Tache> resultats = tacheDAO.trouverParProjetEtStatut(projetId, "en cours");

        assertEquals(List.of("En cours"),
                resultats.stream().map(Tache::getTitre).toList());
        assertEquals(2, tacheDAO.trouverParProjet(projetId).size());
    }

    @Test
    void filtrerParMembreSansInclureLesAutresMembresOuTachesNonAssignees() throws Exception {
        int aliceId = creerUtilisateur("Alice");
        int bobId = creerUtilisateur("Bob");
        tacheDAO.creer(new Tache(null, "Alice 1", null, "à faire",
                null, null, aliceId, projetId));
        tacheDAO.creer(new Tache(null, "Alice 2", null, "en cours",
                null, null, aliceId, projetId));
        tacheDAO.creer(new Tache(null, "Bob", null, "à faire",
                null, null, bobId, projetId));
        tacheDAO.creer(new Tache(null, "Non assignée", null, "à faire",
                null, null, null, projetId));

        List<Tache> resultats = tacheDAO.trouverParProjetEtUtilisateur(projetId, aliceId);

        assertEquals(List.of("Alice 1", "Alice 2"),
                resultats.stream().map(Tache::getTitre).toList());
        assertTrue(resultats.stream().allMatch(tache -> aliceId == tache.getUtilisateurId()));
    }

    @Test
    void traiterLeStatutRechercheCommeUneValeurEtNonCommeDuSql() {
        tacheDAO.creer(new Tache(null, "Tâche", null, "en cours",
                null, null, null, projetId));

        List<Tache> resultats =
                tacheDAO.trouverParProjetEtStatut(projetId, "' OR 1=1 --");

        assertTrue(resultats.isEmpty());
    }

    private int creerUtilisateur(String nom) throws SQLException {
        String sql = "INSERT INTO utilisateur (nom, email) VALUES (?, ?)";
        try (Connection connexion = DatabaseConnection.getConnection();
             PreparedStatement instruction =
                     connexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            instruction.setString(1, nom);
            instruction.setString(2, nom.toLowerCase() + "@example.test");
            instruction.executeUpdate();
            try (ResultSet clefs = instruction.getGeneratedKeys()) {
                if (!clefs.next()) {
                    throw new SQLException("Aucun identifiant de test généré.");
                }
                return clefs.getInt(1);
            }
        }
    }
}
