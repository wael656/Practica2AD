package com.fisiofino.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.fisiofino.model.MalaltiaPacient;
import com.fisiofino.model.Pacient;

public class GestioPacients {

    // Apartat 1: Insercions a partir del XML
    public int CreatePatient(Pacient p) throws SQLException {
        int idPacient = 0;
        String sql = "INSERT INTO Patient (given_name, family_name, nif, birth_date, gender, address, city, postal_code, country, telephone, email) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Connexio.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, p.getGivenName());
            ps.setString(2, p.getFamilyName());
            ps.setString(3, p.getNif());
            ps.setDate(4, p.getBirthDate());
            ps.setString(5, p.getGender());
            ps.setString(6, p.getAddress());
            ps.setString(7, p.getCity());
            ps.setString(8, p.getPostalCode());
            ps.setString(9, p.getCountry());
            ps.setString(10, p.getTelephone());
            ps.setString(11, p.getEmail());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    idPacient = rs.getInt(1);
                }
            }
        }
        return idPacient;
    }

    public boolean CreateMalaltia(MalaltiaPacient mp) throws SQLException {
        boolean malaltiaCreada = false;
        String sql = "INSERT INTO Disease (snomed_code, name_disease) VALUES (?, ?)";

        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, mp.getSnomedCode());
            ps.setString(2, mp.getNameDisease());

            malaltiaCreada = ps.executeUpdate() > 0;
        }
        return malaltiaCreada;
    }

    public boolean CreateMalaltiaPacient(MalaltiaPacient mp) throws SQLException {
        boolean malaltiaPacientCreada = false;
        
        // Primer obtenim l'id_patient a partir del DNI/NIE
        Pacient p = findBydniNie(mp.getDniPacient());
        if (p == null) return false;

        String sql = "INSERT INTO Patient_disease (id_patient, snomed_code, status, treatment) VALUES (?, ?, ?, ?)";

        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, p.getIdPatient());
            ps.setString(2, mp.getSnomedCode());
            ps.setString(3, mp.getStatus());
            ps.setString(4, mp.getTreatment());

            malaltiaPacientCreada = ps.executeUpdate() > 0;
        }
        return malaltiaPacientCreada;
    }

    // Apartat 2: Cerca de pacient per DNI
    public Pacient findBydniNie(String dni_nie) throws SQLException {
        Pacient p = null;
        String sql = "SELECT * FROM Patient WHERE nif = ?";

        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, dni_nie);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    p = mapResultSetToPacient(rs);
                }
            }
        }
        return p;
    }

    // Apartat 3: Malalties del pacient
    public List<MalaltiaPacient> findDiseaseBydniNie(String dni_nie) throws SQLException {
        List<MalaltiaPacient> malaltiespacient = new ArrayList<>();
        String sql = "SELECT p.nif, p.given_name, p.family_name, d.snomed_code, d.name_disease, pd.status, pd.treatment " +
                     "FROM Patient p " +
                     "JOIN Patient_disease pd ON p.id_patient = pd.id_patient " +
                     "JOIN Disease d ON pd.snomed_code = d.snomed_code " +
                     "WHERE p.nif = ?";

        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, dni_nie);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MalaltiaPacient mp = new MalaltiaPacient();
                    mp.setDniPacient(rs.getString("nif"));
                    mp.setNomPacient(rs.getString("given_name"));
                    mp.setCognomsPacient(rs.getString("family_name"));
                    mp.setSnomedCode(rs.getString("snomed_code"));
                    mp.setNameDisease(rs.getString("name_disease"));
                    mp.setStatus(rs.getString("status"));
                    mp.setTreatment(rs.getString("treatment"));
                    malaltiespacient.add(mp);
                }
            }
        }
        return malaltiespacient;
    }

    // Apartat 4: Llistar tots els pacients
    public List<Pacient> findAllPacients() throws SQLException {
        List<Pacient> pacients = new ArrayList<>();
        String sql = "SELECT * FROM Patient";

        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                pacients.add(mapResultSetToPacient(rs));
            }
        }
        return pacients;
    }

    // Apartat 5: Modificar l'estat d'una malaltia d'un pacient
    public boolean updateStatus(int idPacient, String snomedCode, String status) throws SQLException {
        boolean modificat = false;
        String sql = "UPDATE Patient_disease SET status = ? WHERE id_patient = ? AND snomed_code = ?";

        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, idPacient);
            ps.setString(3, snomedCode);

            modificat = ps.executeUpdate() > 0;
        }
        return modificat;
    }

    // Funcions i mètodes accesoris per saber si s'ha d'inserir o modificar
    public boolean findMalaltia(String snomedCode) throws SQLException {
        boolean esMalaltia = false;
        String sql = "SELECT 1 FROM Disease WHERE snomed_code = ?";

        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, snomedCode);

            try (ResultSet rs = ps.executeQuery()) {
                esMalaltia = rs.next();
            }
        }
        return esMalaltia;
    }

    public boolean findMalaltiaPacient(String dniPacient, String snomedCode, String status) throws SQLException {
        boolean esMalaltiaPacient = false;
        String sql = "SELECT 1 FROM Patient_disease pd " +
                     "JOIN Patient p ON pd.id_patient = p.id_patient " +
                     "WHERE p.nif = ? AND pd.snomed_code = ? AND pd.status = ?";

        try (Connection conn = Connexio.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, dniPacient);
            ps.setString(2, snomedCode);
            ps.setString(3, status);

            try (ResultSet rs = ps.executeQuery()) {
                esMalaltiaPacient = rs.next();
            }
        }
        return esMalaltiaPacient;
    }

    // Mètode auxiliar privat per no repetir codi al construir objectes Pacient
    private Pacient mapResultSetToPacient(ResultSet rs) throws SQLException {
        Pacient p = new Pacient();
        p.setIdPatient(rs.getInt("id_patient"));
        p.setGivenName(rs.getString("given_name"));
        p.setFamilyName(rs.getString("family_name"));
        p.setNif(rs.getString("nif"));
        p.setBirthDate(rs.getDate("birth_date"));
        p.setGender(rs.getString("gender"));
        p.setAddress(rs.getString("address"));
        p.setCity(rs.getString("city"));
        p.setPostalCode(rs.getString("postal_code"));
        p.setCountry(rs.getString("country"));
        p.setTelephone(rs.getString("telephone"));
        p.setEmail(rs.getString("email"));
        return p;
    }
}