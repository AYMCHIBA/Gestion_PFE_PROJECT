package gestion.pfe.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;

public abstract class AbstractHistoryPanel extends JPanel {
    protected JTable tblMaster;
    protected DefaultTableModel modelMaster;

    protected JTable tblDetail;
    protected DefaultTableModel modelDetail;

    protected JButton btnRefresh;
    protected JButton btnExport;

    protected static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    protected static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public AbstractHistoryPanel(String title, String[] masterColumns, String[] detailColumns) {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(UITheme.BACKGROUND);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.setOpaque(false);

        btnRefresh = new UITheme.ModernButton("Rafraîchir", "secondary");
        btnExport = new UITheme.ModernButton("Exporter PDF", "success");

        topPanel.add(btnRefresh);
        topPanel.add(btnExport);

        add(topPanel, BorderLayout.NORTH);

        modelMaster = new DefaultTableModel(masterColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblMaster = new JTable(modelMaster);
        tblMaster.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UITheme.styleTable(tblMaster);

        modelDetail = new DefaultTableModel(detailColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblDetail = new JTable(modelDetail);
        UITheme.styleTable(tblDetail);

        tblMaster.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = tblMaster.getSelectedRow();
                if (selectedRow != -1) {
                    afficherDetails(selectedRow);
                } else {
                    modelDetail.setRowCount(0);
                }
            }
        });

        btnRefresh.addActionListener(e -> chargerDonnees());
        btnExport.addActionListener(e -> exporterPdf());

        JScrollPane scrollMaster = new JScrollPane(tblMaster);
        scrollMaster.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        scrollMaster.getViewport().setBackground(Color.WHITE);

        JScrollPane scrollDetail = new JScrollPane(tblDetail);
        scrollDetail.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        scrollDetail.getViewport().setBackground(Color.WHITE);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollMaster, scrollDetail);
        splitPane.setDividerLocation(220);
        splitPane.setResizeWeight(0.5);
        splitPane.setBorder(null);
        splitPane.setBackground(UITheme.BACKGROUND);
        add(splitPane, BorderLayout.CENTER);
    }

    protected abstract void chargerDonnees();
    protected abstract void afficherDetails(int masterModelIndex);
    protected abstract void exporterPdf();
}
