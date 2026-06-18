package gestion.pfe.ui;

import gestion.pfe.modele.Etudiant;
import gestion.pfe.modele.Professeur;
import gestion.pfe.service.IAffectationService;
import gestion.pfe.service.IHistoriqueService;
import gestion.pfe.service.IAffectationPdfExporter;
import gestion.pfe.service.StrategyFactory;
import gestion.pfe.service.ServiceFactory;
import gestion.pfe.service.HistoriqueAffectation;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class AffectationPanel extends JPanel {
    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;
    private List<Etudiant> etudiants;
    private List<Professeur> professeurs;
    private IAffectationService affectationService;
    private IHistoriqueService historiqueService;

    public AffectationPanel(JFrame parent, List<Etudiant> etudiants, List<Professeur> professeurs, IAffectationService affectationService, IHistoriqueService historiqueService) {
        this.etudiants = etudiants;
        this.professeurs = professeurs;
        this.affectationService = affectationService;
        this.historiqueService = historiqueService;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(UITheme.BACKGROUND);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.setOpaque(false);

        JLabel lblSearch = new JLabel("Rechercher (Nom/Filière) : ");
        lblSearch.setFont(UITheme.FONT_BODY_BOLD);
        lblSearch.setForeground(UITheme.TEXT_PRIMARY);

        JTextField searchField = new UITheme.ModernTextField(20);
        JButton searchBtn = new UITheme.ModernButton("Filtrer", "secondary");

        topPanel.add(lblSearch);
        topPanel.add(searchField);
        topPanel.add(searchBtn);
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Nom", "Prénom", "Filière", "Encadrant"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        UITheme.styleTable(table);

        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : UITheme.TABLE_ALT_ROW);
                }
                if (c instanceof JLabel) {
                    JLabel lbl = (JLabel) c;
                    lbl.setBorder(new EmptyBorder(0, 10, 0, 10));
                    lbl.setFont(UITheme.FONT_BODY_BOLD);
                    if ("Non affecté".equals(value)) {
                        lbl.setForeground(UITheme.DANGER);
                    } else {
                        lbl.setForeground(UITheme.SUCCESS);
                    }
                }
                return c;
            }
        });

        searchBtn.addActionListener(e -> {
            String text = searchField.getText();
            if (text.trim().length() == 0) {
                sorter.setRowFilter(null);
            } else {
                sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);

        JPanel boutonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        boutonsPanel.setOpaque(false);

        JButton btnAffecter = new UITheme.ModernButton("Affecter automatiquement", "primary");
        JButton btnModifier = new UITheme.ModernButton("Modifier", "secondary");
        JButton btnValider = new UITheme.ModernButton("Valider les affectations", "success");
        JButton btnExporterPdf = new UITheme.ModernButton("Exporter en PDF", "secondary");

        boutonsPanel.add(btnAffecter);
        boutonsPanel.add(btnModifier);
        boutonsPanel.add(btnValider);
        boutonsPanel.add(btnExporterPdf);

        add(boutonsPanel, BorderLayout.SOUTH);

        btnAffecter.addActionListener(e -> {
            List<String> oldSupervisors = new ArrayList<>();
            for (Etudiant et : etudiants) {
                oldSupervisors.add(et.getEncadrant() != null ? et.getEncadrant().getNomComplet() : "Non affecté");
            }

            affectationService.setStrategie(StrategyFactory.createAffectationEquitable());
            affectationService.executerAffectation(etudiants, professeurs);

            List<HistoriqueAffectation.Detail> details = new ArrayList<>();
            for (int i = 0; i < etudiants.size(); i++) {
                Etudiant et = etudiants.get(i);
                String prev = oldSupervisors.get(i);
                String next = et.getEncadrant() != null ? et.getEncadrant().getNomComplet() : "Non affecté";
                details.add(new HistoriqueAffectation.Detail(et.getNom(), et.getPrenom(), et.getFiliere(), prev, next));
            }
            historiqueService.ajouterAffectation(new HistoriqueAffectation(
                java.time.LocalDate.now(),
                java.time.LocalTime.now(),
                details
            ));

            rafraichir();
        });

        btnModifier.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int modelRow = table.convertRowIndexToModel(row);
                Etudiant etudiant = etudiants.get(modelRow);
                modifierAffectation(parent, etudiant);
            } else {
                JOptionPane.showMessageDialog(this, "Veuillez sélectionner un étudiant.");
            }
        });

        btnValider.addActionListener(e -> {
            boolean hasUnassigned = false;
            for (Etudiant et : etudiants) {
                if (et.getEncadrant() == null) {
                    hasUnassigned = true;
                    break;
                }
            }

            if (hasUnassigned) {
                affectationService.setAffectationValidee(false);
                JOptionPane.showMessageDialog(this,
                        "<html><font color='red'><b>Tu dois cliquer sur l'affectation !</b></font></html>",
                        "Attention",
                        JOptionPane.WARNING_MESSAGE);
            } else {
                affectationService.setAffectationValidee(true);
                JOptionPane.showMessageDialog(this, "Affectations validées.");
            }
        });

        btnExporterPdf.addActionListener(e -> {
            try {
                String path = "./data/output/affectations_etudiants.pdf";
                IAffectationPdfExporter pdfExporter = ServiceFactory.createAffectationPdfExporter();
                pdfExporter.exporter(etudiants, professeurs, path);
                JOptionPane.showMessageDialog(this, "Export PDF des affectations réussi dans " + path, "Export PDF Réussi", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur d'export PDF : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        rafraichir();
    }

    private void modifierAffectation(JFrame parent, Etudiant e) {
        JDialog dialog = new JDialog(parent, "Modifier l'affectation", true);
        dialog.setSize(480, 200);
        dialog.setLocationRelativeTo(parent);
        dialog.getContentPane().setBackground(Color.WHITE);
        dialog.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lbl = new JLabel("Nouveau encadrant pour " + e.getPrenom() + " " + e.getNom() + " :");
        lbl.setFont(UITheme.FONT_BODY_BOLD);
        lbl.setForeground(UITheme.TEXT_PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        dialog.add(lbl, gbc);

        JComboBox<String> combo = new JComboBox<>();
        combo.setFont(UITheme.FONT_BODY);
        combo.setBackground(Color.WHITE);
        combo.addItem("Aucun");
        for (Professeur p : professeurs) {
            combo.addItem(p.getId() + " - " + p.getNomComplet() + " - " + p.getSpecialite());
        }
        if (e.getEncadrant() != null) {
            combo.setSelectedItem(e.getEncadrant().getId() + " - " + e.getEncadrant().getNomComplet() + " - " + e.getEncadrant().getSpecialite());
        }
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        dialog.add(combo, gbc);

        JButton ok = new UITheme.ModernButton("Confirmer", "primary");
        ok.addActionListener(ev -> {
            String prevName = e.getEncadrant() != null ? e.getEncadrant().getNomComplet() : "Non affecté";
            List<HistoriqueAffectation.Detail> details = new ArrayList<>();

            if (combo.getSelectedIndex() == 0) {
                if (e.getEncadrant() != null) {
                    details.add(new HistoriqueAffectation.Detail(e.getNom(), e.getPrenom(), e.getFiliere(), prevName, "Non affecté"));
                    historiqueService.ajouterAffectation(new HistoriqueAffectation(
                        java.time.LocalDate.now(),
                        java.time.LocalTime.now(),
                        details
                    ));
                    e.getEncadrant().getEtudiantsEncadres().remove(e);
                    e.setEncadrant(null);
                }
            } else {
                Professeur newProf = professeurs.get(combo.getSelectedIndex() - 1);
                if (e.getEncadrant() != null) e.getEncadrant().getEtudiantsEncadres().remove(e);
                e.setEncadrant(newProf);
                newProf.getEtudiantsEncadres().add(e);

                details.add(new HistoriqueAffectation.Detail(e.getNom(), e.getPrenom(), e.getFiliere(), prevName, newProf.getNomComplet()));
                historiqueService.ajouterAffectation(new HistoriqueAffectation(
                    java.time.LocalDate.now(),
                    java.time.LocalTime.now(),
                    details
                ));
            }
            affectationService.setAffectationValidee(false);
            rafraichir();
            dialog.dispose();
        });

        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        dialog.add(ok, gbc);

        dialog.setVisible(true);
    }

    public void rafraichir() {
        model.setRowCount(0);
        for (Etudiant e : etudiants) {
            model.addRow(new Object[]{
                    e.getNom(), e.getPrenom(), e.getFiliere(),
                    e.getEncadrant() != null ? e.getEncadrant().getNomComplet() : "Non affecté"
            });
        }

    }
}
