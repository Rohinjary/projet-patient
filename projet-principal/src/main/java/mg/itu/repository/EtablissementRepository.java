package mg.itu.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;

import mg.itu.model.Etablissement;

public class EtablissementRepository {

    private JdbcTemplate jdbcTemplate;

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Etablissement> findAll() {
        return jdbcTemplate.query("SELECT id, nom FROM etablissement ORDER BY nom, id", (rs, rowNum) -> {
            Etablissement element = new Etablissement();
            element.setId(rs.getInt("id"));
            element.setNom(rs.getString("nom"));
            return element;
        });
    }
}
