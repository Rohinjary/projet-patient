package mg.itu.model;

import java.util.ArrayList;
import java.util.List;

public class Consultation {

    private int id;
    private int patientId;
    private int medecinId;
    private int etablissementId;
    private String dateHeure;
    private double temperature;
    private int pouls;
    private int tensionSystolique;
    private int tensionDiastolique;
    private double poids;
    private String medecin;
    private String etablissement;
    private List<LignePrescription> ordonnance = new ArrayList<>();

    public Consultation() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }

    public int getMedecinId() { return medecinId; }
    public void setMedecinId(int medecinId) { this.medecinId = medecinId; }

    public int getEtablissementId() { return etablissementId; }
    public void setEtablissementId(int etablissementId) { this.etablissementId = etablissementId; }

    public String getDateHeure() { return dateHeure; }
    public void setDateHeure(String dateHeure) { this.dateHeure = dateHeure; }

    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }

    public int getPouls() { return pouls; }
    public void setPouls(int pouls) { this.pouls = pouls; }

    public int getTensionSystolique() { return tensionSystolique; }
    public void setTensionSystolique(int tensionSystolique) { this.tensionSystolique = tensionSystolique; }

    public int getTensionDiastolique() { return tensionDiastolique; }
    public void setTensionDiastolique(int tensionDiastolique) { this.tensionDiastolique = tensionDiastolique; }

    public double getPoids() { return poids; }
    public void setPoids(double poids) { this.poids = poids; }

    public String getMedecin() { return medecin; }
    public void setMedecin(String medecin) { this.medecin = medecin; }

    public String getEtablissement() { return etablissement; }
    public void setEtablissement(String etablissement) { this.etablissement = etablissement; }

    public List<LignePrescription> getOrdonnance() { return ordonnance; }
    public void setOrdonnance(List<LignePrescription> ordonnance) { this.ordonnance = ordonnance; }
}
