package mg.itu.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;

import mg.itu.model.LignePrescription;

public class PrescriptionRepository {

    private JdbcTemplate jdbcTemplate;

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void insert(int consultationId, int medicamentId, int prisesParJour, int dureeJours) {
        jdbcTemplate.update("""
                INSERT INTO prescription (consultation_id, medicament_id, prises_par_jour, duree_jours)
                VALUES (?, ?, ?, ?)
                """, consultationId, medicamentId, prisesParJour, dureeJours);
    }

    public List<LignePrescription> findByConsultationId(int id) {
        return jdbcTemplate.query("""
                SELECT p.medicament_id, m.nom AS medicament, p.prises_par_jour, p.duree_jours
                FROM prescription p
                JOIN medicament m ON m.id = p.medicament_id
                WHERE p.consultation_id = ?
                ORDER BY p.id
                """, (rs, rowNum) -> {
            LignePrescription ligne = new LignePrescription();
            ligne.setMedicamentId(rs.getInt("medicament_id"));
            ligne.setMedicament(rs.getString("medicament"));
            ligne.setPrisesParJour(rs.getInt("prises_par_jour"));
            ligne.setDureeJours(rs.getInt("duree_jours"));
            return ligne;
        }, id);
    }
}
