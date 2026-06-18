package gestion.pfe.service;

public class ServiceFactory {
    public static IAffectationService createAffectationService() {
        return new AffectationService();
    }

    public static IPlanningService createPlanningService() {
        return new PlanningService();
    }

    public static IHistoriqueService createHistoriqueService() {
        return new HistoriqueService();
    }

    public static IConfigManager createConfigManager() {
        return new ConfigManager();
    }

    public static IGenerationPVService createGenerationPVService() {
        return new GenerationPVService();
    }

    public static IExporteurDOCX createExporteurDOCX() {
        return new ExporteurDOCX();
    }

    public static IAffectationPdfExporter createAffectationPdfExporter() {
        return new AffectationPdfExporter();
    }

    public static IExporteurPlanningPDF createExporteurPlanningPDF() {
        return new ExporteurPlanningPDF();
    }
}
