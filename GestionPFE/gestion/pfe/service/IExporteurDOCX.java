package gestion.pfe.service;

import gestion.pfe.modele.PVEvaluation;

public interface IExporteurDOCX {
    void exporter(PVEvaluation pv, String chemin) throws Exception;
}
