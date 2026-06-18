package gestion.pfe.service;

import gestion.pfe.modele.Anomalie;
import gestion.pfe.modele.Creneau;
import gestion.pfe.modele.Etudiant;
import gestion.pfe.modele.Professeur;
import gestion.pfe.modele.Salle;
import gestion.pfe.modele.Soutenance;
import gestion.pfe.observer.IObservable;
import java.util.List;

public interface IPlanningService extends IObservable {
    void genererPlanning(List<Etudiant> etudiants, List<Professeur> professeurs, List<Salle> salles, List<Creneau> tousCreneaux);
    List<Soutenance> getSoutenancesPlanifiees();
    List<Anomalie> getAnomalies();
}
