import javax.swing.*;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            DBconnect db = new DBconnect();
            try {
                db.connect();
                Ui ui = new Ui(db.getConnection());
                ui.setVisible(true);
            } catch (SQLException e) {
                e.printStackTrace();
                String msg = "Erreur de connexion : " + e.getMessage() + "\n\n"
                    + "Assurez-vous d'avoir ajouté sqlite-jdbc-X.X.X.jar au classpath\n"
                    + "(IntelliJ : File → Project Structure → Libraries → + → sélectionnez le .jar dans lib/)";
                JOptionPane.showMessageDialog(null, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

    }
}
