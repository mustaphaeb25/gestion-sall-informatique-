import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class Ui extends JFrame {

    private static final Color BG_MAIN = new Color(245, 247, 250);
    private static final Color CARD_BG = Color.WHITE;
    // Bleu plus clair pour un bouton plus lisible
    private static final Color ACCENT = new Color(100, 181, 246);
    private static final Color TEXT_PRIMARY = new Color(33, 33, 33);
    private static final Color TEXT_SECONDARY = new Color(97, 97, 97);
    private static final Color TABLE_HEADER_BG = new Color(250, 250, 252);
    private static final int PADDING = 24;

    private final PostDIAO postDAO;
    private final EtudiantDAO etudiantDAO;

    private final JComboBox<Integer> comboPosts;
    private final JTextField inpPrenom;
    private final JTextField inpNom;
    private final DefaultTableModel tableModel;

    public Ui(Connection connection) throws SQLException {

        this.postDAO = new PostDIAO(connection);
        this.etudiantDAO = new EtudiantDAO(connection);
        this.postDAO.initialiserPostsSiVide(10);

        setTitle("Salle informatique — Gestion des postes");
        setResizable(true);
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_MAIN);

        Font fontLabel = new Font("Segoe UI", Font.PLAIN, 13);
        Font fontInput = new Font("Segoe UI", Font.PLAIN, 14);
        Font fontTitle = new Font("Segoe UI", Font.BOLD, 18);
        Font fontBtn = new Font("Segoe UI", Font.PLAIN, 13);

        JPanel root = new JPanel(new BorderLayout(0, PADDING));
        root.setBackground(BG_MAIN);
        root.setBorder(new EmptyBorder(PADDING, PADDING, PADDING, PADDING));

        // En-tête
        JLabel title = new JLabel("Gestion de la salle informatique");
        title.setFont(fontTitle);
        title.setForeground(TEXT_PRIMARY);
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.setBackground(BG_MAIN);
        header.add(title);
        root.add(header, BorderLayout.NORTH);

        // Carte formulaire
        JPanel formCard = createCard();
        formCard.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 18));
        formCard.setMinimumSize(new Dimension(600, 90));

        JLabel lblPoste = new JLabel("N° poste");
        lblPoste.setFont(fontLabel);
        lblPoste.setForeground(TEXT_SECONDARY);
        lblPoste.setPreferredSize(new Dimension(70, 22));
        comboPosts = new JComboBox<>();
        comboPosts.setFont(fontInput);
        comboPosts.setPreferredSize(new Dimension(100, 36));
        comboPosts.setBackground(CARD_BG);
        formCard.add(lblPoste);
        formCard.add(comboPosts);

        formCard.add(Box.createHorizontalStrut(24));

        JLabel lblPrenom = new JLabel("Prénom");
        lblPrenom.setFont(fontLabel);
        lblPrenom.setForeground(TEXT_SECONDARY);
        lblPrenom.setPreferredSize(new Dimension(60, 22));
        inpPrenom = new JTextField(12);
        inpPrenom.setFont(fontInput);
        inpPrenom.setPreferredSize(new Dimension(140, 36));
        formCard.add(lblPrenom);
        formCard.add(inpPrenom);

        JLabel lblNom = new JLabel("Nom");
        lblNom.setFont(fontLabel);
        lblNom.setForeground(TEXT_SECONDARY);
        lblNom.setPreferredSize(new Dimension(40, 22));
        inpNom = new JTextField(12);
        inpNom.setFont(fontInput);
        inpNom.setPreferredSize(new Dimension(140, 36));
        formCard.add(lblNom);
        formCard.add(inpNom);

        JButton ajouter = styleButton("Ajouter", fontBtn, ACCENT);
        formCard.add(ajouter);

        root.add(formCard, BorderLayout.NORTH);

        // Tableau
        String[] colonnes = {"N° poste", "État", "Étudiant"};
        tableModel = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        JTable table = new JTable(tableModel);
        table.setFont(fontInput);
        table.setRowHeight(40);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(232, 240, 254));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setBackground(CARD_BG);

        JTableHeader th = table.getTableHeader();
        th.setFont(new Font("Segoe UI", Font.BOLD, 12));
        th.setBackground(TABLE_HEADER_BG);
        th.setForeground(TEXT_SECONDARY);
        th.setPreferredSize(new Dimension(th.getPreferredSize().width, 44));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(CARD_BG);

        JPanel tableCard = createCard();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(scrollPane, BorderLayout.CENTER);

        root.add(tableCard, BorderLayout.CENTER);

        // Boutons d'action
        JPanel actionsCard = createCard();
        actionsCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 12));

        JButton btn_reserver = styleButton("Réserver PC", fontBtn, new Color(46, 125, 50));
        JButton btn_liberer = styleButton("Libérer PC", fontBtn, new Color(198, 40, 40));
        JButton btn_ajoutPost = styleButton("Ajouter un post", fontBtn, ACCENT);
        JButton btn_supprimerPost = styleButton("Supprimer post", fontBtn, new Color(211, 47, 47));

        actionsCard.add(btn_reserver);
        actionsCard.add(btn_liberer);
        actionsCard.add(btn_ajoutPost);
        actionsCard.add(btn_supprimerPost);

        root.add(actionsCard, BorderLayout.SOUTH);

        add(root);

        ajouter.addActionListener(e -> ajouterEtudiantEtReserver());
        btn_reserver.addActionListener(e -> reserverPcSelectionne());
        btn_ajoutPost.addActionListener(e -> ajouterPost());
        btn_liberer.addActionListener(e -> libererPcLigneTableau(table));
        btn_supprimerPost.addActionListener(e -> supprimerPostLigneTableau(table));

        remplirComboPosts();
        rafraichirAffichage();

        setVisible(true);
    }

    private JPanel createCard() {
        JPanel p = new JPanel();
        p.setBackground(CARD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 235), 1),
                new EmptyBorder(20, 24, 24, 24)
        ));
        return p;
    }

    private JButton styleButton(String text, Font font, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(font);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setPreferredSize(new Dimension(140, 38));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void ajouterPost() {
        try {
            postDAO.ajouterPost();
            rafraichirAffichage();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur lors de l'ajout du post : " + ex.getMessage());
        }
    }

    private void remplirComboPosts() {
        comboPosts.removeAllItems();
        try {
            for (Integer id : postDAO.listerPostsDisponibles()) {
                comboPosts.addItem(id);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur lors du chargement des postes : " + ex.getMessage());
        }
    }

    private void rafraichirAffichage() {
        try {
            List<Object[]> rows = postDAO.listerPostsAvecEtudiant();
            tableModel.setRowCount(0);
            for (Object[] row : rows) {
                tableModel.addRow(row);
            }
            remplirComboPosts();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur lors du rafraîchissement : " + ex.getMessage());
        }
    }

    private void ajouterEtudiantEtReserver() {
        Integer postId = (Integer) comboPosts.getSelectedItem();
        if (postId == null) {
            JOptionPane.showMessageDialog(this, "Veuillez choisir un poste.");
            return;
        }

        String nom = inpNom.getText().trim();
        String prenom = inpPrenom.getText().trim();
        if (nom.isEmpty() || prenom.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez saisir le nom et le prénom.");
            return;
        }

        try {
            Etudeuant etu = new Etudeuant(nom, prenom);
            etu = etudiantDAO.insert(etu);
            postDAO.reserverPost(postId, etu.getId());
            rafraichirAffichage();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur lors de l'ajout/réservation : " + ex.getMessage());
        }
    }

    private void reserverPcSelectionne() {
        Integer postId = (Integer) comboPosts.getSelectedItem();
        if (postId == null) {
            JOptionPane.showMessageDialog(this, "Veuillez choisir un poste.");
            return;
        }

        String nom = inpNom.getText().trim();
        String prenom = inpPrenom.getText().trim();
        if (nom.isEmpty() || prenom.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez saisir le nom et le prénom.");
            return;
        }

        try {
            Etudeuant etu = new Etudeuant(nom, prenom);
            etu = etudiantDAO.insert(etu);
            postDAO.reserverPost(postId, etu.getId());
            rafraichirAffichage();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur lors de la réservation : " + ex.getMessage());
        }
    }

    private void libererPcLigneTableau(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une ligne dans le tableau (post occupé à libérer).");
            return;
        }
        Object val = tableModel.getValueAt(row, 0);
        if (!(val instanceof Number)) {
            return;
        }
        int postId = ((Number) val).intValue();
        String etat = String.valueOf(tableModel.getValueAt(row, 1));
        if (!"Occupé".equals(etat)) {
            JOptionPane.showMessageDialog(this, "Ce poste est déjà disponible.");
            return;
        }
        try {
            postDAO.libererPost(postId);
            rafraichirAffichage();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur lors de la libération : " + ex.getMessage());
        }
    }

    private void supprimerPostLigneTableau(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un poste à supprimer dans le tableau.");
            return;
        }
        Object val = tableModel.getValueAt(row, 0);
        if (!(val instanceof Number)) {
            return;
        }
        int postId = ((Number) val).intValue();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Voulez-vous vraiment supprimer le poste n° " + postId + " ?",
                "Confirmation de suppression",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            postDAO.supprimerPost(postId);
            rafraichirAffichage();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Erreur lors de la suppression du poste : " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DBconnect db = new DBconnect();
            try {
                db.connect();
                new Ui(db.getConnection());
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Impossible de démarrer l'interface : " + e.getMessage());
            }
        });
    }
}
