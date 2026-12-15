package mg.itu.repository;

import java.util.List;

import org.springframework.dao.support.DataAccessUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import mg.itu.model.Consultation;

public class ConsultationRepository {

    private static final String SELECT_CONSULTATION = """
            SELECT c.id, c.patient_id, c.medecin_id, c.etablissement_id,
                   TO_CHAR(c.date_heure, 'YYYY-MM-DD HH24:MI') AS date_heure,
                   c.temperature, c.pouls, c.tension_systolique, c.tension_diastolique, c.poids,
                   CONCAT_WS(' ', m.prenom, m.nom) AS medecin,
                   e.nom AS etablissement
            FROM consultation c
            JOIN medecin m ON m.id = c.medecin_id
            JOIN etablissement e ON e.id = c.etablissement_id
            """;

    private static final RowMapper<Consultation> ROW_MAPPER = (rs, rowNum) -> {
        Consultation consultation = new Consultation();
        consultation.setId(rs.getInt("id"));
        consultation.setPatientId(rs.getInt("patient_id"));
        consultation.setMedecinId(rs.getInt("medecin_id"));
        consultation.setEtablissementId(rs.getInt("etablissement_id"));
        consultation.setDateHeure(rs.getString("date_heure"));
        consultation.setTemperature(rs.getDouble("temperature"));
        consultation.setPouls(rs.getInt("pouls"));
        consultation.setTensionSystolique(rs.getInt("tension_systolique"));
        consultation.setTensionDiastolique(rs.getInt("tension_diastolique"));
        consultation.setPoids(rs.getDouble("poids"));
        consultation.setMedecin(rs.getString("medecin"));
        consultation.setEtablissement(rs.getString("etablissement"));
        return consultation;
    };

    private JdbcTemplate jdbcTemplate;

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int insert(Consultation c) {
        return jdbcTemplate.queryForObject("""
                INSERT INTO consultation (
                    patient_id, medecin_id, etablissement_id, date_heure,
                    temperature, pouls, tension_systolique, tension_diastolique, poids
                )
                VALUES (?, ?, ?, COALESCE(CAST(NULLIF(?, '') AS TIMESTAMP), NOW()), ?, ?, ?, ?, ?)
                RETURNING id
                """, Integer.class, c.getPatientId(), c.getMedecinId(), c.getEtablissementId(),
                c.getDateHeure(), c.getTemperature(), c.getPouls(), c.getTensionSystolique(),
                c.getTensionDiastolique(), c.getPoids());
    }

    public List<Consultation> findByPatientId(int patientId) {
        return jdbcTemplate.query(SELECT_CONSULTATION
                + "WHERE c.patient_id = ? ORDER BY c.date_heure DESC, c.id DESC", ROW_MAPPER, patientId);
    }

    public Consultation findById(int id) {
        return DataAccessUtils.singleResult(jdbcTemplate.query(
                SELECT_CONSULTATION + "WHERE c.id = ?", ROW_MAPPER, id));
    }
}
