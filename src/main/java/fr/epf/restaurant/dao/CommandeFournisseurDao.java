package fr.epf.restaurant.dao;

import fr.epf.restaurant.model.CommandeFournisseur;
import fr.epf.restaurant.model.Fournisseur;
import fr.epf.restaurant.model.Ingredient;
import fr.epf.restaurant.model.LigneCommandeFournisseur;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class CommandeFournisseurDao {
    private final JdbcTemplate jdbc;

    public CommandeFournisseurDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<CommandeFournisseur> findAll(String statut) {
        String sql = "SELECT cf.*, f.nom, f.contact, f.email " +
                     "FROM COMMANDE_FOURNISSEUR cf JOIN FOURNISSEUR f ON f.id = cf.fournisseur_id";
        if (statut != null) {
            return jdbc.query(sql + " WHERE cf.statut = ?", (rs, i) -> mapCommande(rs), statut);
        }
        return jdbc.query(sql, (rs, i) -> mapCommande(rs));
    }

    private CommandeFournisseur mapCommande(java.sql.ResultSet rs) throws java.sql.SQLException {
        CommandeFournisseur cmd = new CommandeFournisseur();
        cmd.setId(rs.getLong("id"));
        cmd.setStatut(rs.getString("statut"));
        cmd.setDateCommande(rs.getTimestamp("date_commande").toLocalDateTime());
        Fournisseur f = new Fournisseur();
        f.setId(rs.getLong("fournisseur_id"));
        f.setNom(rs.getString("nom"));
        f.setContact(rs.getString("contact"));
        f.setEmail(rs.getString("email"));
        cmd.setFournisseur(f);
        return cmd;
    }

    public Optional<CommandeFournisseur> findById(Long id) {
        List<CommandeFournisseur> r = jdbc.query(
            "SELECT cf.*, f.nom, f.contact, f.email " +
            "FROM COMMANDE_FOURNISSEUR cf JOIN FOURNISSEUR f ON f.id = cf.fournisseur_id " +
            "WHERE cf.id = ?",
            (rs, i) -> {
                CommandeFournisseur cmd = mapCommande(rs);
                cmd.setLignes(findLignesByCommandeId(id));
                return cmd;
            }, id);
        return r.stream().findFirst();
    }

    private List<LigneCommandeFournisseur> findLignesByCommandeId(Long id) {
        return jdbc.query(
            "SELECT lcf.*, i.nom, i.unite " +
            "FROM LIGNE_COMMANDE_FOURNISSEUR lcf JOIN INGREDIENT i ON i.id = lcf.ingredient_id " +
            "WHERE lcf.commande_fournisseur_id = ?",
            (rs, i) -> {
                LigneCommandeFournisseur l = new LigneCommandeFournisseur();
                l.setId(rs.getLong("id"));
                l.setCommandeFournisseurId(rs.getLong("commande_fournisseur_id"));
                l.setQuantiteCommandee(rs.getDouble("quantite_commandee"));
                l.setPrixUnitaire(rs.getDouble("prix_unitaire"));
                Ingredient ing = new Ingredient();
                ing.setId(rs.getLong("ingredient_id"));
                ing.setNom(rs.getString("nom"));
                ing.setUnite(rs.getString("unite"));
                l.setIngredient(ing);
                return l;
            }, id);
    }

    public Long save(Long fournisseurId) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            var ps = con.prepareStatement(
                "INSERT INTO COMMANDE_FOURNISSEUR (fournisseur_id, date_commande, statut) " +
                "VALUES (?, NOW(), 'EN_ATTENTE')",
                new String[] { "ID" });
            ps.setLong(1, fournisseurId);
            return ps;
        }, kh);
        return Objects.requireNonNull(kh.getKey()).longValue();
    }

    public void addLigne(Long commandeId, Long ingredientId, double quantite, double prixUnitaire) {
        jdbc.update("INSERT INTO LIGNE_COMMANDE_FOURNISSEUR " +
            "(commande_fournisseur_id, ingredient_id, quantite_commandee, prix_unitaire) " +
            "VALUES (?,?,?,?)",
            commandeId, ingredientId, quantite, prixUnitaire);
    }

    public void updateStatut(Long id, String statut) {
        jdbc.update("UPDATE COMMANDE_FOURNISSEUR SET statut = ? WHERE id = ?", statut, id);
    }

    public void delete(Long id) {
        jdbc.update("DELETE FROM LIGNE_COMMANDE_FOURNISSEUR WHERE commande_fournisseur_id = ?", id);
        jdbc.update("DELETE FROM COMMANDE_FOURNISSEUR WHERE id = ?", id);
    }
}
