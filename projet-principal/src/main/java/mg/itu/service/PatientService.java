package mg.itu.service;

import java.util.List;

import mg.itu.model.Patient;
import mg.itu.repository.PatientRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
public class PatientService {

    private PatientRepository patientRepository;
    private String cdnDir; 

    public void setPatientRepository(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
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

    public void enregistrer(Patient p) {
        nettoyer(p);
        if (p.getId() == 0) {
            patientRepository.insert(p);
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
}