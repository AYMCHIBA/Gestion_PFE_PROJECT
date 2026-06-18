package gestion.pfe.service;

import gestion.pfe.modele.Etudiant;
import gestion.pfe.modele.Professeur;
import java.util.List;

public interface IAffectationPdfExporter {
    void exporter(List<Etudiant> etudiants, List<Professeur> professeurs, String chemin);
}
