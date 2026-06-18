package gestion.pfe.ui;

import gestion.pfe.modele.*;
import gestion.pfe.service.IAffectationService;
import gestion.pfe.service.IPlanningService;
import gestion.pfe.service.IHistoriqueService;
import gestion.pfe.observer.IObserver;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Properties;

public class MainFrame extends JFrame implements IObserver {
    private List<Etudiant> etudiants;
    private List<Professeur> professeurs;
    private List<Salle> salles;
    private List<Creneau> creneaux;
    private IAffectationService affectationService;
    private IPlanningService planningService;
    private IHistoriqueService historiqueService;

    private JTabbedPane tabbedPane;
    private FichiersPanel fichiersPanel;
    private AffectationPanel affectationPanel;
    private PlanningPanel planningPanel;
    private HistoriquePanel historiquePanel;
    private JLabel statusLabel;

    public MainFrame(List<Etudiant> etudiants, List<Professeur> professeurs, List<Salle> salles, List<Creneau> creneaux,
            IAffectationService affectationService, IPlanningService planningService, Properties config,
            IHistoriqueService historiqueService) {
        this.etudiants = etudiants;
        this.professeurs = professeurs;
        this.salles = salles;
        this.creneaux = creneaux;
        this.affectationService = affectationService;
        this.planningService = planningService;
        this.historiqueService = historiqueService;

        setTitle("Gestion des PFEs");
        setSize(1024, 768);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UITheme.FONT_BODY_BOLD);
        tabbedPane.setBackground(UITheme.BACKGROUND);
        tabbedPane.setForeground(UITheme.TEXT_PRIMARY);

        fichiersPanel = new FichiersPanel(this, config);
        affectationPanel = new AffectationPanel(this, etudiants, professeurs, affectationService, historiqueService);
        planningPanel = new PlanningPanel(this, etudiants, professeurs, salles, creneaux, planningService,
                affectationService, historiqueService);
        historiquePanel = new HistoriquePanel(historiqueService);

        DashboardPanel dashboardPanel = new DashboardPanel(affectationService, planningService, etudiants, professeurs);

        tabbedPane.addTab(" Fichiers & Config", fichiersPanel);
        tabbedPane.addTab(" Affectation", affectationPanel);
        tabbedPane.addTab(" Planning", planningPanel);
        tabbedPane.addTab(" Dashboard", dashboardPanel);
        tabbedPane.addTab(" Historique", historiquePanel);

        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedComponent() == fichiersPanel) {
                fichiersPanel.rafraichir();
            } else if (tabbedPane.getSelectedComponent() == affectationPanel) {
                affectationPanel.rafraichir();
            } else if (tabbedPane.getSelectedComponent() == planningPanel) {
                planningPanel.rafraichir();
            } else if (tabbedPane.getSelectedComponent() == historiquePanel) {
                historiquePanel.rafraichirTout();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);

        statusLabel = new JLabel(" Prêt");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        statusLabel.setFont(UITheme.FONT_SMALL);
        statusLabel.setForeground(UITheme.TEXT_SECONDARY);
        statusLabel.setBackground(new Color(241, 245, 249));
        statusLabel.setOpaque(true);
        add(statusLabel, BorderLayout.SOUTH);

        affectationService.addObserver(this);
        planningService.addObserver(this);
    }

    @Override
    public void update(String message) {
        statusLabel.setText(" Dernière action : " + message);
        rafraichirTout();
    }

    public void rafraichirTout() {
        if (fichiersPanel != null)
            fichiersPanel.rafraichir();
        if (affectationPanel != null)
            affectationPanel.rafraichir();
        if (planningPanel != null)
            planningPanel.rafraichir();
        if (historiquePanel != null)
            historiquePanel.rafraichirTout();
    }

    public List<Etudiant> getEtudiants() {
        return etudiants;
    }

    public List<Professeur> getProfesseurs() {
        return professeurs;
    }

    public List<Salle> getSalles() {
        return salles;
    }

    public List<Creneau> getCreneaux() {
        return creneaux;
    }
}
