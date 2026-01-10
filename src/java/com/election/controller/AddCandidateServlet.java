package com.election.controller;

import com.election.model.UserBean;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;

// IMPORTANT: This annotation enables file uploads. 
// If specific sizes cause errors, you can remove the attributes inside @MultipartConfig()
@WebServlet(name = "AddCandidateServlet", urlPatterns = {"/AddCandidateServlet"})
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 2,  // 2 MB
    maxFileSize = 1024 * 1024 * 10,       // 10 MB
    maxRequestSize = 1024 * 1024 * 50     // 50 MB
)
public class AddCandidateServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Security Check: Ensure User is Admin
        HttpSession session = request.getSession();
        UserBean currentUser = (UserBean) session.getAttribute("currentUser");

        if (currentUser == null || !currentUser.getRole().equalsIgnoreCase("admin")) {
            response.sendRedirect("login.jsp");
            return;
        }

        try {
            // 2. Retrieve Text Parameters
            // Note: In a multipart request, request.getParameter works only if @MultipartConfig is present
            String studentId = request.getParameter("studentId");
            String name = request.getParameter("candidateName");
            String faculty = request.getParameter("faculty");
            String manifesto = request.getParameter("manifesto");

            // 3. Handle File Upload (The Photo)
            Part filePart = request.getPart("candidatePhoto"); // Must match name="candidatePhoto" in JSP
            
            // Generate a safe filename
            String originalFileName = getFileName(filePart);
            if(originalFileName.isEmpty()) {
                originalFileName = "default.jpg";
            }
            String cleanFileName = studentId + "_" + originalFileName; // e.g., "2024123_photo.jpg"
            
            // 4. Determine Save Path (Saves to "picture" folder in WebContent)
            String uploadPath = getServletContext().getRealPath("") + File.separator + "picture";
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdir(); // Create directory if it doesn't exist
            }

            // Save the file
            String fullPath = uploadPath + File.separator + cleanFileName;
            try (InputStream input = filePart.getInputStream()) {
                Files.copy(input, new File(fullPath).toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

            // 5. Save Candidate Data to Database via VoteDAO
            VoteDAO dao = new VoteDAO();
            // We save the relative path ("picture/filename.jpg") so JSP can load it easily
            String dbImagePath = "picture/" + cleanFileName;
            
            boolean success = dao.addCandidate(studentId, name, faculty, manifesto, dbImagePath);

            // 6. Redirect based on result
            if (success) {
                response.sendRedirect("admin_dashboard.jsp?msg=Candidate_Appointed_Successfully");
            } else {
                request.setAttribute("errorMessage", "Failed to add candidate. Student ID might not exist or is already a candidate.");
                request.getRequestDispatcher("addCandidate.jsp").forward(request, response);
            }

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "Error: " + e.getMessage());
            request.getRequestDispatcher("addCandidate.jsp").forward(request, response);
        }
    }

    // Helper method to extract filename (Compatible with older Servlet versions)
    private String getFileName(Part part) {
        String contentDisp = part.getHeader("content-disposition");
        String[] tokens = contentDisp.split(";");
        for (String token : tokens) {
            if (token.trim().startsWith("filename")) {
                return token.substring(token.indexOf("=") + 2, token.length() - 1);
            }
        }
        return "";
    }
}