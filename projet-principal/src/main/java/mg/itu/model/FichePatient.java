package mg.itu.model;

import java.util.ArrayList;
import java.util.List;

public class FichePatient {

    private Patient patient;
    private List<Consultation> consultations = new ArrayList<>();

    public FichePatient() {}

    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }

    public List<Consultation> getConsultations() { return consultations; }
    public void setConsultations(List<Consultation> consultations) { this.consultations = consultations; }
}
