package ludmi.projet.model;

import java.time.LocalDate;

public class Absence {

    private int id;
    private Employe employe;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String motif;

    public Absence(int id, Employe employe, LocalDate dateDebut, LocalDate dateFin, String motif) {
        this.id = id;
        this.employe = employe;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.motif = motif;
    }

    @Override
    public String toString() {
        return "Absence{" +
                "dateFin=" + dateFin +
                ", dateDebut=" + dateDebut +
                '}';
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Employe getEmploye() {
        return employe;
    }

    public void setEmploye(Employe employe) {
        this.employe = employe;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }
}
