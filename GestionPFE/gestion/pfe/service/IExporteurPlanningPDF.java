package gestion.pfe.service;

import gestion.pfe.modele.Soutenance;
import java.util.List;

public interface IExporteurPlanningPDF {
    void exporter(List<Soutenance> soutenances, String chemin);
}
