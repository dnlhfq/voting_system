package com.election.controller;

import com.election.model.CandidateBean;
// Ensure VoteDAO is imported if it's in a different package, otherwise this is fine
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "EditCandidateServlet", urlPatterns = {"/EditCandidateServlet"})
public class EditCandidateServlet extends HttpServlet {

    // 1. Show the Edit Form with Current Data
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String idStr = request.getParameter("id");
        
        try {
            if (idStr != null && !idStr.isEmpty()) {
                int id = Integer.parseInt(idStr);
                
                VoteDAO dao = new VoteDAO();
                CandidateBean candidate = dao.getCandidateById(id);
                
                if (candidate != null) {
                    request.setAttribute("candidate", candidate);
                    request.getRequestDispatcher("editCandidate.jsp").forward(request, response);
                } else {
                    // ID valid but no candidate found
                    response.sendRedirect("admin_dashboard.jsp");
                }
            } else {
                response.sendRedirect("admin_dashboard.jsp");
            }
        } catch (NumberFormatException e) {
            // ID was not a number
            response.sendRedirect("admin_dashboard.jsp");
        }
    }

    // 2. Save the Updates
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        try {
            // 1. Get Parameters
            String idStr = request.getParameter("candidateId");
            String name = request.getParameter("name");
            String slogan = request.getParameter("slogan");
            String imagePath = request.getParameter("imagePath");

            // 2. Validate
            if (idStr == null || idStr.isEmpty()) {
                response.sendRedirect("admin_dashboard.jsp");
                return;
            }

            int id = Integer.parseInt(idStr);

            // 3. Create Bean
            CandidateBean c = new CandidateBean();
            c.setCandidateId(id);
            c.setName(name);
            c.setManifesto(slogan);
            c.setImagePath(imagePath);

            // 4. Update Database
            VoteDAO dao = new VoteDAO();
            boolean success = dao.updateCandidate(c);

            // 5. Set Message and Return to Dashboard
            if (success) {
                request.setAttribute("successMessage", "Candidate updated successfully.");
                // Fetch updated lists so the dashboard displays correctly
                request.setAttribute("approvedList", dao.getApprovedCandidates());
                request.setAttribute("pendingList", dao.getPendingCandidates());
                request.getRequestDispatcher("admin_dashboard.jsp").forward(request, response);
            } else {
                request.setAttribute("errorMessage", "Update failed. Please try again.");
                request.getRequestDispatcher("admin_dashboard.jsp").forward(request, response);
            }

        } catch (NumberFormatException e) {
            e.printStackTrace();
            response.sendRedirect("admin_dashboard.jsp");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("admin_dashboard.jsp");
        }
    }
}