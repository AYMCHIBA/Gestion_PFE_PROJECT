package gestion.pfe.service;

import java.util.List;

public interface IHistoriqueService {
    void ajouterAffectation(HistoriqueAffectation ha);
    List<HistoriqueAffectation> getHistoriqueAffectations();
    void ajouterPlanning(HistoriquePlanning hp);
    List<HistoriquePlanning> getHistoriquePlannings();
}
