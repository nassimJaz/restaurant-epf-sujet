package fr.epf.restaurant.dao;

import fr.epf.restaurant.dto.PrixIngredientDto;
import fr.epf.restaurant.model.Fournisseur;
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
public class FournisseurDao {
    private final JdbcTemplate jdbc;

    public FournisseurDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @NonNull
    private final RowMapper<Fournisseur> mapper = (rs, i) -> {
        Fournisseur f = new Fournisseur();
        f.setId(rs.getLong("id"));
        f.setNom(rs.getString("nom"));
        f.setContact(rs.getString("contact"));
        f.setEmail(rs.getString("email"));
        return f;
    };

    public List<Fournisseur> findAll() {
        return jdbc.query("SELECT * FROM FOURNISSEUR", mapper);
    }

    public Optional<Fournisseur> findById(Long id) {
        List<Fournisseur> r = jdbc.query("SELECT * FROM FOURNISSEUR WHERE id = ?", mapper, id);
        return r.stream().findFirst();
    }

    public Long save(Fournisseur f) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO FOURNISSEUR (nom, contact, email) VALUES (?,?,?)",
                new String[] { "ID" });
            ps.setString(1, f.getNom());
            ps.setString(2, f.getContact());
            ps.setString(3, f.getEmail());
            return ps;
        }, kh);
        return Objects.requireNonNull(kh.getKey()).longValue();
    }

    public List<PrixIngredientDto> findCatalogue(Long id) {
        return jdbc.query(
            "SELECT fi.ingredient_id, i.nom as ingredient_nom, i.unite as ingredient_unite, fi.prix_unitaire " +
            "FROM FOURNISSEUR_INGREDIENT fi " +
            "JOIN INGREDIENT i ON i.id = fi.ingredient_id " +
            "WHERE fi.fournisseur_id = ?",
            (rs, i) -> {
                PrixIngredientDto dto = new PrixIngredientDto();
                dto.setIngredientId(rs.getLong("ingredient_id"));
                dto.setIngredientNom(rs.getString("ingredient_nom"));
                dto.setIngredientUnite(rs.getString("ingredient_unite"));
                dto.setPrixUnitaire(rs.getDouble("prix_unitaire"));
                return dto;
            }, id);
    }
}
