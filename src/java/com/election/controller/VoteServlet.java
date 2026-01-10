package com.election.controller;

import com.election.model.UserBean;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "VoteServlet", urlPatterns = {"/VoteServlet"})
public class VoteServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Security Check: Ensure user is logged in
        HttpSession session = request.getSession();
        UserBean currentUser = (UserBean) session.getAttribute("currentUser");

        if (currentUser == null || !currentUser.getRole().equals("student")) {
            response.sendRedirect("login.jsp");
            return;
        }

        // 2. Retrieve Vote Data
        String candidateIdStr = request.getParameter("vote");

        if (candidateIdStr != null && !candidateIdStr.isEmpty()) {
            try {
                // Parse the ID to an integer
                int candidateId = Integer.parseInt(candidateIdStr);
                String studentId = currentUser.getId();

                // 3. Process Vote via DAO
                VoteDAO dao = new VoteDAO();
                String result = dao.castVote(studentId, candidateId);

                // 4. Handle Result
                if (result.equals("SUCCESS")) {
                    response.sendRedirect("student_dashboard.jsp?msg=Vote_Submitted_Successfully");
                } else if (result.equals("LIMIT_REACHED")) {
                    response.sendRedirect("student_dashboard.jsp?error=Limit_Reached_You_have_5_votes_max");
                } else if (result.equals("ALREADY_VOTED_FOR_THIS_CANDIDATE")) {
                    response.sendRedirect("student_dashboard.jsp?error=You_cannot_vote_twice_for_same_candidate");
                } else {
                    response.sendRedirect("student_dashboard.jsp?error=System_Error_Please_try_again");
                }

            } catch (NumberFormatException e) {
                // Catches error if "vote" parameter is not a number
                response.sendRedirect("student_dashboard.jsp?error=Invalid_Candidate_Selection");
            } catch (Exception e) {
                // Catches generic errors
                e.printStackTrace();
                response.sendRedirect("student_dashboard.jsp?error=Unexpected_Error");
            }
        } else {
            response.sendRedirect("student_dashboard.jsp?error=Please_select_a_candidate");
        }
    }
}