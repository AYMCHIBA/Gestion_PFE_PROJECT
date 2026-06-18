package gestion.pfe.ui;

import gestion.pfe.dao.*;
import gestion.pfe.modele.*;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Properties;

public class FichiersPanel extends JPanel {
    private MainFrame mainFrame;
    private Properties config;

    private JTextField txtInputUnique;
    private ConfigPanel configPanel;
    private JPanel containerPanel;

    public FichiersPanel(MainFrame mainFrame, Properties config) {
        this.mainFrame = mainFrame;
        this.config = config;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(UITheme.BACKGROUND);

        JPanel fileSelectionPanel = new UITheme.ModernCard();
        fileSelectionPanel.setLayout(new GridBagLayout());
        fileSelectionPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 1, 1, 1, UITheme.BORDER),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 10, 5, 10);

        JLabel lblUnique = new JLabel("Fichier unique :");
        lblUnique.setFont(UITheme.FONT_BODY_BOLD);
        lblUnique.setForeground(UITheme.TEXT_PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        fileSelectionPanel.add(lblUnique, gbc);

        txtInputUnique = new UITheme.ModernTextField();
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        fileSelectionPanel.add(txtInputUnique, gbc);

        JButton btnParcourirUnique = creerBoutonParcourir(txtInputUnique);
        gbc.gridx = 2;
        gbc.weightx = 0.0;
        fileSelectionPanel.add(btnParcourirUnique, gbc);

        JButton btnChargerUnique = new UITheme.ModernButton("Charger les données", "primary");
        btnChargerUnique.addActionListener(e -> chargerDonneesUnique());
        gbc.gridx = 3;
        fileSelectionPanel.add(btnChargerUnique, gbc);

        add(fileSelectionPanel, BorderLayout.NORTH);

        containerPanel = new JPanel(new BorderLayout());
        containerPanel.setOpaque(false);

        configPanel = new ConfigPanel(config, () -> {
            mainFrame.rafraichirTout();
        });

        containerPanel.add(configPanel, BorderLayout.CENTER);
        add(containerPanel, BorderLayout.CENTER);

        configPanel.setVisible(!mainFrame.getEtudiants().isEmpty());
    }

    private JButton creerBoutonParcourir(JTextField textField) {
        JButton btn = new UITheme.ModernButton("Parcourir...", "secondary");
        btn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser(".");
            chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                textField.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });
        return btn;
    }

    private void chargerDonneesUnique() {
        String path = txtInputUnique.getText().trim();
        if (path.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner le fichier ", "Erreur",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            List<Etudiant> etudiants = mainFrame.getEtudiants();
            List<Professeur> professeurs = mainFrame.getProfesseurs();
            List<Salle> salles = mainFrame.getSalles();
            List<Creneau> creneaux = mainFrame.getCreneaux();

            etudiants.clear();
            professeurs.clear();
            salles.clear();
            creneaux.clear();

            IEtudiantDAO etudiantDAO = DAOFactory.createEtudiantDAO();
            IProfesseurDAO professeurDAO = DAOFactory.createProfesseurDAO();
            ISalleDAO salleDAO = DAOFactory.createSalleDAO();
            ICreneauDAO creneauDAO = DAOFactory.createCreneauDAO();

            etudiants.addAll(etudiantDAO.charger(path));
            professeurs.addAll(professeurDAO.charger(path));
            salles.addAll(salleDAO.charger(path));
            creneaux.addAll(creneauDAO.charger(path, config));

            int chargeCalculee = (professeurs.isEmpty()) ? 0 : (int) Math.ceil((double) etudiants.size() / professeurs.size());
            for (Professeur p : professeurs) {
                if (p.getChargeMax() == -1) p.setChargeMax(chargeCalculee);
            }

            mainFrame.rafraichirTout();

            configPanel.setVisible(true);
            containerPanel.revalidate();
            containerPanel.repaint();

            JOptionPane.showMessageDialog(this,
                    "Toutes les données ont été chargées avec succès !");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur lors du chargement : format de fichier invalide", "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void rafraichir() {
        if (!mainFrame.getEtudiants().isEmpty()) {
            configPanel.setVisible(true);
            containerPanel.revalidate();
            containerPanel.repaint();
        }
    }
}
