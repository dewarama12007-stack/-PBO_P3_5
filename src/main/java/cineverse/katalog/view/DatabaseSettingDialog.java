package cineverse.katalog.view;

import cineverse.katalog.config.DatabaseConfig;
import cineverse.katalog.config.DatabaseSeeder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

@SuppressWarnings("serial")
public final class DatabaseSettingDialog extends JDialog {

    private final JTextField txtHost = ModernUI.createTextField(18);
    private final JTextField txtPort = ModernUI.createTextField(8);
    private final JTextField txtDbName = ModernUI.createTextField(18);
    private final JTextField txtUser = ModernUI.createTextField(18);
    private final JPasswordField txtPass = ModernUI.createPasswordField(18);
    private boolean connectedSuccess = false;

    public DatabaseSettingDialog(Frame owner) {
        super(owner, "Pengaturan Koneksi Database", true);
        setSize(500, 390);
        setLocationRelativeTo(owner);

        ModernUI.CinematicRootPanel root = new ModernUI.CinematicRootPanel();
        root.setLayout(new BorderLayout());
        setContentPane(root);

        txtHost.setText(DatabaseConfig.getHost());
        txtPort.setText(DatabaseConfig.getPort());
        txtDbName.setText(DatabaseConfig.getDatabaseName());
        txtUser.setText(DatabaseConfig.getUsername());
        txtPass.setText(DatabaseConfig.getPassword());

        JPanel header = new JPanel(new BorderLayout(0, 3));
        header.setOpaque(true);
        header.setBackground(new Color(14, 19, 42));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ModernUI.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(14, 20, 14, 20)
        ));
        JLabel title = new JLabel("Pengaturan Koneksi Database");
        title.setFont(ModernUI.FONT_SUBTITLE);
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Sesuaikan host, port, nama database, dan akun MySQL Anda.");
        subtitle.setFont(ModernUI.FONT_SMALL);
        subtitle.setForeground(ModernUI.TEXT_MUTED);
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        root.add(header, BorderLayout.NORTH);

        JPanel form = ModernUI.createCardPanel();
        form.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Host Server:", txtHost);
        addRow(form, gbc, 1, "Port MySQL:", txtPort);
        addRow(form, gbc, 2, "Nama Database:", txtDbName);
        addRow(form, gbc, 3, "Username:", txtUser);
        addRow(form, gbc, 4, "Password:", txtPass);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setOpaque(false);
        centerWrap.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        centerWrap.add(form, BorderLayout.CENTER);
        root.add(centerWrap, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setOpaque(true);
        footer.setBackground(new Color(14, 19, 42));
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, ModernUI.BORDER_LIGHT));

        JButton btnCancel = ModernUI.createOutlineButton("Batal");
        JButton btnSaveConnect = ModernUI.createSuccessButton("Simpan & Hubungkan");

        btnCancel.addActionListener(e -> dispose());
        btnSaveConnect.addActionListener(e -> simpanDanUjiKoneksi());

        footer.add(btnCancel);
        footer.add(btnSaveConnect);
        root.add(footer, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnSaveConnect);
        ModernUI.installEscapeToClose(this);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.32;
        panel.add(ModernUI.createFieldLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.68;
        panel.add(comp, gbc);
    }

    private void simpanDanUjiKoneksi() {
        String newHost = txtHost.getText().trim();
        String newPort = txtPort.getText().trim();
        String newDbName = txtDbName.getText().trim();
        String newUser = txtUser.getText().trim();
        String newPass = new String(txtPass.getPassword());

        if (newHost.isEmpty()) {
            ModernUI.focusInvalidField(txtHost);
            JOptionPane.showMessageDialog(this, "Host server tidak boleh kosong.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int portNum = Integer.parseInt(newPort);
            if (portNum < 1 || portNum > 65535) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            ModernUI.focusInvalidField(txtPort);
            JOptionPane.showMessageDialog(this, "Port harus berupa angka antara 1 hingga 65535 (default: 3306).", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (newDbName.isEmpty() || !newDbName.matches("[a-zA-Z0-9_]+")) {
            ModernUI.focusInvalidField(txtDbName);
            JOptionPane.showMessageDialog(this, "Nama database hanya boleh berisi huruf, angka, dan garis bawah (_).", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (newUser.isEmpty()) {
            ModernUI.focusInvalidField(txtUser);
            JOptionPane.showMessageDialog(this, "Username database tidak boleh kosong.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String oldHost = DatabaseConfig.getHost();
        String oldPort = DatabaseConfig.getPort();
        String oldDbName = DatabaseConfig.getDatabaseName();
        String oldUser = DatabaseConfig.getUsername();
        String oldPass = DatabaseConfig.getPassword();
        boolean oldHealthy = DatabaseConfig.isConnectionHealthy();
        String oldErr = DatabaseConfig.getLastErrorMessage();

        DatabaseConfig.applyRuntimeProperties(newHost, newPort, newDbName, newUser, newPass);
        try {
            DatabaseSeeder.initializeDatabase();
            DatabaseConfig.persistCurrentProperties();
            connectedSuccess = true;
            JOptionPane.showMessageDialog(
                    this,
                    "Berhasil terhubung ke " + DatabaseConfig.getConnectionSummary()
                    + "\nData katalog film dan anime siap digunakan.",
                    "Koneksi Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );
            dispose();
        } catch (SQLException ex) {
            DatabaseConfig.applyRuntimeProperties(oldHost, oldPort, oldDbName, oldUser, oldPass);
            if (oldHealthy) {
                DatabaseConfig.markHealthy();
            } else {
                DatabaseConfig.markUnhealthy(oldErr);
            }
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menghubungi server database:\n" + ex.getMessage()
                    + "\n\nPengaturan sebelumnya tetap dipertahankan. Pastikan layanan MySQL sudah aktif.",
                    "Koneksi Gagal",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public boolean isConnectedSuccess() {
        return connectedSuccess;
    }
}
