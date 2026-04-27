package fr.epf.restaurant.dao;

import fr.epf.restaurant.model.Client;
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
public class ClientDao {
    private final JdbcTemplate jdbc;

    public ClientDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @NonNull
    private final RowMapper<Client> mapper = (rs, i) -> {
        Client c = new Client();
        c.setId(rs.getLong("id"));
        c.setNom(rs.getString("nom"));
        c.setPrenom(rs.getString("prenom"));
        c.setEmail(rs.getString("email"));
        c.setTelephone(rs.getString("telephone"));
        return c;
    };

    public List<Client> findAll() {
        return jdbc.query("SELECT * FROM CLIENT", mapper);
    }

    public Optional<Client> findById(Long id) {
        List<Client> r = jdbc.query("SELECT * FROM CLIENT WHERE id = ?", mapper, id);
        return r.stream().findFirst();
    }

    public Long save(Client client) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO CLIENT (nom, prenom, email, telephone) VALUES (?,?,?,?)",
                new String[] { "ID" });
            ps.setString(1, client.getNom());
            ps.setString(2, client.getPrenom());
            ps.setString(3, client.getEmail());
            ps.setString(4, client.getTelephone());
            return ps;
        }, kh);
        return Objects.requireNonNull(kh.getKey()).longValue();
    }
}
