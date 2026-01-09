package com.election.controller;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.election.model.CandidateBean;

public class VoteDAO {

    private static final String JDBC_URL = "jdbc:derby://localhost:1527/StudentElection;create=true";
    private static final String JDBC_USER = "app";
    private static final String JDBC_PASS = "app";

    private Connection getConnection() throws Exception {
        Class.forName("org.apache.derby.jdbc.ClientDriver");
        return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASS);
    }

    // ==========================================
    // 1. ADD CANDIDATE (Matches your Image)
    // ==========================================
    public boolean addCandidate(String studentId, String name, String slogan, String imagePath) {
        // NOTE: 'faculty' is removed because your table image doesn't have it.
        // We map 'manifesto' to 'SLOGAN' and 'imagePath' to 'IMAGE_PATH'.
        // We initialize both VOTES and VOTECOUNT to 0 to be safe.
        String sql = "INSERT INTO CANDIDATE (STUDENTID, NAME, SLOGAN, IMAGE_PATH, APPROVED, VOTECOUNT, VOTES) VALUES (?, ?, ?, ?, FALSE, 0, 0)";
        
        try (Connection conn = getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
             
            System.out.println("VoteDAO: Inserting -> " + name);

            pst.setString(1, studentId);
            pst.setString(2, name);
            pst.setString(3, slogan);     // Maps to SLOGAN column
            pst.setString(4, imagePath);  // Maps to IMAGE_PATH column
            
            int rows = pst.executeUpdate();
            return rows > 0;

        } catch (Exception e) {
            System.out.println("VoteDAO ERROR: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ==========================================
    // 2. GET PENDING CANDIDATES
    // ==========================================
    public List<CandidateBean> getPendingCandidates() {
        List<CandidateBean> list = new ArrayList<>();
        
        // We need the Faculty, but it's not in the CANDIDATE table.
        // We JOIN with the STUDENT table to get the faculty.
        String sql = "SELECT c.CANDIDATEID, c.STUDENTID, c.NAME, c.SLOGAN, c.IMAGE_PATH, s.FACULTY " +
                     "FROM CANDIDATE c " +
                     "JOIN STUDENT s ON c.STUDENTID = s.STUDENTID " +
                     "WHERE c.APPROVED = FALSE";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
             
            while (rs.next()) {
                CandidateBean c = new CandidateBean();
                c.setCandidateId(rs.getInt("CANDIDATEID"));
                c.setStudentId(rs.getString("STUDENTID"));
                c.setName(rs.getString("NAME"));
                c.setManifesto(rs.getString("SLOGAN"));      // DB: SLOGAN -> Bean: Manifesto
                c.setImagePath(rs.getString("IMAGE_PATH"));  // DB: IMAGE_PATH
                c.setFaculty(rs.getString("FACULTY"));       // From Student Table
                list.add(c);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // ==========================================
    // 3. GET ALL APPROVED CANDIDATES (For Voting)
    // ==========================================
    public List<CandidateBean> getAllCandidates() {
        List<CandidateBean> list = new ArrayList<>();
        
        // Join with Student table to get Faculty for display
        String sql = "SELECT c.CANDIDATEID, c.STUDENTID, c.NAME, c.SLOGAN, c.IMAGE_PATH, c.VOTECOUNT, s.FACULTY " +
                     "FROM CANDIDATE c " +
                     "JOIN STUDENT s ON c.STUDENTID = s.STUDENTID " +
                     "WHERE c.APPROVED = TRUE"; 
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
             
            while (rs.next()) {
                CandidateBean c = new CandidateBean();
                c.setCandidateId(rs.getInt("CANDIDATEID")); 
                c.setStudentId(rs.getString("STUDENTID"));
                c.setName(rs.getString("NAME"));
                c.setManifesto(rs.getString("SLOGAN"));
                c.setImagePath(rs.getString("IMAGE_PATH"));
                c.setVoteCount(rs.getInt("VOTECOUNT"));
                c.setFaculty(rs.getString("FACULTY"));
                list.add(c);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // ==========================================
    // 4. APPROVE CANDIDATE
    // ==========================================
    public boolean approveCandidate(int candidateId) {
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false); 

            // Update CANDIDATE table
            PreparedStatement pst1 = conn.prepareStatement("UPDATE CANDIDATE SET APPROVED = TRUE WHERE CANDIDATEID = ?");
            pst1.setInt(1, candidateId);
            pst1.executeUpdate();

            // Get StudentID to update status
            String studentId = "";
            PreparedStatement pstGetId = conn.prepareStatement("SELECT STUDENTID FROM CANDIDATE WHERE CANDIDATEID = ?");
            pstGetId.setInt(1, candidateId);
            ResultSet rs = pstGetId.executeQuery();
            if (rs.next()) studentId = rs.getString("STUDENTID");

            // Update STUDENT table status
            if (!studentId.isEmpty()) {
                PreparedStatement pst2 = conn.prepareStatement("UPDATE STUDENT SET CANDIDACY_STATUS = 'APPROVED' WHERE STUDENTID = ?");
                pst2.setString(1, studentId);
                pst2.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) {}
            e.printStackTrace();
            return false;
        } finally {
            try { if (conn != null) conn.close(); } catch (SQLException e) {}
        }
    }

    // ==========================================
    // 5. CAST VOTE
    // ==========================================
    public String castVote(String studentId, int candidateId) {
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            // Check Limit
            PreparedStatement checkLimit = conn.prepareStatement("SELECT COUNT(*) FROM Votes WHERE studentId = ?");
            checkLimit.setString(1, studentId);
            ResultSet rs1 = checkLimit.executeQuery();
            if (rs1.next() && rs1.getInt(1) >= 5) return "LIMIT_REACHED";

            // Check Duplicate
            PreparedStatement checkDuplicate = conn.prepareStatement("SELECT * FROM Votes WHERE studentId = ? AND candidateId = ?");
            checkDuplicate.setString(1, studentId);
            checkDuplicate.setInt(2, candidateId);
            if (checkDuplicate.executeQuery().next()) return "ALREADY_VOTED_FOR_THIS_CANDIDATE";

            // Insert Vote
            PreparedStatement insertVote = conn.prepareStatement("INSERT INTO Votes (studentId, candidateId) VALUES (?, ?)");
            insertVote.setString(1, studentId);
            insertVote.setInt(2, candidateId);
            insertVote.executeUpdate();

            // Update Count (Using CANDIDATEID and VOTECOUNT)
            PreparedStatement updateCount = conn.prepareStatement("UPDATE CANDIDATE SET VOTECOUNT = VOTECOUNT + 1 WHERE CANDIDATEID = ?");
            updateCount.setInt(1, candidateId);
            updateCount.executeUpdate();

            conn.commit(); 
            return "SUCCESS";

        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) {}
            e.printStackTrace();
            return "ERROR";
        } finally {
            try { if (conn != null) conn.close(); } catch (SQLException e) {}
        }
    }
}