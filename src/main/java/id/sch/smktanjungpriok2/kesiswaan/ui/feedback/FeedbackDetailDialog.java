package id.sch.smktanjungpriok2.kesiswaan.ui.feedback;

import com.formdev.flatlaf.FlatClientProperties;
import id.sch.smktanjungpriok2.kesiswaan.model.Feedback;
import id.sch.smktanjungpriok2.kesiswaan.model.FeedbackResponse;
import id.sch.smktanjungpriok2.kesiswaan.model.FeedbackStatus;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.service.FeedbackService;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.RoundedPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.util.List;

/**
 * Dialog rincian aspirasi siswa dan percakapan tanggapan tertulis resmi sekolah (FDB-04, FDB-05, FDB-06).
 */
public class FeedbackDetailDialog extends JDialog {

    private final int feedbackId;
    private final User currentUser;
    private final boolean staffMode;
    private final FeedbackService feedbackService;

    private Feedback feedback;
    private JLabel lblStatusBadge;
    private JPanel threadContainer;
    private JTextArea taReply;
    private JComboBox<FeedbackStatus> cbTargetStatus;
    private boolean updated = false;

    public FeedbackDetailDialog(Window owner, int feedbackId, User currentUser) {
        super(owner, "Rincian Aspirasi & Tanggapan Resmi Sekolah", ModalityType.APPLICATION_MODAL);
        this.feedbackId = feedbackId;
        this.currentUser = currentUser;
        this.feedbackService = new FeedbackService();
        this.feedback = feedbackService.getFeedbackById(feedbackId, currentUser);

        boolean isMyOwnSubmission = feedback != null && feedback.getSenderUserId() != null
                && feedback.getSenderUserId().equals(currentUser != null ? currentUser.getId() : -1)
                && !feedback.isStudentSender();

        boolean canReplyRole = currentUser != null
                && currentUser.getRole() != Role.SISWA
                && currentUser.getRole() != Role.KEPALA_SEKOLAH
                && currentUser.getRole() != Role.GURU
                && currentUser.getRole() != Role.GURU_PIKET;

        if (currentUser != null && currentUser.getRole() == Role.WALI_KELAS && feedback != null && !feedback.isStudentSender()) {
            canReplyRole = false;
        }

        this.staffMode = canReplyRole && !isMyOwnSubmission;

        if (staffMode) {
            try {
                feedbackService.markAsReadIfNew(feedbackId, currentUser);
                updated = true;
            } catch (Exception ignored) {
            }
        }

        setSize(820, staffMode ? 740 : 600);
        setMinimumSize(new Dimension(740, 540));
        setLocationRelativeTo(owner);

        initComponents();
        refreshThread();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UiTheme.CANVAS_BG);
        root.setBorder(new EmptyBorder(16, 20, 16, 20));

        // 1. Panel Atas: Rincian Pesan Pengirim (Siswa / Guru)
        RoundedPanel infoCard = new RoundedPanel(new BorderLayout(0, 10), 14, Color.WHITE, UiTheme.CARD_BORDER);
        infoCard.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel topRow = new JPanel(new BorderLayout(12, 0));
        topRow.setOpaque(false);

        String senderText;
        if (feedback != null && feedback.isStudentSender() && feedback.getStudentId() > 0) {
            senderText = String.format("%s (%s • Kelas %s)",
                    feedback.getStudentName(), feedback.getStudentNis(), feedback.getClassName());
        } else if (feedback != null) {
            String roleLabel = feedback.getSenderRole() != null ? feedback.getSenderRole() : "GURU";
            try {
                roleLabel = Role.fromString(feedback.getSenderRole()).getDisplayName();
            } catch (Exception ignored) {}
            String nipOrDash = feedback.getSenderIdentityNumber() != null ? feedback.getSenderIdentityNumber() : "-";
            senderText = String.format("%s (NIP: %s • %s)",
                    feedback.getSenderDisplayName(), nipOrDash, roleLabel);
        } else {
            senderText = "-";
        }

