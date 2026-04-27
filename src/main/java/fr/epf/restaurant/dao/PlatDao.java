package fr.epf.restaurant.dao;

import fr.epf.restaurant.model.Ingredient;
import fr.epf.restaurant.model.Plat;
import fr.epf.restaurant.model.PlatIngredient;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class PlatDao {
    private final JdbcTemplate jdbc;

    public PlatDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @NonNull
    private final RowMapper<Plat> mapper = (rs, i) -> {
        Plat p = new Plat();
        p.setId(rs.getLong("id"));
        p.setNom(rs.getString("nom"));
        p.setDescription(rs.getString("description"));
        p.setPrix(rs.getDouble("prix"));
        return p;
    };

    public List<Plat> findAll() {
        return jdbc.query("SELECT * FROM PLAT", mapper);
    }

    public Optional<Plat> findById(Long id) {
        List<Plat> r = jdbc.query("SELECT * FROM PLAT WHERE id = ?", mapper, id);
        return r.stream().findFirst();
    }

    public Optional<Plat> findWithIngredients(Long id) {
        return findById(id).map(plat -> {
            List<PlatIngredient> ingredients = jdbc.query(
                "SELECT pi.quantite_requise, i.id, i.nom, i.unite, i.stock_actuel, i.seuil_alerte " +
                "FROM PLAT_INGREDIENT pi " +
                "JOIN INGREDIENT i ON i.id = pi.ingredient_id " +
                "WHERE pi.plat_id = ?",
                (rs, i) -> {
                    Ingredient ing = new Ingredient();
                    ing.setId(rs.getLong("id"));
                    ing.setNom(rs.getString("nom"));
                    ing.setUnite(rs.getString("unite"));
                    ing.setStockActuel(rs.getDouble("stock_actuel"));
                    ing.setSeuilAlerte(rs.getDouble("seuil_alerte"));
                    return new PlatIngredient(ing, rs.getDouble("quantite_requise"));
                }, id);
            plat.setIngredients(ingredients);
            return plat;
        });
    }

    public Long save(Plat plat) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO PLAT (nom, description, prix) VALUES (?,?,?)",
                new String[] { "ID" });
            ps.setString(1, plat.getNom());
            ps.setString(2, plat.getDescription());
            ps.setDouble(3, plat.getPrix());
            return ps;
        }, kh);
        return Objects.requireNonNull(kh.getKey()).longValue();
    }
}
