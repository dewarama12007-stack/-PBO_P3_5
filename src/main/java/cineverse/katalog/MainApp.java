package cineverse.katalog;

import cineverse.katalog.config.DatabaseConfig;
import cineverse.katalog.config.DatabaseSeeder;
import cineverse.katalog.view.DatabaseSettingDialog;
import cineverse.katalog.view.MainFrame;
import cineverse.katalog.view.ModernUI;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class MainApp {

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        ModernUI.applyGlobalDarkTheme();

        SwingUtilities.invokeLater(() -> {
            if (!ensureDatabaseReady()) {
                System.exit(0);
                return;
            }
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }

    private static boolean ensureDatabaseReady() {
        while (true) {
            try {
                DatabaseSeeder.initializeDatabase();
                return true;
            } catch (SQLException ex) {
                boolean isTableEngineCorrupt = isInnoDbEngineMissing(ex);
                boolean isConnectionError = isConnectionFailure(ex);

                if (isTableEngineCorrupt) {
                    Object[] options = {
                        "Bangun Ulang Database",
                        "Pengaturan Koneksi Database",
                        "Keluar"
                    };
                    String pesan = """
                        Server MySQL aktif, tetapi tabel pada database (%s) rusak di engine InnoDB.
                        Hal ini biasanya terjadi setelah restart/sleep mendadak saat XAMPP aktif.
                        
                        Klik 'Bangun Ulang Database' untuk menghapus tabel yang rusak dan
                        membuat ulang skema serta data bawaan katalog secara otomatis.
                        
                        Detail: %s
                        """.formatted(DatabaseConfig.getConnectionSummary(), ex.getMessage());

                    int choice = JOptionPane.showOptionDialog(
                            null,
                            pesan,
                            "Tabel Database Perlu Dibangun Ulang",
                            JOptionPane.YES_NO_CANCEL_OPTION,
                            JOptionPane.WARNING_MESSAGE,
                            null,
                            options,
                            options[0]
                    );

                    if (choice == 0) {
                        try {
                            DatabaseSeeder.rebuildDatabase();
                            return true;
                        } catch (SQLException rebuildEx) {
                            JOptionPane.showMessageDialog(
                                    null,
                                    "Gagal membangun ulang database:\n" + rebuildEx.getMessage(),
                                    "Gagal Membangun Ulang",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        }
                    } else if (choice == 1) {
                        DatabaseSettingDialog settingDialog = new DatabaseSettingDialog(null);
                        settingDialog.setVisible(true);
                        if (settingDialog.isConnectedSuccess()) {
                            return true;
                        }
                    } else {
                        return false;
                    }
                    continue;
                }

                Object[] options = {
                    "Coba Hubungkan Ulang",
                    "Pengaturan Koneksi Database",
                    "Keluar"
                };
                String judulDialog = isConnectionError
                        ? "Koneksi Database Diperlukan"
                        : "Kesalahan Database";
                String pesan = isConnectionError
                        ? """
                            Belum dapat terhubung ke server database (%s).
                            
                            Pastikan layanan MySQL sedang berjalan:
                            1. Buka XAMPP Control Panel (atau layanan MySQL Anda).
                            2. Pastikan modul MySQL sudah aktif (Start).
                            3. Klik 'Coba Hubungkan Ulang' di bawah ini.
                            
                            Detail: %s
                            """.formatted(DatabaseConfig.getConnectionSummary(), ex.getMessage())
                        : """
                            Server database merespons, tetapi inisialisasi (%s) gagal.
                            Periksa username, password, atau hak akses MySQL Anda.
                            
                            Detail: %s
                            """.formatted(DatabaseConfig.getConnectionSummary(), ex.getMessage());

                int choice = JOptionPane.showOptionDialog(
                        null,
                        pesan,
                        judulDialog,
                        JOptionPane.YES_NO_CANCEL_OPTION,
                        JOptionPane.WARNING_MESSAGE,
                        null,
                        options,
                        options[0]
                );

                if (choice == 1) {
                    DatabaseSettingDialog settingDialog = new DatabaseSettingDialog(null);
                    settingDialog.setVisible(true);
                    if (settingDialog.isConnectedSuccess()) {
                        return true;
                    }
                } else if (choice != 0) {
                    return false;
                }
            }
        }
    }

    private static boolean isInnoDbEngineMissing(SQLException ex) {
        if (ex.getErrorCode() == 1932 || ex.getErrorCode() == 1813) {
            return true;
        }
        String msg = ex.getMessage();
        if (msg == null) {
            return false;
        }
        String lower = msg.toLowerCase();
        return lower.contains("doesn't exist in engine")
                || lower.contains("tablespace already exists")
                || lower.contains("tablespace for table");
    }

    private static boolean isConnectionFailure(SQLException ex) {
        String state = ex.getSQLState();
        if (state != null && state.startsWith("08")) {
            return true;
        }
        String msg = ex.getMessage();
        if (msg == null) {
            return false;
        }
        String lower = msg.toLowerCase();
        return lower.contains("communications link failure")
                || lower.contains("connection refused")
                || lower.contains("connect timed out");
    }
}
