package id.sch.smktanjungpriok2.kesiswaan.ui.component;

import com.formdev.flatlaf.FlatClientProperties;
import id.sch.smktanjungpriok2.kesiswaan.model.importdata.ImportExecutionSummary;
import id.sch.smktanjungpriok2.kesiswaan.model.importdata.ImportPreviewResult;
import id.sch.smktanjungpriok2.kesiswaan.model.importdata.ImportStatus;
import id.sch.smktanjungpriok2.kesiswaan.model.importdata.StudentImportRow;
import id.sch.smktanjungpriok2.kesiswaan.model.importdata.TeacherImportRow;
import id.sch.smktanjungpriok2.kesiswaan.service.DataImportService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

/**
 * Dialog pratinjau dan konfirmasi import massal Excel untuk Data Siswa dan Guru.
 */
public class DataImportDialog extends JDialog {

    public enum ImportType {
        STUDENT,
        TEACHER
    }

    private final ImportType importType;
    private final DataImportService importService;
    private final Runnable onSuccessCallback;

    private File currentFile;
    private ImportPreviewResult<StudentImportRow> studentPreview;
    private ImportPreviewResult<TeacherImportRow> teacherPreview;

    private JLabel lblFileName;
    private JLabel lblTotalCount;
    private JLabel lblValidCount;
    private JLabel lblDuplicateCount;
    private JLabel lblErrorCount;

    private JTable tblPreview;
    private DefaultTableModel tableModel;

    private JCheckBox chkUpdateExisting;
    private JCheckBox chkAutoCreateAccounts;
    private JButton btnImport;
    private JButton btnChangeFile;
    private JButton btnCancel;
    private JProgressBar progressBar;

    public static void showStudentImportDialog(Window owner, File initialFile, Runnable onSuccess) {
        DataImportDialog dialog = new DataImportDialog(owner, ImportType.STUDENT, initialFile, onSuccess);
        dialog.setVisible(true);
    }

    public static void showTeacherImportDialog(Window owner, File initialFile, Runnable onSuccess) {
        DataImportDialog dialog = new DataImportDialog(owner, ImportType.TEACHER, initialFile, onSuccess);
        dialog.setVisible(true);
    }

    public DataImportDialog(Window owner, ImportType importType, File initialFile, Runnable onSuccessCallback) {
        super(owner, importType == ImportType.STUDENT ? "Import Data Siswa dari Excel" : "Import Data Guru dari Excel", ModalityType.APPLICATION_MODAL);
        this.importType = importType;
        this.currentFile = initialFile;
        this.importService = new DataImportService();
        this.onSuccessCallback = onSuccessCallback;

        setSize(950, 620);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(0, 14));
        getContentPane().setBackground(UiTheme.CANVAS_BG);

