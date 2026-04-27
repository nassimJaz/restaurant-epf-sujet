package fr.epf.restaurant.dao;

import fr.epf.restaurant.dto.RecommandationDto;
import fr.epf.restaurant.model.Ingredient;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class IngredientDao {
    private final JdbcTemplate jdbc;

    public IngredientDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @NonNull
    private final RowMapper<Ingredient> mapper = (rs, i) -> {
        Ingredient ing = new Ingredient();
        ing.setId(rs.getLong("id"));
        ing.setNom(rs.getString("nom"));
        ing.setUnite(rs.getString("unite"));
        ing.setStockActuel(rs.getDouble("stock_actuel"));
        ing.setSeuilAlerte(rs.getDouble("seuil_alerte"));
        return ing;
    };

    public List<Ingredient> findAll() {
        return jdbc.query("SELECT * FROM INGREDIENT", mapper);
    }

    public Optional<Ingredient> findById(Long id) {
        List<Ingredient> r = jdbc.query("SELECT * FROM INGREDIENT WHERE id = ?", mapper, id);
        return r.stream().findFirst();
    }

    public List<Ingredient> findSousAlerte() {
        return jdbc.query("SELECT * FROM INGREDIENT WHERE stock_actuel < seuil_alerte", mapper);
    }

    public void decrementerStock(Long id, double qte) {
        jdbc.update("UPDATE INGREDIENT SET stock_actuel = stock_actuel - ? WHERE id = ?", qte, id);
    }

    public void incrementerStock(Long id, double qte) {
        jdbc.update("UPDATE INGREDIENT SET stock_actuel = stock_actuel + ? WHERE id = ?", qte, id);
    }

    public List<RecommandationDto> findPrixParFournisseur(Long id) {
        return jdbc.query(
            "SELECT fi.fournisseur_id, f.nom, fi.prix_unitaire " +
            "FROM FOURNISSEUR_INGREDIENT fi " +
            "JOIN FOURNISSEUR f ON f.id = fi.fournisseur_id " +
            "WHERE fi.ingredient_id = ?",
            (rs, i) -> {
                RecommandationDto dto = new RecommandationDto();
                dto.setFournisseurId(rs.getLong("fournisseur_id"));
                dto.setFournisseurNom(rs.getString("nom"));
                dto.setPrixUnitaire(rs.getDouble("prix_unitaire"));
                return dto;
            }, id);
    }

    public Optional<RecommandationDto> findFournisseurLeMoinsCher(Long id) {
        List<RecommandationDto> r = jdbc.query(
            "SELECT fi.fournisseur_id, f.nom, fi.prix_unitaire " +
            "FROM FOURNISSEUR_INGREDIENT fi " +
            "JOIN FOURNISSEUR f ON f.id = fi.fournisseur_id " +
            "WHERE fi.ingredient_id = ? " +
            "ORDER BY fi.prix_unitaire ASC LIMIT 1",
            (rs, i) -> {
                RecommandationDto dto = new RecommandationDto();
                dto.setFournisseurId(rs.getLong("fournisseur_id"));
                dto.setFournisseurNom(rs.getString("nom"));
                dto.setPrixUnitaire(rs.getDouble("prix_unitaire"));
                return dto;
            }, id);
        return r.stream().findFirst();
    }
}
