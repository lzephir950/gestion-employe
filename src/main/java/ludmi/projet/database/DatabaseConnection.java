package ludmi.projet.database;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.scene.chart.PieChart;
import ludmi.projet.model.Absence;
import ludmi.projet.model.Employe;
import ludmi.projet.model.User;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.time.LocalDate;

import static java.util.Objects.hash;

public class DatabaseConnection {

    private static final String URL = "jdbc:sqlite:employe.db";

    private static Connection getConnection() throws SQLException{
        return DriverManager.getConnection(URL);
    }


    public static void initDatabase(){
        String sql = """
               CREATE TABLE IF NOT EXISTS employe(
               id INTEGER PRIMARY KEY AUTOINCREMENT,
               prenom TEXT,
               nom TEXT,
               poste TEXT,
               departement TEXT,
               salaire REAL
              
               )
               """;

        try(Connection conn = getConnection();
            Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
           e.printStackTrace();
        }

    }

    public static void initAbsence(){
        String sqlAbsence = """
                 
                 CREATE TABLE IF NOT EXISTS absence(
                 id INTEGER PRIMARY KEY AUTOINCREMENT,
                 employe_id INTEGER,
                 date_debut TEXT,
                 date_fin TEXT,
                 motif TEXT,
                 FOREIGN KEY (employe_id) REFERENCES employe(id)
                 )
                 
                 """;

        try(Connection conn = getConnection();
            Statement stmt = conn.createStatement()) {
            stmt.execute(sqlAbsence);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } ;

    }
    public static String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e); // Handle exception appropriately in production code
        }
    }

    public static void initUser(){

        String createTableSql = """
                
                CREATE TABLE IF NOT EXISTS user(
                
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user TEXT UNIQUE,
                password TEXT
                
                )
                """;
        String password = "admin10";
        String hash = sha256(password);
        String insertSql = "INSERT OR IGNORE INTO user (user, password) VALUES (?,?)";

        try (Connection conn = getConnection();
        Statement stmt = conn.createStatement()) {

            stmt.execute(createTableSql);

            try( PreparedStatement ps = conn.prepareStatement(insertSql)) {

                ps.setString(1, "admin");
                ps.setString(2, hash);
                ps.executeUpdate();
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }




    /**
     * Methode addEmploye() ajout d'un employé
     * @param employe
     */
    public static void addEmploye(Employe employe){

        String sql = "INSERT INTO employe (prenom, nom, poste, departement, salaire, contrat, dateRecrutement, civilite) VALUES (?,?,?,?,?,?,?,?)";

        try(Connection conn = getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)){
            {
            stmt.setString(1, employe.getPrenom());
            stmt.setString(2, employe.getNom());
            stmt.setString(3, employe.getPoste());
            stmt.setString(4, employe.getDepartement());
            stmt.setDouble(5, employe.getSalaire());
            stmt.setString(6, employe.getContrat());
            stmt.setString(7, employe.getDateRecrutement().toString());
            stmt.setString(8, employe.getCivilite());
            stmt.executeUpdate();

            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    public static void addImage(Employe em){

        String sql = "UPDATE employe SET image = ? WHERE id = ?";
        try(Connection conn = getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, em.getImage());
            stmt.setInt(2, em.getId());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    /**
     * methode deleteEmploye suppression d'un employé par son id
     * @param id
     */
    public static void deleteEmploye(int id){
        String sql = "DELETE FROM employe WHERE id = ?";

        try(Connection conn = getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
        ){

            stmt.setInt(1, id);
            stmt.executeUpdate();

        }catch (SQLException e){
            throw new RuntimeException(e);

        }
    }

    /**
     * methode editEmploye() modification des données d'un employé préalablement enregistré
     * @param employe
     */

    public static void editEmploye(Employe employe){
        String sql = "UPDATE employe SET nom = ?, prenom = ?, poste = ?, departement = ?, salaire = ?, contrat = ?, dateRecrutement = ?, civilite = ? WHERE id = ?" ;

        try(Connection conn = getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        ){

            stmt.setString(1, employe.getNom());
            stmt.setString(2, employe.getPrenom());
            stmt.setString(3, employe.getPoste());
            stmt.setString(4, employe.getDepartement());
            stmt.setDouble(5, employe.getSalaire());
            stmt.setString(6, employe.getContrat());
            stmt.setString(7, employe.getDateRecrutement().toString());
            stmt.setString(8, employe.getCivilite());
            stmt.setInt(9, employe.getId());


            stmt.executeUpdate();

        }catch(SQLException e){
            throw new RuntimeException();
        }
    }

    /**
     *
     * @return list des employés
     * La methode getAllSelect affiche tous les employés enregistré dans la base de données
     */

    public static ObservableList<Employe> getAllSelect() {

        ObservableList<Employe> liste = FXCollections.observableArrayList();

        try(Connection conn = getConnection();
            Statement stmt = conn.createStatement();
        ){
            ResultSet res = stmt.executeQuery("SELECT * from employe");

            while(res.next()){
                Employe employe = new Employe(res.getInt("id"), res.getString("nom"), res.getString("prenom"), res.getString("poste"), res.getString("departement"), res.getDouble("salaire"), res.getString("contrat"), LocalDate.parse(res.getString("dateRecrutement")), res.getString("image"), res.getString("civilite"));
                liste.add(employe);
            }
        }catch(SQLException e){
            throw new RuntimeException();
        }
        return liste;
    }

    public static Employe getSelectEmploye(int id) {
        String sql = "SELECT * from employe WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
        ) {

            stmt.setInt(1, id);
            ResultSet res = stmt.executeQuery();

            if (res.next()) {
                return new Employe(
                        res.getInt("id"),
                        res.getString("nom"),
                        res.getString("prenom"),
                        res.getString("poste"),
                        res.getString("departement"),
                        res.getDouble("salaire"),
                        res.getString("contrat"),
                        LocalDate.parse(res.getString("dateRecrutement")),
                        res.getString("image"),
                        res.getString("civilite")
                );
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public static ObservableList<Absence> getAllSelectAbsence(int employeId){
        ObservableList<Absence> liste = FXCollections.observableArrayList();

        try(Connection conn = getConnection();
            Statement stmt = conn.createStatement();
        ) {
            ResultSet res = stmt.executeQuery("SELECT * from absence WHERE employe_id = " + employeId);

            while(res.next()){
                Employe employe = getSelectEmploye(res.getInt("employe_id"));
                Absence absence = new Absence(res.getInt("id"), employe, LocalDate.parse(res.getString("date_debut")), LocalDate.parse(res.getString("date_fin")), res.getString("motif"));
                liste.add(absence);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return liste;
    }

    public static ObservableList<Employe> getSelect(String recherche, String departement){

        ObservableList<Employe> list = FXCollections.observableArrayList();

        String sql = "SELECT * FROM employe WHERE (nom LIKE ? OR prenom LIKE ? OR poste LIKE ? OR departement LIKE ? OR contrat LIKE ?) AND departement = ?";

        try (Connection conn = getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        ){

            stmt.setString(1, "%" + recherche + "%");
            stmt.setString(2, "%" + recherche + "%");
            stmt.setString(3, "%" + recherche + "%");
            stmt.setString(4, "%" + recherche + "%");
            stmt.setString(5, "%" + recherche + "%");
            stmt.setString(6, departement);


            ResultSet res = stmt.executeQuery();

            while (res.next()){
                Employe e = new Employe(res.getInt("id"), res.getString("nom"), res.getString("prenom"), res.getString("poste"), res.getString("departement"), res.getDouble("salaire"), res.getString("contrat"), LocalDate.parse(res.getString("dateRecrutement")), res.getString("image"), res.getString("civilite"));
                list.add(e);
            }

        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
        return list;
    }

    public static ObservableList<Employe> getSelect(String recherche){

        ObservableList<Employe> list = FXCollections.observableArrayList();

        String sql = "SELECT * from employe WHERE nom LIKE ? OR prenom LIKE ? OR poste LIKE ? OR departement LIKE ? OR contrat LIKE ? OR civilite LIKE ?";

        try(
                Connection conn = getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ) {
            stmt.setString(1, "%" + recherche + "%");
            stmt.setString(2, "%" + recherche + "%");
            stmt.setString(3, "%" + recherche + "%");
            stmt.setString(4, "%" + recherche + "%");
            stmt.setString(5, "%" + recherche + "%");

            ResultSet res = stmt.executeQuery();

            while(res.next()){
                Employe e = new Employe(res.getInt("id"), res.getString("nom"), res.getString("prenom"), res.getString("poste"), res.getString("departement"), res.getDouble("salaire"), res.getString("contrat"), LocalDate.parse(res.getString("dateRecrutement")), res.getString("image"), res.getString("civilite"));
                list.add(e);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return list;
    }

    /**
     *
     * @param nom de l'employé
     * @param prenom de l'employé
     * @return vrai ou faux si l'employé existe déjà dans la BDD
     */

    public static boolean select(String nom, String prenom) {
        String sql = "SELECT nom, prenom FROM employe WHERE nom = ? AND prenom = ?";


        try (
                Connection conn = getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
        ) {

            stmt.setString(1, nom);
            stmt.setString(2, prenom);

            ResultSet res = stmt.executeQuery();

            return res.next();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }


    //public static Employe readEmploye(int id){

       // String sql = "SELECT * FROM employe WHERE id = ?";

       // Employe em = null;

       // try(
             //   Connection conn = getConnection();
              //  PreparedStatement stmt = conn.prepareStatement(sql);
             //   ) {

           // stmt.setInt(1, id);

          //  ResultSet res = stmt.executeQuery();

          //  while(res.next()){
            //    em = new Employe(res.getInt("id"), res.getString("nom"), res.getString("prenom"), res.getString("poste"), res.getString("departement"), res.getDouble("salaire"), res.getString("contrat"), LocalDate.parse(res.getString("dateRecrutement")));
          //  }

       // } catch (SQLException e) {
            //throw new RuntimeException(e);
       // }

       // return em;
    //}

    public static boolean connexionUser(String user, String password){

        String sql = "SELECT * FROM user WHERE user = ? AND password = ?";

        try(
                Connection conn = getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ) {

            stmt.setString(1, user);
            stmt.setString(2, sha256(password));

            ResultSet res = stmt.executeQuery();

            return res.next();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static ObservableList<PieChart.Data> getSelectData(){

        ObservableList<PieChart.Data> list = FXCollections.observableArrayList();

        try(Connection conn = getConnection();
        Statement stmt = conn.createStatement()){

            ResultSet res = stmt.executeQuery("SELECT civilite, COUNT(civilite) AS total FROM employe GROUP BY civilite");

            while(res.next()){
                PieChart.Data em = new PieChart.Data(res.getString("civilite"), res.getInt("total"));
                list.add(em);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return list;

    }

    /**
     * Methode addAbsence() ajout d'un employé
     * @param absence
     */
    public static void addAbsence(Absence absence){

        String sql = "INSERT INTO absence (employe_id, date_debut, date_fin, motif) VALUES (?,?,?,?)";

        try(Connection conn = getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)){
            {
                stmt.setInt(1, absence.getEmploye().getId());
                stmt.setString(2, absence.getDateDebut().toString());
                stmt.setString(3, absence.getDateFin().toString());
                stmt.setString(4, absence.getMotif());
                stmt.executeUpdate();

            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }



}
