package mg.itu.service;

import java.util.List;

import mg.itu.messaging.PatientProducer;
import mg.itu.model.FichePatient;
import mg.itu.model.Patient;
import mg.itu.repository.PatientRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import mg.itu.messaging.PatientProducer;

public class PatientService {

    private PatientRepository patientRepository;
    private ConsultationService consultationService;
    private PatientProducer patientProducer;
    private String cdnDir;
    // private PatientProducer patientProducer;   // envoie le message RabbitMQ

    public void setPatientRepository(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public void setConsultationService(ConsultationService consultationService) {
        this.consultationService = consultationService;
    }

    public void setPatientProducer(PatientProducer patientProducer) {
        this.patientProducer = patientProducer;
    }

    public void setCdnDir(String cdnDir) {
        this.cdnDir = cdnDir;
    }

    /**
     * QR code du patient, encode en base64 pour l'afficher dans une balise <img>.
     * Renvoie null si le programme autonome ne l'a pas encore genere.
     */
    public String qrCodeBase64(int id) {
        if (cdnDir == null) {
            return null;
        }
        Path fichier = Paths.get(cdnDir, "patient", String.valueOf(id), "qrcode", id + "-qrcode.jpg");
        try {
            if (!Files.exists(fichier)) {
                return null;
            }
            return Base64.getEncoder().encodeToString(Files.readAllBytes(fichier));
        } catch (IOException e) {
            return null;
        }
    }

    public List<Patient> listerTout() {
        return patientRepository.findAll();
    }

    public Patient trouver(int id) {
        return patientRepository.findById(id);
    }

    public FichePatient fiche(int id) {
        Patient patient = trouver(id);
        if (patient == null) {
            return null;
        }

        FichePatient fiche = new FichePatient();
        fiche.setPatient(patient);
        fiche.setConsultations(consultationService.consultationsDuPatient(id));
        return fiche;
    }

    public void enregistrer(Patient p) {
        nettoyer(p);
        if (p.getId() == 0) {
            int nouvelId = patientRepository.insert(p);
            // creation seulement (pas la modification) : on previent le consumer
            if (patientProducer != null) {
                patientProducer.publier(nouvelId);
            }
        } else {
            patientRepository.update(p);
        }
    }

    public void supprimer(int id) {
        patientRepository.deleteById(id);
    }

    // jamais de null (un champ absent du formulaire) ni d'espaces en trop
    private void nettoyer(Patient p) {
        p.setNom(n(p.getNom()));
        p.setPrenom(n(p.getPrenom()));
        p.setDateNaissance(n(p.getDateNaissance()));
        p.setSexe(n(p.getSexe()));
        p.setAdresse(n(p.getAdresse()));
        p.setTelephone(n(p.getTelephone()));
        p.setEmail(n(p.getEmail()));
    }

    private String n(String s) {
        return s == null ? "" : s.trim();
    }

    // public void setPatientProducer(PatientProducer patientProducer) {
    //     this.patientProducer = patientProducer;
    // }
}