        JLabel lblSender = new JLabel(senderText);
        lblSender.setFont(UiTheme.font(Font.BOLD, 14f));
        lblSender.setForeground(UiTheme.ON_SURFACE);
        topRow.add(lblSender, BorderLayout.WEST);

        FeedbackStatus st = feedback.getStatus() != null ? feedback.getStatus() : FeedbackStatus.BARU;
        lblStatusBadge = UiTheme.createBadge(st.getDisplayName(), Color.decode(st.getHexColor()), Color.decode(st.getBgHexColor()));
        topRow.add(lblStatusBadge, BorderLayout.EAST);

        infoCard.add(topRow, BorderLayout.NORTH);

        JPanel metaAndBody = new JPanel(new BorderLayout(0, 8));
        metaAndBody.setOpaque(false);

        String targetRoleName = feedback.getDefaultTargetRole() != null
                ? feedback.getDefaultTargetRole().getDisplayName() : "Staf Sekolah";
        JLabel lblMeta = new JLabel(String.format("Kategori: %s (Tujuan: %s)  |  Waktu Kirim: %s",
                feedback.getCategoryName(), targetRoleName, feedback.getCreatedAt()));
        lblMeta.setFont(UiTheme.font(Font.PLAIN, 11.5f));
        lblMeta.setForeground(UiTheme.ON_SURFACE_VARIANT);

        JLabel lblSubject = new JLabel("Subjek: " + feedback.getSubject());
        lblSubject.setFont(UiTheme.font(Font.BOLD, 13.5f));
        lblSubject.setForeground(UiTheme.PRIMARY);

        JPanel metaHeader = new JPanel(new GridLayout(2, 1, 0, 3));
        metaHeader.setOpaque(false);
        metaHeader.add(lblMeta);
        metaHeader.add(lblSubject);
        metaAndBody.add(metaHeader, BorderLayout.NORTH);

        JTextArea taMessage = new JTextArea(feedback.getContent());
        taMessage.setEditable(false);
        taMessage.setLineWrap(true);
        taMessage.setWrapStyleWord(true);
        taMessage.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        taMessage.setBackground(UiTheme.SURFACE_CONTAINER_LOW);
        taMessage.setBorder(new EmptyBorder(10, 12, 10, 12));

        JScrollPane spMsg = new JScrollPane(taMessage);
        spMsg.setPreferredSize(new Dimension(100, 95));
        spMsg.setBorder(BorderFactory.createLineBorder(UiTheme.CARD_BORDER));
        metaAndBody.add(spMsg, BorderLayout.CENTER);

        infoCard.add(metaAndBody, BorderLayout.CENTER);
        root.add(infoCard, BorderLayout.NORTH);

        // 2. Panel Tengah: Riwayat Tanggapan Resmi Sekolah
        RoundedPanel threadCard = new RoundedPanel(new BorderLayout(0, 8), 14, Color.WHITE, UiTheme.CARD_BORDER);
        threadCard.setBorder(new EmptyBorder(12, 18, 12, 18));

        JLabel lblThreadTitle = new JLabel("Riwayat Tanggapan Resmi Sekolah");
        lblThreadTitle.setFont(UiTheme.font(Font.BOLD, 13.5f));
        lblThreadTitle.setForeground(UiTheme.ON_SURFACE);
        threadCard.add(lblThreadTitle, BorderLayout.NORTH);

        threadContainer = new JPanel();
        threadContainer.setLayout(new BoxLayout(threadContainer, BoxLayout.Y_AXIS));
        threadContainer.setBackground(Color.WHITE);

        JScrollPane spThread = new JScrollPane(threadContainer);
        spThread.setBorder(null);
        spThread.getVerticalScrollBar().setUnitIncrement(16);
        threadCard.add(spThread, BorderLayout.CENTER);

        root.add(threadCard, BorderLayout.CENTER);

