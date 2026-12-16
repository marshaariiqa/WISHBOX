import exception.StorageException;
import service.AuthService;
import storage.CsvAccountRepository;
import view.LoginFrame;

import javax.swing.*;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {}

            try {
                Path dataFolder = Paths.get("data");
                AuthService authService = new AuthService(new CsvAccountRepository(dataFolder));
                new LoginFrame(authService, dataFolder).setVisible(true);
            } catch (StorageException ex) {
                JOptionPane.showMessageDialog(null,
                        "Gagal membuka penyimpanan data: " + ex.getMessage(),
                        "WISHBOX Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
