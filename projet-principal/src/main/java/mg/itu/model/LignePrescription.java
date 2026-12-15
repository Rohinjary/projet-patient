package mg.itu.model;

public class LignePrescription {

    private int medicamentId;
    private String medicament;
    private int prisesParJour;
    private int dureeJours;

    public LignePrescription() {}

    public int getMedicamentId() { return medicamentId; }
    public void setMedicamentId(int medicamentId) { this.medicamentId = medicamentId; }

    public String getMedicament() { return medicament; }
    public void setMedicament(String medicament) { this.medicament = medicament; }

    public int getPrisesParJour() { return prisesParJour; }
    public void setPrisesParJour(int prisesParJour) { this.prisesParJour = prisesParJour; }

    public int getDureeJours() { return dureeJours; }
    public void setDureeJours(int dureeJours) { this.dureeJours = dureeJours; }
}