        // 3. Panel Bawah: Form Balasan Staf atau Tombol Tutup
        if (staffMode) {
            RoundedPanel replyCard = new RoundedPanel(new BorderLayout(0, 10), 14, Color.WHITE, UiTheme.CARD_BORDER);
            replyCard.setBorder(new EmptyBorder(14, 18, 14, 18));

            JLabel lblReplyTitle = new JLabel("Tulis Tanggapan Tertulis Resmi / Perbarui Status");
            lblReplyTitle.setFont(UiTheme.font(Font.BOLD, 13f));
            lblReplyTitle.setForeground(UiTheme.ON_SURFACE);
            replyCard.add(lblReplyTitle, BorderLayout.NORTH);

            taReply = new JTextArea(3, 30);
            taReply.setFont(UiTheme.font(Font.PLAIN, 12.5f));
            taReply.setLineWrap(true);
            taReply.setWrapStyleWord(true);
            taReply.setBorder(new EmptyBorder(8, 10, 8, 10));
            taReply.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT,
                    "Tuliskan tanggapan atau tindak lanjut resmi sekolah yang akan dibaca oleh siswa...");

            JScrollPane spReply = new JScrollPane(taReply);
            spReply.setPreferredSize(new Dimension(100, 75));
            replyCard.add(spReply, BorderLayout.CENTER);

            JPanel actionContainer = new JPanel(new GridLayout(2, 1, 0, 10));
            actionContainer.setOpaque(false);

            // Baris 1: Kontrol Perubahan Status
            JPanel rowStatus = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            rowStatus.setOpaque(false);
            JLabel lblSt = new JLabel("Perbarui Status:");
            lblSt.setFont(UiTheme.font(Font.BOLD, 12f));
            cbTargetStatus = new JComboBox<>(new FeedbackStatus[]{
                    FeedbackStatus.SELESAI,
                    FeedbackStatus.DIPROSES,
                    FeedbackStatus.DIBACA
            });
            cbTargetStatus.setFont(UiTheme.font(Font.PLAIN, 12f));
            cbTargetStatus.setPreferredSize(new Dimension(175, 34));

            JButton btnUpdateStatusOnly = new JButton("Ubah Status Saja");
            btnUpdateStatusOnly.setFont(UiTheme.font(Font.BOLD, 12f));
            btnUpdateStatusOnly.setPreferredSize(new Dimension(145, 34));
            btnUpdateStatusOnly.addActionListener(e -> handleStatusOnlyUpdate());

            rowStatus.add(lblSt);
            rowStatus.add(cbTargetStatus);
            rowStatus.add(btnUpdateStatusOnly);

            // Baris 2: Tombol Aksi Dialog (Tutup & Kirim)
            JPanel rowBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            rowBtns.setOpaque(false);

            JButton btnClose = new JButton("Tutup");
            btnClose.setFont(UiTheme.font(Font.BOLD, 12f));
            btnClose.setPreferredSize(new Dimension(100, 36));
            btnClose.addActionListener(e -> dispose());

            JButton btnSend = new JButton("Kirim Tanggapan Resmi");
            btnSend.setFont(UiTheme.font(Font.BOLD, 12.5f));
            btnSend.setForeground(Color.WHITE);
            btnSend.setBackground(UiTheme.PRIMARY);
            btnSend.setIcon(UiTheme.icon("check_circle", 16, Color.WHITE));
            btnSend.setIconTextGap(8);
            btnSend.setPreferredSize(new Dimension(200, 36));
            btnSend.putClientProperty(FlatClientProperties.STYLE, "arc: 10; background: #4353FF; hoverBackground: #2333E7");
            btnSend.addActionListener(e -> handleSendResponse());

            rowBtns.add(btnClose);
            rowBtns.add(btnSend);

            actionContainer.add(rowStatus);
            actionContainer.add(rowBtns);

