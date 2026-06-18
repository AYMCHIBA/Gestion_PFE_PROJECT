package gestion.pfe.ui;

import gestion.pfe.modele.*;
import gestion.pfe.service.IExporteurPlanningPDF;
import gestion.pfe.service.IPlanningService;
import gestion.pfe.service.IAffectationService;
import gestion.pfe.service.IHistoriqueService;
import gestion.pfe.service.IGenerationPVService;
import gestion.pfe.service.IExporteurDOCX;
import gestion.pfe.service.ServiceFactory;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

public class PlanningPanel extends JPanel {
    private IPlanningService planningService;
    private IAffectationService affectationService;
    private List<Etudiant> etudiants;
    private List<Professeur> professeurs;
    private List<Salle> salles;
    private List<Creneau> creneaux;

    private JTable table;
    private DefaultTableModel model;

    private IHistoriqueService historiqueService;

    public PlanningPanel(JFrame parent, List<Etudiant> etudiants, List<Professeur> professeurs, List<Salle> salles, List<Creneau> creneaux, IPlanningService planningService, IAffectationService affectationService, IHistoriqueService historiqueService) {
        this.planningService = planningService;
        this.affectationService = affectationService;
        this.etudiants = etudiants;
        this.professeurs = professeurs;
        this.salles = salles;
        this.creneaux = creneaux;
        this.historiqueService = historiqueService;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(UITheme.BACKGROUND);

        JPanel boutonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
        boutonsPanel.setOpaque(false);

        JButton btnGenerer = new UITheme.ModernButton("Générer le planning", "primary");
        JButton btnExporterPdf = new UITheme.ModernButton("Exporter en PDF", "secondary");
        JButton btnGenererPV = new UITheme.ModernButton("Générer les PV", "success");

        boutonsPanel.add(btnGenerer);
        boutonsPanel.add(btnExporterPdf);
        boutonsPanel.add(btnGenererPV);
        add(boutonsPanel, BorderLayout.NORTH);

        String[] columns = {"Date", "Heure", "Salle", "Nom", "Prénom", "Filière", "Encadrant", "Jury 1", "Jury 2"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(model);
        UITheme.styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);

        btnGenerer.addActionListener(e -> {
            if (!this.affectationService.isAffectationValidee()) {
                JOptionPane.showMessageDialog(this,
                        "Veuillez valider l'affectation dans l'onglet '2. Affectation' avant de générer le planning.",
                        "Affectation non validée",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                planningService.genererPlanning(this.etudiants, this.professeurs, this.salles, this.creneaux);

                List<Anomalie> anomalies = planningService.getAnomalies();
                if (!anomalies.isEmpty()) {
                    java.util.Set<String> typesTrouves = new java.util.LinkedHashSet<>();
                    for (Anomalie a : anomalies) {
                        if (a.getType() != null) {
                            typesTrouves.add(a.getType());
                        }
                    }
                    StringBuilder sb = new StringBuilder();
                    sb.append("Le planning n'a pas été généré car une anomalie a été détectée.\n\n");
                    sb.append("Type(s) d'anomalie :\n\n");
                    for (String type : typesTrouves) {
                        sb.append("* ").append(type).append("\n");
                    }
                    JOptionPane.showMessageDialog(this, sb.toString(), "Anomalie détectée", JOptionPane.WARNING_MESSAGE);
                    rafraichir();
                } else {
                    this.historiqueService.ajouterPlanning(new gestion.pfe.service.HistoriquePlanning(
                        java.time.LocalDate.now(), java.time.LocalTime.now(), planningService.getSoutenancesPlanifiees()
                    ));
                    rafraichir();
                    JOptionPane.showMessageDialog(this, "Planning généré avec succès.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur lors de la génération du planning : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnExporterPdf.addActionListener(e -> {
            try {
                if (planningService.getSoutenancesPlanifiees().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Aucun planning généré à exporter.", "Attention", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String path = "./data/output/planning_soutenances.pdf";
                IExporteurPlanningPDF pdfExporter = ServiceFactory.createExporteurPlanningPDF();
                pdfExporter.exporter(planningService.getSoutenancesPlanifiees(), path);
                JOptionPane.showMessageDialog(this, "Export PDF réussi dans " + path);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur d'export PDF : " + ex.getMessage());
            }
        });

        btnGenererPV.addActionListener(e -> {
            List<Soutenance> planned = planningService.getSoutenancesPlanifiees();
            if (planned.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Aucune soutenance planifiée pour générer les PV. Veuillez d'abord générer le planning.", "Attention",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            File pvDir = new File("./data/pv");
            if (!pvDir.exists()) {
                pvDir.mkdirs();
            }

            int count = 0;
            IGenerationPVService genService = ServiceFactory.createGenerationPVService();
            IExporteurDOCX docxExporter = ServiceFactory.createExporteurDOCX();
            for (Soutenance s : planned) {
                PVEvaluation pv = genService.genererPV(s);

                String cleanNom = pv.getNomEtudiant().trim().replaceAll("[.\\s\\-\\\\/\\*\\?\\\"<>\\|\\:]+", "_").replaceAll("^_+|_+$", "");
                String cleanPrenom = pv.getPrenomEtudiant().trim().replaceAll("[.\\s\\-\\\\/\\*\\?\\\"<>\\|\\:]+", "_").replaceAll("^_+|_+$", "");
                String filename = "PV_" + cleanNom + "_" + cleanPrenom + ".docx";

                String encName = pv.getNomEncadrant().trim();
                if (encName.startsWith("Pr. ")) {
                    encName = "Pr_" + encName.substring(4).trim();
                }
                String cleanFolder = encName.replaceAll("[.\\s\\-\\\\/\\*\\?\\\"<>\\|\\:]+", "_").replaceAll("^_+|_+$", "");

                File teacherDir = new File(pvDir, cleanFolder);
                if (!teacherDir.exists()) {
                    teacherDir.mkdirs();
                }

                String path = new File(teacherDir, filename).getPath();

                try {
                    docxExporter.exporter(pv, path);
                    count++;
                } catch (Exception ex) {
                    System.err.println("Échec de génération pour " + pv.getNomEtudiant() + " " + pv.getPrenomEtudiant() + " : " + ex.getMessage());
                }
            }

            JOptionPane.showMessageDialog(this,
                    "Génération en masse des fiches Word terminée avec succès !\n" + count
                            + " fichiers DOCX ont été créés et classés par encadrant dans './data/pv/'.",
                    "Export Word Réussi", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    public void rafraichir() {
        model.setRowCount(0);
        for (Soutenance s : planningService.getSoutenancesPlanifiees()) {
            String j1 = s.getJury().size() > 0 ? s.getJury().get(0).getNomComplet() : "";
            String j2 = s.getJury().size() > 1 ? s.getJury().get(1).getNomComplet() : "";
            model.addRow(new Object[]{
                    s.getCreneau().getDate(),
                    s.getCreneau().getHeureDebut() + "-" + s.getCreneau().getHeureFin(),
                    s.getSalle().getNom(),
                    s.getEtudiant().getNom(),
                    s.getEtudiant().getPrenom(),
                    s.getEtudiant().getFiliere(),
                    s.getEncadrant().getNomComplet(),
                    j1, j2
            });
        }
    }
}
