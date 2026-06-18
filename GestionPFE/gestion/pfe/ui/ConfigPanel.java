package gestion.pfe.ui;

import gestion.pfe.service.ConfigManager;
import javax.swing.*;
import java.awt.*;
import java.util.Properties;

public class ConfigPanel extends JPanel {
    private Properties config;
    private ConfigManager configManager;

    private JTextField txtEtabAnnee;
    private JTextField txtJours;

    public ConfigPanel(Properties config, Runnable onSaveCallback) {
        this.config = config;
        this.configManager = new ConfigManager();
        this.configManager.load();

        setLayout(new BorderLayout(15, 15));
        setBackground(UITheme.BACKGROUND);

        JPanel mainCard = new UITheme.ModernCard();
        mainCard.setLayout(new BorderLayout(15, 15));
        mainCard.setBackground(Color.WHITE);
        mainCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 1, 1, 1, UITheme.BORDER),
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));

        JLabel titleLabel = new JLabel("Configuration de la Session");
        titleLabel.setFont(UITheme.FONT_TITLE);
        titleLabel.setForeground(UITheme.TEXT_PRIMARY);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        mainCard.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 0, 10, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtEtabAnnee = new UITheme.ModernTextField(config.getProperty("etablissement.annee", ""));
        txtEtabAnnee.setPreferredSize(new Dimension(350, 38));
        txtJours = new UITheme.ModernTextField(config.getProperty("creneaux.jours", ""));
        txtJours.setEditable(false);
        txtJours.setBackground(Color.WHITE);
        txtJours.setPreferredSize(new Dimension(350, 38));

        JButton btnChoisirJours = new UITheme.ModernButton("Choisir...", "secondary");
        btnChoisirJours.setPreferredSize(new Dimension(110, 38));
        btnChoisirJours.addActionListener(e -> {
            Window parentWindow = SwingUtilities.getWindowAncestor(this);
            Frame owner = parentWindow instanceof Frame ? (Frame) parentWindow : null;
            MultiDatePickerDialog picker = new MultiDatePickerDialog(owner, txtJours.getText());
            picker.setVisible(true);
            if (picker.isValidated()) {
                txtJours.setText(picker.getSelectedDatesStr());
            }
        });

        JPanel joursPanel = new JPanel(new BorderLayout(8, 0));
        joursPanel.setOpaque(false);
        joursPanel.add(txtJours, BorderLayout.CENTER);
        joursPanel.add(btnChoisirJours, BorderLayout.EAST);

        JLabel lblAnnee = new JLabel("Année Universitaire :");
        lblAnnee.setFont(UITheme.FONT_BODY_BOLD);
        lblAnnee.setForeground(UITheme.TEXT_PRIMARY);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        formPanel.add(lblAnnee, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(txtEtabAnnee, gbc);

        JLabel lblJours = new JLabel("Jours de soutenance :");
        lblJours.setFont(UITheme.FONT_BODY_BOLD);
        lblJours.setForeground(UITheme.TEXT_PRIMARY);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        formPanel.add(lblJours, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(joursPanel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(Box.createGlue(), gbc);

        mainCard.add(formPanel, BorderLayout.CENTER);

        JButton btnSave = new UITheme.ModernButton("Enregistrer la configuration", "success");
        btnSave.setPreferredSize(new Dimension(220, 40));
        btnSave.addActionListener(e -> {
            config.setProperty("etablissement.annee", txtEtabAnnee.getText().trim());
            config.setProperty("creneaux.jours", txtJours.getText().trim());

            configManager.getProperties().putAll(config);
            configManager.save();

            JOptionPane.showMessageDialog(this, "Configuration enregistrée avec succès !");
            if (onSaveCallback != null) {
                onSaveCallback.run();
            }
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setOpaque(false);
        btnPanel.add(btnSave);
        mainCard.add(btnPanel, BorderLayout.SOUTH);

        add(mainCard, BorderLayout.CENTER);
    }
}