            replyCard.add(actionContainer, BorderLayout.SOUTH);
            root.add(replyCard, BorderLayout.SOUTH);
        } else {
            JPanel closeBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            closeBar.setOpaque(false);
            JButton btnClose = new JButton("Tutup");
            btnClose.setFont(UiTheme.font(Font.BOLD, 12.5f));
            btnClose.setPreferredSize(new Dimension(110, 36));
            btnClose.addActionListener(e -> dispose());
            closeBar.add(btnClose);
            root.add(closeBar, BorderLayout.SOUTH);
        }

        setContentPane(root);
    }

    private void refreshThread() {
        feedback = feedbackService.getFeedbackById(feedbackId, currentUser);
        if (feedback != null && feedback.getStatus() != null) {
            FeedbackStatus st = feedback.getStatus();
            lblStatusBadge.setText(st.getDisplayName());
            lblStatusBadge.setForeground(Color.decode(st.getHexColor()));
            lblStatusBadge.setBackground(Color.decode(st.getBgHexColor()));
        }

        threadContainer.removeAll();
        List<FeedbackResponse> responses = feedbackService.getResponses(feedbackId);
        if (responses.isEmpty()) {
            JLabel empty = new JLabel("Belum ada tanggapan tertulis resmi dari pihak sekolah.", SwingConstants.CENTER);
            empty.setFont(UiTheme.font(Font.ITALIC, 12.5f));
            empty.setForeground(UiTheme.ON_SURFACE_VARIANT);
            empty.setBorder(new EmptyBorder(24, 12, 24, 12));
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            threadContainer.add(empty);
        } else {
            for (FeedbackResponse r : responses) {
                JPanel item = new JPanel(new BorderLayout(0, 6));
                item.setBackground(UiTheme.hex("#F8FAFC"));
                item.setBorder(BorderFactory.createCompoundBorder(
                        new MatteBorder(0, 3, 0, 0, UiTheme.PRIMARY),
                        new EmptyBorder(10, 12, 10, 12)
                ));
                item.setAlignmentX(Component.LEFT_ALIGNMENT);

                String roleLabel = r.getResponderRole() != null ? r.getResponderRole().getDisplayName() : "Staf";
                JLabel head = new JLabel(String.format("%s (%s)  •  %s",
                        r.getResponderName(), roleLabel, r.getCreatedAt()));
                head.setFont(UiTheme.font(Font.BOLD, 12f));
                head.setForeground(UiTheme.PRIMARY);

                JTextArea body = new JTextArea(r.getResponseText());
                body.setEditable(false);
                body.setLineWrap(true);
                body.setWrapStyleWord(true);
                body.setOpaque(false);
                body.setFont(UiTheme.font(Font.PLAIN, 12.5f));
                body.setForeground(UiTheme.ON_SURFACE);

                item.add(head, BorderLayout.NORTH);
                item.add(body, BorderLayout.CENTER);

                threadContainer.add(item);
                threadContainer.add(Box.createRigidArea(new Dimension(0, 8)));
            }
        }
        threadContainer.revalidate();
        threadContainer.repaint();
    }

    private void handleStatusOnlyUpdate() {
        FeedbackStatus target = (FeedbackStatus) cbTargetStatus.getSelectedItem();
        if (target == null) return;
        try {
            feedbackService.updateStatus(feedbackId, target, currentUser);
            updated = true;
            refreshThread();
            JOptionPane.showMessageDialog(this,
                    "Status penanganan aspirasi diperbarui menjadi: " + target.getDisplayName(),
                    "Status Diperbarui", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSendResponse() {
        String text = taReply.getText();
        if (text == null || text.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tuliskan isi tanggapan resmi terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        FeedbackStatus target = (FeedbackStatus) cbTargetStatus.getSelectedItem();
        try {
            feedbackService.addOfficialResponse(feedbackId, text, target, currentUser);
            taReply.setText("");
            updated = true;
            refreshThread();
            JOptionPane.showMessageDialog(this,
                    "Tanggapan resmi berhasil dikirim dan status diperbarui.",
                    "Tanggapan Terkirim", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Mengirim Tanggapan", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isUpdated() {
        return updated;
    }
}
