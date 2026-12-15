package mg.itu.controller;

import org.springframework.context.ApplicationContext;
import org.springframework.dao.DataIntegrityViolationException;

import mg.itu.annotation.Auth;
import mg.itu.annotation.Controller;
import mg.itu.annotation.UrlMapping;
import mg.itu.model.Consultation;
import mg.itu.model.Patient;
import mg.itu.service.ConsultationService;
import mg.itu.service.PatientService;
import mg.itu.session.Session;
import mg.itu.view.ModelAndView;

@Controller
public class ConsultationController {

    @Auth(role = "medecin")
    @UrlMapping(value = "/consultation/form", method = "GET")
    public ModelAndView formulaire(ApplicationContext context, int patientId) {
        Consultation consultation = new Consultation();
        consultation.setPatientId(patientId);
        return afficherFormulaire(context, consultation, null);
    }

    @Auth(role = "medecin")
    @UrlMapping(value = "/consultation/save", method = "POST")
    public ModelAndView enregistrer(ApplicationContext context, Session session, Consultation consultation) {
        ConsultationService service = context.getBean(ConsultationService.class);
        Integer medecinId = service.trouverMedecinId((String) session.get("utilisateur_connecte"));
        if (medecinId == null) {
            return afficherFormulaire(context, consultation, "Ton compte doit être associé à un médecin.");
        }
        consultation.setMedecinId(medecinId);
        try {
            int id = service.ajouterConsultation(consultation);
            return new ModelAndView("redirect:/consultation/ordonnance?id=" + id);
        } catch (IllegalArgumentException e) {
            return afficherFormulaire(context, consultation, e.getMessage());
        } catch (DataIntegrityViolationException e) {
            return afficherFormulaire(context, consultation, "Vérifie la date et l’établissement sélectionné.");
        }
    }

    @Auth(role = "medecin")
    @UrlMapping(value = "/consultation/ordonnance", method = "GET")
    public ModelAndView ordonnance(ApplicationContext context, int id) {
        return afficherOrdonnance(context, id, null);
    }

    @Auth(role = "medecin")
    @UrlMapping(value = "/consultation/ligne", method = "POST")
    public ModelAndView ajouterLigne(ApplicationContext context, int consultationId, int medicamentId,
                                     int prisesParJour, int dureeJours) {
        ConsultationService service = context.getBean(ConsultationService.class);
        try {
            service.ajouterLigne(consultationId, medicamentId, prisesParJour, dureeJours);
            return new ModelAndView("redirect:/consultation/ordonnance?id=" + consultationId);
        } catch (IllegalArgumentException e) {
            return afficherOrdonnance(context, consultationId, e.getMessage());
        } catch (DataIntegrityViolationException e) {
            return afficherOrdonnance(context, consultationId, "Le médicament sélectionné est indisponible.");
        }
    }

    private ModelAndView afficherFormulaire(ApplicationContext context, Consultation consultation, String erreur) {
        Patient patient = context.getBean(PatientService.class).trouver(consultation.getPatientId());
        if (patient == null) {
            return new ModelAndView("redirect:/patient/list");
        }

        ModelAndView vue = new ModelAndView("consultation/form");
        vue.setAttribute("patient", patient);
        vue.setAttribute("consultation", consultation);
        vue.setAttribute("etablissements", context.getBean(ConsultationService.class).listerEtablissements());
        vue.setAttribute("erreur", erreur);
        return vue;
    }

    private ModelAndView afficherOrdonnance(ApplicationContext context, int id, String erreur) {
        ConsultationService service = context.getBean(ConsultationService.class);
        Consultation consultation = service.trouverConsultation(id);
        if (consultation == null) {
            return new ModelAndView("redirect:/patient/list");
        }

        ModelAndView vue = new ModelAndView("consultation/ordonnance");
        vue.setAttribute("consultation", consultation);
        vue.setAttribute("medicaments", service.listerMedicaments());
        vue.setAttribute("erreur", erreur);
        return vue;
    }
}
