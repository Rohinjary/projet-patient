package mg.itu.service;

import java.util.List;

import mg.itu.model.Consultation;
import mg.itu.model.Etablissement;
import mg.itu.model.Medicament;
import mg.itu.repository.ConsultationRepository;
import mg.itu.repository.EtablissementRepository;
import mg.itu.repository.MedecinRepository;
import mg.itu.repository.MedicamentRepository;
import mg.itu.repository.PrescriptionRepository;

public class ConsultationService {

    private ConsultationRepository consultationRepository;
    private PrescriptionRepository prescriptionRepository;
    private EtablissementRepository etablissementRepository;
    private MedicamentRepository medicamentRepository;
    private MedecinRepository medecinRepository;

    public void setConsultationRepository(ConsultationRepository consultationRepository) {
        this.consultationRepository = consultationRepository;
    }

    public void setPrescriptionRepository(PrescriptionRepository prescriptionRepository) {
        this.prescriptionRepository = prescriptionRepository;
    }

    public void setEtablissementRepository(EtablissementRepository etablissementRepository) {
        this.etablissementRepository = etablissementRepository;
    }

    public void setMedicamentRepository(MedicamentRepository medicamentRepository) {
        this.medicamentRepository = medicamentRepository;
    }

    public void setMedecinRepository(MedecinRepository medecinRepository) {
        this.medecinRepository = medecinRepository;
    }

    public int ajouterConsultation(Consultation c) {
        if (c == null || c.getPatientId() <= 0 || c.getMedecinId() <= 0 || c.getEtablissementId() <= 0) {
            throw new IllegalArgumentException("Le patient, le médecin et l’établissement sont obligatoires.");
        }
        if (!(c.getTemperature() > 0 && c.getTemperature() <= 9999.9)
                || !(c.getPoids() > 0 && c.getPoids() <= 9999.9)
                || c.getPouls() <= 0 || c.getTensionSystolique() <= 0 || c.getTensionDiastolique() <= 0) {
            throw new IllegalArgumentException("Les mesures doivent être positives et compatibles avec le format de stockage.");
        }
        return consultationRepository.insert(c);
    }

    public void ajouterLigne(int consultationId, int medicamentId, int prises, int duree) {
        if (consultationId <= 0 || medicamentId <= 0 || prises <= 0 || duree <= 0) {
            throw new IllegalArgumentException("La consultation, le médicament, les prises et la durée doivent être positifs.");
        }
        prescriptionRepository.insert(consultationId, medicamentId, prises, duree);
    }

    public List<Etablissement> listerEtablissements() {
        return etablissementRepository.findAll();
    }

    public List<Medicament> listerMedicaments() {
        return medicamentRepository.findAll();
    }

    public Integer trouverMedecinId(String login) {
        return medecinRepository.findIdByLogin(login);
    }

    public Consultation trouverConsultation(int id) {
        Consultation consultation = consultationRepository.findById(id);
        if (consultation != null) {
            chargerOrdonnance(consultation);
        }
        return consultation;
    }

    public List<Consultation> consultationsDuPatient(int patientId) {
        List<Consultation> consultations = consultationRepository.findByPatientId(patientId);
        for (Consultation consultation : consultations) {
            chargerOrdonnance(consultation);
        }
        return consultations;
    }

    private void chargerOrdonnance(Consultation consultation) {
        consultation.setOrdonnance(prescriptionRepository.findByConsultationId(consultation.getId()));
    }
}
