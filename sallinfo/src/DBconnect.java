import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBconnect {

    private Connection conn;

    /**
     * Ouvre une connexion vers la base SQLite si elle n'est pas déjà ouverte.
     * @throws SQLException si la connexion échoue (vérifiez que sqlite-jdbc est dans le classpath)
     */
    public void connect() throws SQLException {
        if (conn != null) {
            return;
        }
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                "Pilote SQLite introuvable. Ajoutez le fichier sqlite-jdbc-X.X.X.jar au classpath du projet (dossier lib).",
                e
            );
        }
        conn = DriverManager.getConnection("jdbc:sqlite:db.db");
        System.out.println("Connected!");
    }

    /**
     * Retourne la connexion courante.
     */
    public Connection getConnection() {
        return conn;
    }
}

