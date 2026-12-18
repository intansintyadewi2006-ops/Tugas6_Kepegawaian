package view;

import controller.PegawaiController;
import interfaces.PegawaiInterface;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDesktopPane;
import javax.swing.JFrame;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import model.Agama;
import model.Pegawai;

public class FormPegawai extends JInternalFrame {

    private final PegawaiInterface controller = new PegawaiController();
    private List<Pegawai> currentList = new ArrayList<>();
    private int selectedId = -1;

    private JTextField txtNip;
    private JTextField txtNama;
    private JComboBox<String> cmbJenisKelamin;
    private JComboBox<Agama> cmbAgama;
    private JTextField txtEmail;
    private JTextField txtNoHp;
    private JTextField txtGajiPokok;
    private JComboBox<String> cmbStatus;
    private JTextField txtCari;

    private JButton btnSimpan;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnReset;
    private JButton btnCari;
    private JButton btnTampilSemua;

    private JTable tblPegawai;
    private DefaultTableModel tableModel;

    public FormPegawai() {
        super("Pengelolaan Data Pegawai", true, true, true, true);
        initUI();
        loadComboAgama();
        loadTabelPegawai(controller.tampilSemua());
        resetForm();
        setSize(950, 600);
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel Form Input
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Biodata Pegawai"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        txtNip = new JTextField(20);
        txtNama = new JTextField(20);
        cmbJenisKelamin = new JComboBox<>(new String[]{"-- Pilih --", "Laki-laki", "Perempuan"});
        cmbAgama = new JComboBox<>();
        txtEmail = new JTextField(20);
        txtNoHp = new JTextField(20);
        txtGajiPokok = new JTextField(20);
        cmbStatus = new JComboBox<>(new String[]{"-- Pilih --", "Tetap", "Kontrak", "Aktif", "Cuti", "Nonaktif"});

        // Kolom Kiri
        addField(formPanel, gbc, 0, 0, "NIP (18 digit) *:", txtNip);
        addField(formPanel, gbc, 0, 1, "Nama Lengkap *:", txtNama);
        addField(formPanel, gbc, 0, 2, "Jenis Kelamin *:", cmbJenisKelamin);
        addField(formPanel, gbc, 0, 3, "Agama *:", cmbAgama);

        // Kolom Kanan
        addField(formPanel, gbc, 2, 0, "Email:", txtEmail);
        addField(formPanel, gbc, 2, 1, "No. HP:", txtNoHp);
        addField(formPanel, gbc, 2, 2, "Gaji Pokok (Rp):", txtGajiPokok);
        addField(formPanel, gbc, 2, 3, "Status Pegawai *:", cmbStatus);

        // Panel Tombol Aksi
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        btnSimpan = new JButton("Simpan");
        btnUbah = new JButton("Ubah");
        btnHapus = new JButton("Hapus");
        btnReset = new JButton("Reset");

        btnPanel.add(btnSimpan);
        btnPanel.add(btnUbah);
        btnPanel.add(btnHapus);
        btnPanel.add(btnReset);

        JPanel topContainer = new JPanel(new BorderLayout(5, 5));
        topContainer.add(formPanel, BorderLayout.CENTER);
        topContainer.add(btnPanel, BorderLayout.SOUTH);

        // Panel Pencarian & Tabel
        JPanel tableContainer = new JPanel(new BorderLayout(5, 5));
        tableContainer.setBorder(BorderFactory.createTitledBorder("Daftar Pegawai"));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        searchPanel.add(new JLabel("Cari (NIP / Nama):"));
        txtCari = new JTextField(25);
        btnCari = new JButton("Cari");
        btnTampilSemua = new JButton("Tampil Semua");
        searchPanel.add(txtCari);
        searchPanel.add(btnCari);
        searchPanel.add(btnTampilSemua);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "NIP", "Nama", "Jenis Kelamin", "Agama", "Email", "No. HP", "Gaji Pokok", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblPegawai = new JTable(tableModel);
        tblPegawai.setRowHeight(24);
        JScrollPane scrollPane = new JScrollPane(tblPegawai);
        scrollPane.setPreferredSize(new Dimension(900, 260));

        tableContainer.add(searchPanel, BorderLayout.NORTH);
        tableContainer.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(topContainer, BorderLayout.NORTH);
        mainPanel.add(tableContainer, BorderLayout.CENTER);
        add(mainPanel, BorderLayout.CENTER);

        // Event Listeners
        btnSimpan.addActionListener(e -> aksiSimpan());
        btnUbah.addActionListener(e -> aksiUbah());
        btnHapus.addActionListener(e -> aksiHapus());
        btnReset.addActionListener(e -> resetForm());
        btnCari.addActionListener(e -> aksiCari());
        txtCari.addActionListener(e -> aksiCari());
        btnTampilSemua.addActionListener(e -> {
            txtCari.setText("");
            loadTabelPegawai(controller.tampilSemua());
        });

        tblPegawai.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                pilihBarisTabel();
            }
        });
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int col, int row, String label, java.awt.Component comp) {
        gbc.gridx = col;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = col + 1;
        gbc.weightx = 1.0;
        panel.add(comp, gbc);
    }

    private void loadComboAgama() {
        cmbAgama.removeAllItems();
        cmbAgama.addItem(new Agama(0, "-- Pilih Agama --"));
        for (Agama a : controller.loadAgama()) {
            cmbAgama.addItem(a);
        }
    }

    private void loadTabelPegawai(List<Pegawai> list) {
        currentList = list;
        tableModel.setRowCount(0);
        for (Pegawai p : list) {
            tableModel.addRow(new Object[]{
                p.getId(),
                p.getNip(),
                p.getNama(),
                p.getJenisKelamin(),
                p.getNamaAgama(),
                p.getEmail(),
                p.getNoHp(),
                String.format("%.0f", p.getGajiPokok()),
                p.getStatusPegawai()
            });
        }
    }

    private Pegawai validasiDanAmbilInput(boolean isEdit) {
        String nip = txtNip.getText().trim();
        String nama = txtNama.getText().trim();
        String jenisKelamin = (String) cmbJenisKelamin.getSelectedItem();
        Agama agama = (Agama) cmbAgama.getSelectedItem();
        String email = txtEmail.getText().trim();
        String noHp = txtNoHp.getText().trim();
        String gajiStr = txtGajiPokok.getText().trim();
        String status = (String) cmbStatus.getSelectedItem();

        if (nip.isEmpty() || nama.isEmpty()
                || cmbJenisKelamin.getSelectedIndex() <= 0
                || agama == null || agama.getId() == 0
                || cmbStatus.getSelectedIndex() <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Field bertanda (*) wajib diisi: NIP, Nama, Jenis Kelamin, Agama, dan Status Pegawai!",
                    "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        if (!nip.matches("\\d{18}")) {
            JOptionPane.showMessageDialog(this,
                    "NIP harus terdiri dari tepat 18 digit angka!",
                    "Validasi NIP", JOptionPane.WARNING_MESSAGE);
            txtNip.requestFocus();
            return null;
        }

        int excludeId = isEdit ? selectedId : 0;
        if (controller.isNipExists(nip, excludeId)) {
            JOptionPane.showMessageDialog(this,
                    "NIP " + nip + " sudah terdaftar di database! Gunakan NIP lain.",
                    "NIP Duplikat", JOptionPane.WARNING_MESSAGE);
            txtNip.requestFocus();
            return null;
        }

        if (!email.isEmpty() && !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            JOptionPane.showMessageDialog(this,
                    "Format email tidak valid! Contoh: nama@domain.com",
                    "Validasi Email", JOptionPane.WARNING_MESSAGE);
            txtEmail.requestFocus();
            return null;
        }

        if (!noHp.isEmpty() && !noHp.matches("\\d+")) {
            JOptionPane.showMessageDialog(this,
                    "No. HP hanya boleh berisi angka!",
                    "Validasi No. HP", JOptionPane.WARNING_MESSAGE);
            txtNoHp.requestFocus();
            return null;
        }

        double gajiPokok = 0;
        if (!gajiStr.isEmpty()) {
            try {
                gajiPokok = Double.parseDouble(gajiStr);
                if (gajiPokok < 0) {
                    JOptionPane.showMessageDialog(this,
                            "Gaji pokok tidak boleh bernilai negatif!",
                            "Validasi Gaji", JOptionPane.WARNING_MESSAGE);
                    txtGajiPokok.requestFocus();
                    return null;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Gaji pokok harus berupa angka yang valid!",
                        "Validasi Gaji", JOptionPane.WARNING_MESSAGE);
                txtGajiPokok.requestFocus();
                return null;
            }
        }

        Pegawai p = new Pegawai();
        if (isEdit) {
            p.setId(selectedId);
        }
        p.setNip(nip);
        p.setNama(nama);
        p.setJenisKelamin(jenisKelamin);
        p.setIdAgama(agama.getId());
        p.setEmail(email);
        p.setNoHp(noHp);
        p.setGajiPokok(gajiPokok);
        p.setStatusPegawai(status);
        return p;
    }

    private void aksiSimpan() {
        Pegawai p = validasiDanAmbilInput(false);
        if (p == null) return;

        if (controller.tambah(p)) {
            JOptionPane.showMessageDialog(this, "Data pegawai berhasil disimpan!",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadTabelPegawai(controller.tampilSemua());
            resetForm();
        }
    }

    private void aksiUbah() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data pegawai pada tabel terlebih dahulu!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Pegawai p = validasiDanAmbilInput(true);
        if (p == null) return;

        if (controller.ubah(p)) {
            JOptionPane.showMessageDialog(this, "Data pegawai berhasil diubah!",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadTabelPegawai(controller.tampilSemua());
            resetForm();
        }
    }

    private void aksiHapus() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data pegawai yang akan dihapus terlebih dahulu!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (controller.hitungRiwayatPendidikan(selectedId) > 0) {
            JOptionPane.showMessageDialog(this,
                    "Data pegawai tidak dapat dihapus karena masih memiliki riwayat pendidikan. Hapus riwayat pendidikannya terlebih dahulu.",
                    "Penghapusan Ditolak", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus data pegawai ini?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            if (controller.hapus(selectedId)) {
                JOptionPane.showMessageDialog(this, "Data pegawai berhasil dihapus!",
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadTabelPegawai(controller.tampilSemua());
                resetForm();
            }
        }
    }

    private void aksiCari() {
        String keyword = txtCari.getText().trim();
        if (keyword.isEmpty()) {
            loadTabelPegawai(controller.tampilSemua());
        } else {
            loadTabelPegawai(controller.cari(keyword));
        }
    }

    private void pilihBarisTabel() {
        int row = tblPegawai.getSelectedRow();
        if (row < 0 || row >= currentList.size()) return;

        Pegawai p = currentList.get(row);
        selectedId = p.getId();
        txtNip.setText(p.getNip());
        txtNama.setText(p.getNama());
        cmbJenisKelamin.setSelectedItem(p.getJenisKelamin());
        cmbAgama.setSelectedItem(new Agama(p.getIdAgama(), p.getNamaAgama()));
        txtEmail.setText(p.getEmail() != null ? p.getEmail() : "");
        txtNoHp.setText(p.getNoHp() != null ? p.getNoHp() : "");
        txtGajiPokok.setText(String.format("%.0f", p.getGajiPokok()));
        cmbStatus.setSelectedItem(p.getStatusPegawai());

        btnSimpan.setEnabled(false);
        btnUbah.setEnabled(true);
        btnHapus.setEnabled(true);
    }

    private void resetForm() {
        selectedId = -1;
        txtNip.setText("");
        txtNama.setText("");
        cmbJenisKelamin.setSelectedIndex(0);
        if (cmbAgama.getItemCount() > 0) cmbAgama.setSelectedIndex(0);
        txtEmail.setText("");
        txtNoHp.setText("");
        txtGajiPokok.setText("0");
        cmbStatus.setSelectedIndex(0);
        tblPegawai.clearSelection();

        btnSimpan.setEnabled(true);
        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);
    }

    // Method bantu untuk tes jalan mandiri (Klik kanan -> Run File)
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Test FormPegawai");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            JDesktopPane desktop = new JDesktopPane();
            FormPegawai form = new FormPegawai();
            desktop.add(form);
            form.setVisible(true);
            frame.setContentPane(desktop);
            frame.setSize(1020, 680);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }



 

 
  
  
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 394, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 274, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}