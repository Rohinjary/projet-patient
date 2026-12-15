package mg.itu.repository;

import org.springframework.dao.support.DataAccessUtils;
import org.springframework.jdbc.core.JdbcTemplate;

public class MedecinRepository {

    private JdbcTemplate jdbcTemplate;

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Integer findIdByLogin(String login) {
        return DataAccessUtils.singleResult(jdbcTemplate.query("""
                SELECT m.id
                FROM medecin m
                JOIN utilisateur u ON u.id = m.utilisateur_id
                WHERE u.login = ?
                """, (rs, rowNum) -> rs.getInt("id"), login));
    }
}
