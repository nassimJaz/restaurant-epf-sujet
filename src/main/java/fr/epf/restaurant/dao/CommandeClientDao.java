package fr.epf.restaurant.dao;

import fr.epf.restaurant.model.Client;
import fr.epf.restaurant.model.CommandeClient;
import fr.epf.restaurant.model.LigneCommandeClient;
import fr.epf.restaurant.model.Plat;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class CommandeClientDao {
    private final JdbcTemplate jdbc;

    public CommandeClientDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<CommandeClient> findAll(String statut) {
        String sql = "SELECT cc.*, c.nom, c.prenom, c.email, c.telephone " +
                     "FROM COMMANDE_CLIENT cc JOIN CLIENT c ON c.id = cc.client_id";
        if (statut != null) {
            return jdbc.query(sql + " WHERE cc.statut = ?", (rs, i) -> mapCommande(rs), statut);
        }
        return jdbc.query(sql, (rs, i) -> mapCommande(rs));
    }

    private CommandeClient mapCommande(java.sql.ResultSet rs) throws java.sql.SQLException {
        CommandeClient cmd = new CommandeClient();
        cmd.setId(rs.getLong("id"));
        cmd.setStatut(rs.getString("statut"));
        cmd.setDateCommande(rs.getTimestamp("date_commande").toLocalDateTime());
        Client c = new Client();
        c.setId(rs.getLong("client_id"));
        c.setNom(rs.getString("nom"));
        c.setPrenom(rs.getString("prenom"));
        c.setEmail(rs.getString("email"));
        c.setTelephone(rs.getString("telephone"));
        cmd.setClient(c);
        return cmd;
    }

    public Optional<CommandeClient> findById(Long id) {
        List<CommandeClient> r = jdbc.query(
            "SELECT cc.*, c.nom, c.prenom, c.email, c.telephone " +
            "FROM COMMANDE_CLIENT cc JOIN CLIENT c ON c.id = cc.client_id " +
            "WHERE cc.id = ?",
            (rs, i) -> {
                CommandeClient cmd = mapCommande(rs);
                cmd.setLignes(findLignesByCommandeId(id));
                return cmd;
            }, id);
        return r.stream().findFirst();
    }

    private List<LigneCommandeClient> findLignesByCommandeId(Long id) {
        return jdbc.query(
            "SELECT lcc.*, p.nom, p.prix, p.description " +
            "FROM LIGNE_COMMANDE_CLIENT lcc JOIN PLAT p ON p.id = lcc.plat_id " +
            "WHERE lcc.commande_client_id = ?",
            (rs, i) -> {
                LigneCommandeClient l = new LigneCommandeClient();
                l.setId(rs.getLong("id"));
                l.setCommandeClientId(rs.getLong("commande_client_id"));
                l.setQuantite(rs.getInt("quantite"));
                Plat p = new Plat();
                p.setId(rs.getLong("plat_id"));
                p.setNom(rs.getString("nom"));
                p.setPrix(rs.getDouble("prix"));
                p.setDescription(rs.getString("description"));
                l.setPlat(p);
                return l;
            }, id);
    }

    public Long save(Long clientId) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            var ps = con.prepareStatement(
                "INSERT INTO COMMANDE_CLIENT (client_id, date_commande, statut) " +
                "VALUES (?, NOW(), 'EN_ATTENTE')",
                new String[] { "ID" });
            ps.setLong(1, clientId);
            return ps;
        }, kh);
        return Objects.requireNonNull(kh.getKey()).longValue();
    }

    public void addLigne(Long commandeId, Long platId, int quantite) {
        jdbc.update("INSERT INTO LIGNE_COMMANDE_CLIENT (commande_client_id, plat_id, quantite) VALUES (?,?,?)",
            commandeId, platId, quantite);
    }

    public void updateStatut(Long id, String statut) {
        jdbc.update("UPDATE COMMANDE_CLIENT SET statut = ? WHERE id = ?", statut, id);
    }

    public void delete(Long id) {
        jdbc.update("DELETE FROM LIGNE_COMMANDE_CLIENT WHERE commande_client_id = ?", id);
        jdbc.update("DELETE FROM COMMANDE_CLIENT WHERE id = ?", id);
    }
}
