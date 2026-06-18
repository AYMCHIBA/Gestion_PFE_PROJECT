package gestion.pfe.service;

import gestion.pfe.modele.PVEvaluation;
import gestion.pfe.modele.Soutenance;

public interface IGenerationPVService {
    PVEvaluation genererPV(Soutenance soutenance);
}
