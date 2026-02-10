import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PostDIAO {

    private final Connection connection;

    public PostDIAO(Connection connection) throws SQLException {
        this.connection = connection;
        createTableIfNotExists();
    }

    private void createTableIfNotExists() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS post (" +
                "id INTEGER PRIMARY KEY," +
                "etat TEXT NOT NULL," +
                "etudiant_id INTEGER," +
                "FOREIGN KEY(etudiant_id) REFERENCES etudiant(id)" +
                ")";
        try (Statement st = connection.createStatement()) {
            st.execute(sql);
        }
    }

    public void initialiserPostsSiVide(int nombrePosts) throws SQLException {
        String countSql = "SELECT COUNT(*) FROM post";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(countSql)) {
            int count = rs.next() ? rs.getInt(1) : 0;
            if (count == 0) {
                String insertSql = "INSERT INTO post(id, etat, etudiant_id) VALUES(?, 'Disponible', NULL)";
                try (PreparedStatement ps = connection.prepareStatement(insertSql)) {
                    for (int i = 1; i <= nombrePosts; i++) {
                        ps.setInt(1, i);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
            }
        }
    }

    public List<Object[]> listerPostsAvecEtudiant() throws SQLException {
        String sql = "SELECT p.id, p.etat, e.prenom || ' ' || e.nom AS etudiant " +
                "FROM post p " +
                "LEFT JOIN etudiant e ON p.etudiant_id = e.id " +
                "ORDER BY p.id";
        List<Object[]> rows = new ArrayList<>();
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Object[] row = new Object[]{
                        rs.getInt("id"),
                        rs.getString("etat"),
                        rs.getString("etudiant")
                };
                rows.add(row);
            }
        }
        return rows;
    }

    public void reserverPost(int postId, int etudiantId) throws SQLException {
        String sql = "UPDATE post SET etat = 'Occupé', etudiant_id = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, etudiantId);
            ps.setInt(2, postId);
            ps.executeUpdate();
        }
    }

    public void libererPost(int postId) throws SQLException {
        String sql = "UPDATE post SET etat = 'Disponible', etudiant_id = NULL WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, postId);
            ps.executeUpdate();
        }
    }

    /**
     * Supprime définitivement un poste par son identifiant.
     */
    public void supprimerPost(int postId) throws SQLException {
        String sql = "DELETE FROM post WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, postId);
            ps.executeUpdate();
        }
    }

    /**
     * Ajoute un nouveau post (état Disponible, id = max+1).
     */
    public void ajouterPost() throws SQLException {
        String sql = "INSERT INTO post(id, etat, etudiant_id) SELECT COALESCE((SELECT MAX(id) FROM post), 0) + 1, 'Disponible', NULL";
        try (Statement st = connection.createStatement()) {
            st.executeUpdate(sql);
        }
    }

    /**
     * Retourne la liste des IDs des postes dont l'état est "Disponible".
     */
    public List<Integer> listerPostsDisponibles() throws SQLException {
        String sql = "SELECT id FROM post WHERE etat = 'Disponible' ORDER BY id";
        List<Integer> ids = new ArrayList<>();
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                ids.add(rs.getInt("id"));
            }
        }
        return ids;
    }
}
