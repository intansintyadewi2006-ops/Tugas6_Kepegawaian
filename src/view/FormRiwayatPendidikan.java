package view;

import controller.RiwayatPendidikanController;
import interfaces.RiwayatPendidikanInterface;
import java.awt.BorderLayout;
import java.awt.Component;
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
import model.JenjangPendidikan;
import model.Pegawai;
import model.RiwayatPendidikan;

public class FormRiwayatPendidikan extends JInternalFrame {

    private final RiwayatPendidikanInterface controller = new RiwayatPendidikanController();
    private List<RiwayatPendidikan> currentList = new ArrayList<>();
    private int selectedId = -1;
    private boolean isLoadingCombo = false;

    private JComboBox<Pegawai> cmbPegawai;
    private JComboBox<JenjangPendidikan> cmbJenjang;
    private JTextField txtInstitusi;
    private JTextField txtJurusan;
    private JTextField txtTahunMasuk;
    private JTextField txtTahunLulus;
    private JTextField txtCari;

    private JButton btnSimpan;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnReset;
    private JButton btnRefreshPegawai;
    private JButton btnCari;
    private JButton btnFilterPegawai;

    private JTable tblRiwayat;
    private DefaultTableModel tableModel;

    public FormRiwayatPendidikan() {
        super("Pengelolaan Riwayat Pendidikan", true, true, true, true);
        initUI();
        loadComboPegawai();
        loadComboJenjang();
        muatTabelPegawaiTerpilih();
        resetInputForm();
        setSize(950, 600);
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel Form Input
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Riwayat Pendidikan Pegawai"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        cmbPegawai = new JComboBox<>();
        cmbJenjang = new JComboBox<>();
        txtInstitusi = new JTextField(22);
        txtJurusan = new JTextField(22);
        txtTahunMasuk = new JTextField(12);
        txtTahunLulus = new JTextField(12);

        // Kolom Kiri
        addField(formPanel, gbc, 0, 0, "Pegawai *:", cmbPegawai);
        addField(formPanel, gbc, 0, 1, "Jenjang Pendidikan *:", cmbJenjang);
        addField(formPanel, gbc, 0, 2, "Nama Institusi *:", txtInstitusi);

        // Kolom Kanan
        addField(formPanel, gbc, 2, 0, "Jurusan / Prodi:", txtJurusan);
        addField(formPanel, gbc, 2, 1, "Tahun Masuk:", txtTahunMasuk);
        addField(formPanel, gbc, 2, 2, "Tahun Lulus:", txtTahunLulus);

        // Panel Tombol Aksi
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        btnSimpan = new JButton("Simpan");
        btnUbah = new JButton("Ubah");
        btnHapus = new JButton("Hapus");
        btnReset = new JButton("Reset");
        btnRefreshPegawai = new JButton("Refresh Daftar Pegawai");

        btnPanel.add(btnSimpan);
        btnPanel.add(btnUbah);
        btnPanel.add(btnHapus);
        btnPanel.add(btnReset);
        btnPanel.add(btnRefreshPegawai);

        JPanel topContainer = new JPanel(new BorderLayout(5, 5));
        topContainer.add(formPanel, BorderLayout.CENTER);
        topContainer.add(btnPanel, BorderLayout.SOUTH);

        // Panel Pencarian & Tabel
        JPanel tableContainer = new JPanel(new BorderLayout(5, 5));
        tableContainer.setBorder(BorderFactory.createTitledBorder("Daftar Riwayat Pendidikan"));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        searchPanel.add(new JLabel("Cari (NIP / Nama Pegawai / Institusi):"));
        txtCari = new JTextField(25);
        btnCari = new JButton("Cari");
        btnFilterPegawai = new JButton("Tampilkan Milik Pegawai Terpilih");
        searchPanel.add(txtCari);
        searchPanel.add(btnCari);
        searchPanel.add(btnFilterPegawai);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "NIP", "Nama Pegawai", "Jenjang", "Nama Institusi", "Jurusan", "Tahun Masuk", "Tahun Lulus"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblRiwayat = new JTable(tableModel);
        tblRiwayat.setRowHeight(24);
        JScrollPane scrollPane = new JScrollPane(tblRiwayat);
        scrollPane.setPreferredSize(new Dimension(900, 270));

        tableContainer.add(searchPanel, BorderLayout.NORTH);
        tableContainer.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(topContainer, BorderLayout.NORTH);
        mainPanel.add(tableContainer, BorderLayout.CENTER);
        add(mainPanel, BorderLayout.CENTER);

        // Event Listeners
        cmbPegawai.addActionListener(e -> {
            if (!isLoadingCombo) {
                resetInputForm();
                muatTabelPegawaiTerpilih();
            }
        });

        btnSimpan.addActionListener(e -> aksiSimpan());
        btnUbah.addActionListener(e -> aksiUbah());
        btnHapus.addActionListener(e -> aksiHapus());
        btnReset.addActionListener(e -> resetInputForm());
        btnRefreshPegawai.addActionListener(e -> {
            loadComboPegawai();
            muatTabelPegawaiTerpilih();
        });
        btnCari.addActionListener(e -> aksiCari());
        txtCari.addActionListener(e -> aksiCari());
        btnFilterPegawai.addActionListener(e -> {
            txtCari.setText("");
            muatTabelPegawaiTerpilih();
        });

        tblRiwayat.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                pilihBarisTabel();
            }
        });
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int col, int row, String label, Component comp) {
        gbc.gridx = col;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = col + 1;
        gbc.weightx = 1.0;
        panel.add(comp, gbc);
    }

    private void loadComboPegawai() {
        isLoadingCombo = true;
        cmbPegawai.removeAllItems();
        Pegawai placeholder = new Pegawai();
        placeholder.setId(0);
        placeholder.setNip("-- Pilih");
        placeholder.setNama("Pegawai --");
        cmbPegawai.addItem(placeholder);

        for (Pegawai p : controller.loadPegawai()) {
            cmbPegawai.addItem(p);
        }
        isLoadingCombo = false;
    }

    private void loadComboJenjang() {
        cmbJenjang.removeAllItems();
        cmbJenjang.addItem(new JenjangPendidikan(0, "-- Pilih Jenjang --", 0));
        for (JenjangPendidikan jp : controller.loadJenjang()) {
            cmbJenjang.addItem(jp);
        }
    }

    private void muatTabelPegawaiTerpilih() {
        Pegawai p = (Pegawai) cmbPegawai.getSelectedItem();
        if (p == null || p.getId() == 0) {
            loadTabelRiwayat(new ArrayList<>());
        } else {
            loadTabelRiwayat(controller.tampilByPegawai(p.getId()));
        }
    }

    private void loadTabelRiwayat(List<RiwayatPendidikan> list) {
        currentList = list;
        tableModel.setRowCount(0);
        for (RiwayatPendidikan r : list) {
            tableModel.addRow(new Object[]{
                r.getId(),
                r.getNipPegawai(),
                r.getNamaPegawai(),
                r.getNamaJenjang(),
                r.getNamaInstitusi(),
                r.getJurusan(),
                r.getTahunMasuk() != null ? r.getTahunMasuk() : "-",
                r.getTahunLulus() != null ? r.getTahunLulus() : "-"
            });
        }
    }

    private RiwayatPendidikan validasiDanAmbilInput(boolean isEdit) {
        Pegawai pegawai = (Pegawai) cmbPegawai.getSelectedItem();
        JenjangPendidikan jenjang = (JenjangPendidikan) cmbJenjang.getSelectedItem();
        String institusi = txtInstitusi.getText().trim();
        String jurusan = txtJurusan.getText().trim();
        String tahunMasukStr = txtTahunMasuk.getText().trim();
        String tahunLulusStr = txtTahunLulus.getText().trim();

        if (pegawai == null || pegawai.getId() == 0
                || jenjang == null || jenjang.getId() == 0
                || institusi.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Field bertanda (*) wajib diisi: Pegawai, Jenjang Pendidikan, dan Nama Institusi!",
                    "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        if (institusi.length() > 150) {
            JOptionPane.showMessageDialog(this,
                    "Nama institusi maksimal 150 karakter!",
                    "Validasi Institusi", JOptionPane.WARNING_MESSAGE);
            txtInstitusi.requestFocus();
            return null;
        }

        if (jurusan.length() > 100) {
            JOptionPane.showMessageDialog(this,
                    "Jurusan / Prodi maksimal 100 karakter!",
                    "Validasi Jurusan", JOptionPane.WARNING_MESSAGE);
            txtJurusan.requestFocus();
            return null;
        }

        Integer tahunMasuk = null;
        Integer tahunLulus = null;

        if (!tahunMasukStr.isEmpty()) {
            try {
                tahunMasuk = Integer.parseInt(tahunMasukStr);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Tahun masuk harus berupa angka!",
                        "Validasi Tahun", JOptionPane.WARNING_MESSAGE);
                txtTahunMasuk.requestFocus();
                return null;
            }
        }

        if (!tahunLulusStr.isEmpty()) {
            try {
                tahunLulus = Integer.parseInt(tahunLulusStr);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Tahun lulus harus berupa angka!",
                        "Validasi Tahun", JOptionPane.WARNING_MESSAGE);
                txtTahunLulus.requestFocus();
                return null;
            }
        }

        if (tahunMasuk != null && (tahunMasuk < 1901 || tahunMasuk > 2155)) {
            JOptionPane.showMessageDialog(this,
                    "Tahun masuk harus berada di antara 1901 sampai 2155!",
                    "Validasi Tahun", JOptionPane.WARNING_MESSAGE);
            txtTahunMasuk.requestFocus();
            return null;
        }

        if (tahunLulus != null && (tahunLulus < 1901 || tahunLulus > 2155)) {
            JOptionPane.showMessageDialog(this,
                    "Tahun lulus harus berada di antara 1901 sampai 2155!",
                    "Validasi Tahun", JOptionPane.WARNING_MESSAGE);
            txtTahunLulus.requestFocus();
            return null;
        }

        if (tahunMasuk != null && tahunLulus != null && tahunLulus < tahunMasuk) {
            JOptionPane.showMessageDialog(this,
                    "Tahun lulus tidak boleh lebih awal dari tahun masuk (tahun_lulus >= tahun_masuk)!",
                    "Validasi Tahun", JOptionPane.WARNING_MESSAGE);
            txtTahunLulus.requestFocus();
            return null;
        }

        RiwayatPendidikan r = new RiwayatPendidikan();
        if (isEdit) {
            r.setId(selectedId);
        }
        r.setIdPegawai(pegawai.getId());
        r.setIdJenjang(jenjang.getId());
        r.setNamaInstitusi(institusi);
        r.setJurusan(jurusan);
        r.setTahunMasuk(tahunMasuk);
        r.setTahunLulus(tahunLulus);
        return r;
    }

    private void aksiSimpan() {
        RiwayatPendidikan r = validasiDanAmbilInput(false);
        if (r == null) return;

        if (controller.tambah(r)) {
            JOptionPane.showMessageDialog(this, "Riwayat pendidikan berhasil disimpan!",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            muatTabelPegawaiTerpilih();
            resetInputForm();
        }
    }

    private void aksiUbah() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data riwayat pendidikan pada tabel terlebih dahulu!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        RiwayatPendidikan r = validasiDanAmbilInput(true);
        if (r == null) return;

        if (controller.ubah(r)) {
            JOptionPane.showMessageDialog(this, "Riwayat pendidikan berhasil diubah!",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            muatTabelPegawaiTerpilih();
            resetInputForm();
        }
    }

    private void aksiHapus() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data riwayat pendidikan yang akan dihapus terlebih dahulu!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus riwayat pendidikan ini?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            if (controller.hapus(selectedId)) {
                JOptionPane.showMessageDialog(this, "Riwayat pendidikan berhasil dihapus!",
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
                muatTabelPegawaiTerpilih();
                resetInputForm();
            }
        }
    }

    private void aksiCari() {
        String keyword = txtCari.getText().trim();
        if (keyword.isEmpty()) {
            muatTabelPegawaiTerpilih();
        } else {
            loadTabelRiwayat(controller.cari(keyword));
        }
    }

    private void pilihBarisTabel() {
        int row = tblRiwayat.getSelectedRow();
        if (row < 0 || row >= currentList.size()) return;

        RiwayatPendidikan r = currentList.get(row);
        selectedId = r.getId();

        isLoadingCombo = true;
        Pegawai targetPegawai = new Pegawai();
        targetPegawai.setId(r.getIdPegawai());
        cmbPegawai.setSelectedItem(targetPegawai);
        isLoadingCombo = false;

        cmbJenjang.setSelectedItem(new JenjangPendidikan(r.getIdJenjang(), r.getNamaJenjang(), 0));
        txtInstitusi.setText(r.getNamaInstitusi() != null ? r.getNamaInstitusi() : "");
        txtJurusan.setText(r.getJurusan() != null ? r.getJurusan() : "");
        txtTahunMasuk.setText(r.getTahunMasuk() != null ? String.valueOf(r.getTahunMasuk()) : "");
        txtTahunLulus.setText(r.getTahunLulus() != null ? String.valueOf(r.getTahunLulus()) : "");

        btnSimpan.setEnabled(false);
        btnUbah.setEnabled(true);
        btnHapus.setEnabled(true);
    }

    private void resetInputForm() {
        selectedId = -1;
        if (cmbJenjang.getItemCount() > 0) cmbJenjang.setSelectedIndex(0);
        txtInstitusi.setText("");
        txtJurusan.setText("");
        txtTahunMasuk.setText("");
        txtTahunLulus.setText("");
        tblRiwayat.clearSelection();

        btnSimpan.setEnabled(true);
        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);
    }

    // Method bantu untuk tes jalan mandiri (Klik kanan -> Run File)
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Test FormRiwayatPendidikan");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            JDesktopPane desktop = new JDesktopPane();
            FormRiwayatPendidikan form = new FormRiwayatPendidikan();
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
