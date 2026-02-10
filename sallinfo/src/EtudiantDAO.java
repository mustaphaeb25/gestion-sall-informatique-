import java.sql.*;
import java.util.Optional;

public class EtudiantDAO {

    private final Connection connection;

    public EtudiantDAO(Connection connection) throws SQLException {
        this.connection = connection;
        createTableIfNotExists();
    }

    private void createTableIfNotExists() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS etudiant (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "nom TEXT NOT NULL," +
                "prenom TEXT NOT NULL" +
                ")";
        try (Statement st = connection.createStatement()) {
            st.execute(sql);
        }
    }

    public Etudeuant insert(Etudeuant e) throws SQLException {
        String sql = "INSERT INTO etudiant(nom, prenom) VALUES(?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getNom());
            ps.setString(2, e.getPrenom());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    e.setId(rs.getInt(1));
                }
            }
        }
        return e;
    }

    public Optional<Etudeuant> findById(int id) throws SQLException {
        String sql = "SELECT id, nom, prenom FROM etudiant WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Etudeuant(
                            rs.getInt("id"),
                            rs.getString("nom"),
                            rs.getString("prenom")
                    ));
                }
            }
        }
        return Optional.empty();
    }
}
