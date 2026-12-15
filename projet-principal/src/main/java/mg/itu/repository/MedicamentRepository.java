package mg.itu.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;

import mg.itu.model.Medicament;

public class MedicamentRepository {

    private JdbcTemplate jdbcTemplate;

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Medicament> findAll() {
        return jdbcTemplate.query("SELECT id, nom FROM medicament ORDER BY nom, id", (rs, rowNum) -> {
            Medicament element = new Medicament();
            element.setId(rs.getInt("id"));
            element.setNom(rs.getString("nom"));
            return element;
        });
    }
}