        initComponents();
        loadAndPreviewFile(currentFile);
    }

    private void initComponents() {
        // 1. TOP HEADER SECTION
        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        topPanel.setOpaque(false);
        topPanel.setBorder(new EmptyBorder(16, 20, 0, 20));

        JPanel headerTitle = new JPanel(new GridLayout(2, 1, 0, 3));
        headerTitle.setOpaque(false);

        JLabel lblTitle = new JLabel(importType == ImportType.STUDENT ? "Pratinjau Import Data Siswa (.xlsx)" : "Pratinjau Import Data Guru & Staf (.xlsx)");
        lblTitle.setFont(UiTheme.font(Font.BOLD, 18f));
        lblTitle.setForeground(UiTheme.ON_SURFACE);

        lblFileName = new JLabel("Berkas: " + (currentFile != null ? currentFile.getName() : "-"));
        lblFileName.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblFileName.setForeground(UiTheme.ON_SURFACE_VARIANT);

        headerTitle.add(lblTitle);
        headerTitle.add(lblFileName);
        topPanel.add(headerTitle, BorderLayout.NORTH);

        // KPI Badges Panel
        JPanel kpiPanel = new JPanel(new GridLayout(1, 4, 12, 0));
        kpiPanel.setOpaque(false);

        lblTotalCount = new JLabel("0", SwingConstants.CENTER);
        lblValidCount = new JLabel("0", SwingConstants.CENTER);
        lblDuplicateCount = new JLabel("0", SwingConstants.CENTER);
        lblErrorCount = new JLabel("0", SwingConstants.CENTER);

        kpiPanel.add(createKpiCard("TOTAL BARIS", lblTotalCount, new Color(241, 245, 249), new Color(30, 41, 59)));
        kpiPanel.add(createKpiCard("SIAP SIMPAN", lblValidCount, new Color(220, 252, 231), new Color(22, 101, 52)));
        kpiPanel.add(createKpiCard("DUPLIKAT (SUDAH ADA)", lblDuplicateCount, new Color(254, 240, 138), new Color(133, 77, 14)));
        kpiPanel.add(createKpiCard("BERMASALAH / ERROR", lblErrorCount, new Color(254, 226, 226), new Color(153, 27, 27)));

        topPanel.add(kpiPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        // 2. CENTER TABLE PREVIEW
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.setBorder(new EmptyBorder(8, 20, 0, 20));

        String[] columns = (importType == ImportType.STUDENT)
                ? new String[]{"Baris", "Status", "NIS", "Nama Lengkap Siswa", "L/P", "Kelas", "Keterangan Validasi"}
                : new String[]{"Baris", "Status", "NIP", "Nama Lengkap Guru", "L/P", "Guru BK", "Keterangan Validasi"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblPreview = new JTable(tableModel);
        tblPreview.setRowHeight(28);
        tblPreview.getTableHeader().setFont(UiTheme.font(Font.BOLD, 12f));
        tblPreview.setFont(UiTheme.font(Font.PLAIN, 12f));
        tblPreview.getColumnModel().getColumn(0).setPreferredWidth(50);
        tblPreview.getColumnModel().getColumn(1).setPreferredWidth(120);
        tblPreview.getColumnModel().getColumn(2).setPreferredWidth(100);
        tblPreview.getColumnModel().getColumn(3).setPreferredWidth(180);
        tblPreview.getColumnModel().getColumn(4).setPreferredWidth(45);
        tblPreview.getColumnModel().getColumn(5).setPreferredWidth(85);
        tblPreview.getColumnModel().getColumn(6).setPreferredWidth(280);

        tblPreview.getColumnModel().getColumn(1).setCellRenderer(new StatusBadgeRenderer());

        JScrollPane scrollPane = new JScrollPane(tblPreview);
        scrollPane.putClientProperty(FlatClientProperties.STYLE, "arc: 10; border: 1,#E2E8F0;");
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // 3. BOTTOM OPTIONS & ACTION BUTTONS
        JPanel bottomPanel = new JPanel(new BorderLayout(0, 10));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(new EmptyBorder(10, 20, 16, 20));

        // Options Checkboxes
        JPanel optionsPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        optionsPanel.setOpaque(false);

        chkUpdateExisting = new JCheckBox("Perbarui data yang sudah ada jika NIS / NIP terdaftar di sistem (Update / Upsert)");
        chkUpdateExisting.setFont(UiTheme.font(Font.PLAIN, 12f));
        chkUpdateExisting.setOpaque(false);
        chkUpdateExisting.addActionListener(e -> updateImportButtonState());

        String autoAccountLabel = (importType == ImportType.STUDENT)
                ? "Otomatis buatkan akun login siswa (Username: NIS, Password Default: NIS)"
                : "Otomatis buatkan akun login guru (Username: NIP, Password Default: NIP)";
        chkAutoCreateAccounts = new JCheckBox(autoAccountLabel);
        chkAutoCreateAccounts.setFont(UiTheme.font(Font.BOLD, 12f));
        chkAutoCreateAccounts.setForeground(new Color(30, 41, 89));
        chkAutoCreateAccounts.setSelected(true);
        chkAutoCreateAccounts.setOpaque(false);

        optionsPanel.add(chkUpdateExisting);
        optionsPanel.add(chkAutoCreateAccounts);
        bottomPanel.add(optionsPanel, BorderLayout.NORTH);

        // Progress bar (hidden initially)
        progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);
        progressBar.putClientProperty(FlatClientProperties.STYLE, "arc: 999;");
        bottomPanel.add(progressBar, BorderLayout.CENTER);

        // Buttons
        JPanel buttonsPanel = new JPanel(new BorderLayout());
        buttonsPanel.setOpaque(false);

        btnChangeFile = new JButton("Pilih Berkas Lain...");
        btnChangeFile.setFont(UiTheme.font(Font.PLAIN, 12f));
        btnChangeFile.putClientProperty(FlatClientProperties.STYLE, "arc: 8;");
        btnChangeFile.addActionListener(e -> chooseAnotherFile());
        buttonsPanel.add(btnChangeFile, BorderLayout.WEST);

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightBtns.setOpaque(false);

        btnCancel = new JButton("Batal");
        btnCancel.setFont(UiTheme.font(Font.PLAIN, 12f));
        btnCancel.putClientProperty(FlatClientProperties.STYLE, "arc: 8;");
        btnCancel.addActionListener(e -> dispose());

        btnImport = new JButton("Simpan & Import (0 Data)");
        btnImport.setFont(UiTheme.font(Font.BOLD, 13f));
        btnImport.setForeground(Color.WHITE);
        btnImport.setBackground(UiTheme.PRIMARY);
        btnImport.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #4353FF; hoverBackground: #3444F2");
        btnImport.addActionListener(e -> processImport());

        rightBtns.add(btnCancel);
        rightBtns.add(btnImport);
        buttonsPanel.add(rightBtns, BorderLayout.EAST);

        bottomPanel.add(buttonsPanel, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createKpiCard(String label, JLabel valueLabel, Color bg, Color textCol) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(bg);
        card.setBorder(new EmptyBorder(8, 12, 8, 12));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 10;");

        JLabel lbl = new JLabel(label, SwingConstants.CENTER);
        lbl.setFont(UiTheme.font(Font.BOLD, 10f));
        lbl.setForeground(textCol);

        valueLabel.setFont(UiTheme.font(Font.BOLD, 20f));
        valueLabel.setForeground(textCol);

        card.add(lbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private void chooseAnotherFile() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Pilih Berkas Excel Import Data");
        fc.setFileFilter(new FileNameExtensionFilter("Berkas Microsoft Excel (*.xlsx)", "xlsx"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            loadAndPreviewFile(fc.getSelectedFile());
        }
    }

    private void loadAndPreviewFile(File file) {
        if (file == null) return;
        this.currentFile = file;
        lblFileName.setText("Berkas: " + file.getName() + " (" + file.getAbsolutePath() + ")");

        tableModel.setRowCount(0);
        btnImport.setEnabled(false);

        try {
            if (importType == ImportType.STUDENT) {
                studentPreview = importService.previewStudentImport(file);
                lblTotalCount.setText(String.valueOf(studentPreview.getTotalRows()));
                lblValidCount.setText(String.valueOf(studentPreview.getValidCount()));
                lblDuplicateCount.setText(String.valueOf(studentPreview.getDuplicateCount()));
                lblErrorCount.setText(String.valueOf(studentPreview.getErrorCount()));

                for (StudentImportRow r : studentPreview.getRows()) {
                    tableModel.addRow(new Object[]{
                            r.getRowNum(),
                            r.getValidationStatus(),
                            r.getNis(),
                            r.getFullName(),
                            r.getGender(),
                            r.getClassName(),
                            r.getValidationMessage()
                    });
                }
            } else {
                teacherPreview = importService.previewTeacherImport(file);
                lblTotalCount.setText(String.valueOf(teacherPreview.getTotalRows()));
                lblValidCount.setText(String.valueOf(teacherPreview.getValidCount()));
                lblDuplicateCount.setText(String.valueOf(teacherPreview.getDuplicateCount()));
                lblErrorCount.setText(String.valueOf(teacherPreview.getErrorCount()));

                for (TeacherImportRow r : teacherPreview.getRows()) {
                    tableModel.addRow(new Object[]{
                            r.getRowNum(),
                            r.getValidationStatus(),
                            r.getNip(),
                            r.getFullName(),
                            r.getGender(),
                            r.isCounselor() ? "Ya" : "Tidak",
                            r.getValidationMessage()
                    });
                }
            }

            updateImportButtonState();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal membaca berkas Excel: " + ex.getMessage(),
                    "Format Berkas Tidak Valid",
                    JOptionPane.ERROR_MESSAGE);
            lblTotalCount.setText("0");
            lblValidCount.setText("0");
            lblDuplicateCount.setText("0");
            lblErrorCount.setText("0");
            btnImport.setEnabled(false);
            btnImport.setText("Simpan & Import (0 Data)");
        }
    }

    private void updateImportButtonState() {
        boolean updateDup = chkUpdateExisting.isSelected();
        int processableCount = 0;

        if (importType == ImportType.STUDENT && studentPreview != null) {
            processableCount = studentPreview.getValidCount() + (updateDup ? studentPreview.getDuplicateCount() : 0);
        } else if (importType == ImportType.TEACHER && teacherPreview != null) {
            processableCount = teacherPreview.getValidCount() + (updateDup ? teacherPreview.getDuplicateCount() : 0);
        }

        btnImport.setEnabled(processableCount > 0);
        btnImport.setText("Simpan & Import (" + processableCount + " Data)");
    }

    private void processImport() {
        boolean updateExisting = chkUpdateExisting.isSelected();
        boolean autoCreate = chkAutoCreateAccounts.isSelected();

        int targetCount = 0;
        if (importType == ImportType.STUDENT && studentPreview != null) {
            targetCount = studentPreview.getValidCount() + (updateExisting ? studentPreview.getDuplicateCount() : 0);
        } else if (importType == ImportType.TEACHER && teacherPreview != null) {
            targetCount = teacherPreview.getValidCount() + (updateExisting ? teacherPreview.getDuplicateCount() : 0);
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin memproses " + targetCount + " data ke sistem?\n"
                        + "- Opsi Perbarui Duplikat: " + (updateExisting ? "YA (Update)" : "TIDAK (Lewati)") + "\n"
                        + "- Otomatis Buat Akun Login: " + (autoCreate ? "YA" : "TIDAK") + "\n\n"
                        + "Pastikan data sudah sesuai sebelum melanjutkan.",
                "Konfirmasi Eksekusi Import",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        setButtonsEnabled(false);
        progressBar.setVisible(true);

        SwingWorker<ImportExecutionSummary, Void> worker = new SwingWorker<>() {
            @Override
            protected ImportExecutionSummary doInBackground() {
                if (importType == ImportType.STUDENT) {
                    return importService.executeStudentImport(studentPreview.getRows(), updateExisting, autoCreate);
                } else {
                    return importService.executeTeacherImport(teacherPreview.getRows(), updateExisting, autoCreate);
                }
            }

            @Override
            protected void done() {
                progressBar.setVisible(false);
                setButtonsEnabled(true);
                try {
                    ImportExecutionSummary summary = get();
                    if (summary.isSuccess()) {
                        String msg = String.format("""
                                        Import Data Berhasil Diselesaikan!
                                        
                                        • Data Baru Ditambahkan: %d
                                        • Data Berhasil Diperbarui: %d
                                        • Data Dilewati: %d
                                        • Akun Login Dibuat / Ditautkan: %d
                                        """,
                                summary.getInsertedCount(),
                                summary.getUpdatedCount(),
                                summary.getSkippedCount(),
                                summary.getUserAccountsCreated());

                        JOptionPane.showMessageDialog(DataImportDialog.this,
                                msg,
                                "Import Selesai",
                                JOptionPane.INFORMATION_MESSAGE);

                        if (onSuccessCallback != null) {
                            onSuccessCallback.run();
                        }
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(DataImportDialog.this,
                                "Terjadi kendala saat eksekusi import:\n" + summary.getErrorMessage(),
                                "Galat Import",
                                JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(DataImportDialog.this,
                            "Gagal menyelesaikan proses import: " + ex.getMessage(),
                            "Galat Tak Terduga",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        worker.execute();
    }

    private void setButtonsEnabled(boolean enabled) {
        btnImport.setEnabled(enabled);
        btnChangeFile.setEnabled(enabled);
        btnCancel.setEnabled(enabled);
        chkUpdateExisting.setEnabled(enabled);
        chkAutoCreateAccounts.setEnabled(enabled);
    }

    private static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setFont(UiTheme.font(Font.BOLD, 11f));

            if (value instanceof ImportStatus status) {
                switch (status) {
                    case VALID -> {
                        lbl.setText("SIAP SIMPAN");
                        lbl.setForeground(new Color(22, 101, 52));
                        if (!isSelected) lbl.setBackground(new Color(220, 252, 231));
                    }
                    case DUPLICATE -> {
                        lbl.setText("DUPLIKAT");
                        lbl.setForeground(new Color(133, 77, 14));
                        if (!isSelected) lbl.setBackground(new Color(254, 240, 138));
                    }
                    case ERROR -> {
                        lbl.setText("ERROR");
                        lbl.setForeground(new Color(153, 27, 27));
                        if (!isSelected) lbl.setBackground(new Color(254, 226, 226));
                    }
                }
            }
            lbl.setOpaque(true);
            return lbl;
        }
    }
}
