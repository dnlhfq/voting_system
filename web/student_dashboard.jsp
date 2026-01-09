<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.election.model.UserBean"%>
<%@page import="com.election.model.CandidateBean"%>
<%@page import="com.election.controller.VoteDAO"%>
<%@page import="com.election.controller.UserDAO"%>
<%@page import="java.util.List"%>
<%@page import="java.util.ArrayList"%>

<%
    // 1. Security Check
    UserBean currentUser = (UserBean) session.getAttribute("currentUser");
    if(currentUser == null || !currentUser.getRole().equals("student")) {
        response.sendRedirect("login.jsp"); 
        return;
    }

    // 2. Fetch Voting Data
    VoteDAO voteDao = new VoteDAO();
    // Fix: Diamond operator issue for older Java
    List<CandidateBean> candidateList = voteDao.getAllCandidates();

    // 3. CHECK CANDIDACY STATUS (New Logic)
    UserDAO userDao = new UserDAO();
    String myStatus = userDao.getCandidacyStatus(currentUser.getId());
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Student Voting Dashboard</title>
    <style>
        /* Keeping your existing styles */
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); min-height: 100vh; padding: 20px; }
        header { text-align: center; padding: 40px 20px; animation: fadeInDown 0.8s ease-out; }
        header h1 { color: white; font-size: 2.5rem; font-weight: 700; text-shadow: 2px 2px 4px rgba(0,0,0,0.2); margin-bottom: 15px; }
        header p { color: white; font-size: 1.1rem; opacity: 0.95; }
        main { max-width: 1200px; margin: 0 auto; animation: fadeInUp 0.8s ease-out; }
        
        /* NEW: Notification Banner for Candidates */
        .notification-banner {
            background: white;
            border-left: 5px solid #ffc107; /* Yellow for attention */
            border-radius: 10px;
            padding: 25px;
            margin-bottom: 30px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.2);
            display: flex;
            align-items: center;
            justify-content: space-between;
        }
        .banner-content h3 { color: #333; margin-bottom: 5px; }
        .banner-content p { color: #666; }
        .btn-action {
            background: linear-gradient(135deg, #ffc107 0%, #ffdb4d 100%);
            color: #856404;
            padding: 12px 25px;
            text-decoration: none;
            font-weight: bold;
            border-radius: 8px;
            box-shadow: 0 4px 15px rgba(255, 193, 7, 0.4);
            transition: 0.3s;
        }
        .btn-action:hover { transform: translateY(-2px); box-shadow: 0 6px 20px rgba(255, 193, 7, 0.5); }

        /* Existing Grid Styles */
        .candidates-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(320px, 1fr)); gap: 30px; margin-bottom: 30px; }
        .candidate-card { background: white; border-radius: 20px; overflow: hidden; box-shadow: 0 10px 30px rgba(0,0,0,0.2); transition: all 0.3s ease; cursor: pointer; border: 3px solid transparent; }
        .candidate-card:hover { transform: translateY(-8px); box-shadow: 0 15px 40px rgba(0,0,0,0.3); }
        .candidate-card.selected { border-color: #667eea; box-shadow: 0 15px 40px rgba(102, 126, 234, 0.4); }
        .candidate-image { width: 100%; height: 280px; position: relative; overflow: hidden; display: flex; align-items: center; justify-content: center; background: #f0f0f0; }
        .candidate-image img { width: 100%; height: 100%; object-fit: cover; object-position: center; display: block; }
        .candidate-info { padding: 30px; }
        .candidate-name { font-size: 1.4rem; font-weight: 700; color: #333; }
        .slogan-section { background: #f8f9fa; padding: 20px; border-radius: 12px; text-align: center; border: 2px solid #667eea; margin-top: 15px; }
        .submit-section { background: white; border-radius: 20px; padding: 30px; box-shadow: 0 10px 30px rgba(0,0,0,0.2); text-align: center; }
        button[type="submit"] { width: 100%; max-width: 400px; padding: 18px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; border: none; border-radius: 12px; font-size: 1.2rem; font-weight: 600; cursor: pointer; transition: all 0.3s ease; box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4); margin-bottom: 20px; }
        
        .alert { padding: 15px; margin-bottom: 20px; border-radius: 10px; text-align: center; font-weight: 600; }
        .alert-success { background-color: #d4edda; color: #155724; border: 1px solid #c3e6cb; }
        
        @keyframes fadeInDown { from { opacity: 0; transform: translateY(-30px); } to { opacity: 1; transform: translateY(0); } }
        @keyframes fadeInUp { from { opacity: 0; transform: translateY(30px); } to { opacity: 1; transform: translateY(0); } }
    </style>
</head>
<body>
    <header>
        <h1>✅ Cast Your Vote</h1>
        <p>Welcome, <strong><%= currentUser.getName() %></strong> (<%= currentUser.getId() %>).</p>
    </header>
    
    <main>
        <% if ("APPOINTED".equals(myStatus)) { %>
            <div class="notification-banner">
                <div class="banner-content">
                    <h3>🎉 Congratulations! You have been Appointed.</h3>
                    <p>The election committee has nominated you as a candidate. Please complete your profile to proceed.</p>
                </div>
                <a href="candidate_acceptance.jsp" class="btn-action">📝 Fill Essential Info Form</a>
            </div>
        <% } else if ("SUBMITTED".equals(myStatus)) { %>
            <div class="alert alert-success">
                ✅ Your Candidate Profile has been submitted and is waiting for Admin Approval.
            </div>
        <% } %>
        
        <form action="VoteServlet" method="POST" id="votingForm">
            <div class="candidates-grid">
                <% if (candidateList != null && !candidateList.isEmpty()) {
                       for(CandidateBean c : candidateList) { %>
                <div class="candidate-card" onclick="selectCard(this, 'candidate_<%= c.getCandidateId() %>')">
                    <div class="candidate-image">
                        <img src="<%= c.getImagePath() %>" alt="<%= c.getName() %>">
                    </div>
                    <div class="candidate-info">
                        <div class="candidate-header">
                            <input type="radio" id="candidate_<%= c.getCandidateId() %>" name="vote" value="<%= c.getCandidateId() %>" required>
                            <label for="candidate_<%= c.getCandidateId() %>" class="candidate-name"><%= c.getName() %></label>
                        </div>
                        <div class="slogan-section">"<%= c.getManifesto() %>"</div>
                    </div>
                </div>
                <%     } 
                   } else { %>
                    <div style="grid-column: 1/-1; padding: 40px; background: white; text-align: center; border-radius: 20px;">
                        <h3>No active candidates yet.</h3>
                    </div>
                <% } %>
            </div>

            <% if (candidateList != null && !candidateList.isEmpty()) { %>
            <div class="submit-section">
                <button type="submit" onclick="return handleVote(event)">Submit Vote</button>
            </div>
            <% } %>
        </form>
    </main>

    <script>
        function selectCard(card, radioId) {
            document.querySelectorAll('.candidate-card').forEach(c => c.classList.remove('selected'));
            card.classList.add('selected');
            const radio = document.getElementById(radioId);
            if(radio) radio.checked = true;
        }

        function handleVote(e) {
            if (!document.querySelector('input[name="vote"]:checked')) {
                e.preventDefault();
                alert('Please select a candidate.');
                return false;
            }
            return confirm('Confirm your vote?');
        }
    </script>
</body>
</html>