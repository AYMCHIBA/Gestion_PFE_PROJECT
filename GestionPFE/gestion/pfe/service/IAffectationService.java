package gestion.pfe.service;

import gestion.pfe.modele.Etudiant;
import gestion.pfe.modele.Professeur;
import gestion.pfe.observer.IObservable;
import java.util.List;

public interface IAffectationService extends IObservable {
    boolean isAffectationValidee();
    void setAffectationValidee(boolean validee);
    void setStrategie(IStrategieAffectation strategie);
    void executerAffectation(List<Etudiant> etudiants, List<Professeur> professeurs);
}
