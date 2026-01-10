<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.election.model.UserBean"%> 
<%@page import="com.election.model.CandidateBean"%> 
<%@page import="com.election.controller.VoteDAO"%>
<%@page import="com.election.controller.UserDAO"%>
<%@page import="java.util.List"%>
<%@page import="java.util.ArrayList"%>

<%
    // --- 1. SECURITY CHECK ---
    UserBean currentUser = (UserBean) session.getAttribute("currentUser");
    if (currentUser == null || !currentUser.getRole().equalsIgnoreCase("admin")) {
        response.sendRedirect("login.jsp");
        return;
    }

    // --- 2. INITIALIZE DAOS ---
    VoteDAO voteDao = new VoteDAO();
    UserDAO userDao = new UserDAO();

    // --- 3. FETCH DATA ---
    
    // A. Pending Approvals (Status = 'FALSE')
    List<CandidateBean> pendingList = voteDao.getPendingCandidates(); 
    
    // B. Active Candidates (Status = 'TRUE')
    List<CandidateBean> approvedList = voteDao.getApprovedCandidates();
    
    // C. Total Votes Cast (Count of rows in VOTE table)
    int totalVotes = voteDao.getTotalVotes();
    
    // D. Search Logic (For Appointing Students)
    String searchQuery = request.getParameter("search");
    List<UserBean> studentList = new ArrayList<UserBean>();
    
    if(searchQuery != null && !searchQuery.trim().isEmpty()){
        studentList = userDao.searchStudents(searchQuery);
    }
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard</title>
    <style>
        /* --- CORE STYLES --- */
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); min-height: 100vh; padding: 20px; }
        
        header { text-align: center; padding: 40px 20px; animation: fadeInDown 0.8s ease-out; }
        header h1 { color: white; font-size: 2.5rem; font-weight: 700; text-shadow: 2px 2px 4px rgba(0,0,0,0.2); margin-bottom: 15px; }
        header p { color: white; font-size: 1.1rem; opacity: 0.95; }
        
        main { max-width: 1200px; margin: 0 auto; animation: fadeInUp 0.8s ease-out; }
        
        section { background: white; border-radius: 20px; padding: 40px; box-shadow: 0 20px 60px rgba(0,0,0,0.3); margin-bottom: 30px; }
        
        h2 { color: #333; margin-bottom: 30px; font-size: 1.8rem; position: relative; padding-bottom: 15px; }
        h2::after { content: ''; position: absolute; bottom: 0; left: 0; width: 60px; height: 4px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border-radius: 2px; }

        /* --- STATS CARDS --- */
        .stats-card { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 20px; margin-bottom: 30px; }
        .stat-item { background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%); padding: 25px; border-radius: 12px; text-align: center; border: 2px solid rgba(102, 126, 234, 0.2); }
        .stat-number { font-size: 2.5rem; font-weight: 700; color: #667eea; margin-bottom: 8px; }
        .stat-label { color: #555; font-size: 0.95rem; font-weight: 500; }

        /* --- CANDIDATE GRID (Live Results) --- */
        .candidates-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap: 25px; margin-top: 30px; }
        
        .candidate-card { background: #fafafa; border-radius: 15px; overflow: hidden; box-shadow: 0 4px 15px rgba(0,0,0,0.1); transition: all 0.3s ease; border: 2px solid #e0e0e0; display: flex; flex-direction: column; }
        .candidate-card:hover { transform: translateY(-5px); box-shadow: 0 8px 25px rgba(102, 126, 234, 0.3); border-color: #667eea; }

        .candidate-image { width: 100%; height: 250px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); display: flex; align-items: center; justify-content: center; overflow: hidden; }
        .candidate-image img { width: 100%; height: 100%; object-fit: cover; }
        
        .candidate-info { padding: 25px; flex-grow: 1; }
        .candidate-header { display: flex; justify-content: center; margin-bottom: 10px; }
        .candidate-name { font-size: 1.4rem; font-weight: 700; color: #333; }
        
        .slogan-section { background: #f8f9fa; padding: 15px; border-radius: 8px; text-align: center; border: 1px dashed #667eea; margin-top: 10px; }
        .slogan-text { font-size: 0.95rem; color: #555; font-style: italic; }

        /* --- TABLES --- */
        table { width: 100%; border-collapse: separate; border-spacing: 0; margin-top: 10px; border-radius: 12px; overflow: hidden; border: 1px solid #e0e0e0; }
        th, td { padding: 18px; text-align: left; border-bottom: 1px solid #eee; }
        th { background: #f8f9fa; color: #555; font-weight: 700; text-transform: uppercase; font-size: 0.85rem; }
        
        .candidate-thumb { width: 50px; height: 50px; object-fit: cover; border-radius: 50%; border: 2px solid #667eea; }

        /* --- FORM ELEMENTS --- */
        .search-box { display: flex; gap: 15px; margin-bottom: 25px; }
        .search-box input { flex: 1; padding: 15px; border: 2px solid #e0e0e0; border-radius: 10px; font-size: 1rem; }
        .search-box button { padding: 15px 30px; background: #667eea; color: white; border: none; border-radius: 10px; cursor: pointer; font-weight: 600; }

        .btn-appoint { background: #28a745; color: white; padding: 8px 16px; border: none; border-radius: 6px; cursor: pointer; font-weight: 600; }
        .btn-approve { background: #007bff; color: white; padding: 8px 16px; text-decoration: none; border-radius: 6px; font-weight: 600; display: inline-block; }

        /* --- ANIMATIONS --- */
        @keyframes fadeInDown { from { opacity: 0; transform: translateY(-30px); } to { opacity: 1; transform: translateY(0); } }
        @keyframes fadeInUp { from { opacity: 0; transform: translateY(30px); } to { opacity: 1; transform: translateY(0); } }
        
        nav { text-align: center; margin-top: 20px; }
        nav a { display: inline-block; padding: 12px 30px; background: white; color: #667eea; text-decoration: none; border-radius: 10px; font-weight: 600; }
    </style>
</head>
<body>
    <header>
        <h1>Admin Control Panel</h1>
        <p>Welcome, <strong><%= currentUser.getName() %></strong>. Manage elections and view real-time results.</p>
    </header>
    
    <main>
        <% if(request.getAttribute("successMessage") != null) { %>
            <div style="background: #d4edda; color: #155724; padding: 15px; border-radius: 10px; margin-bottom: 20px; text-align: center; border: 1px solid #c3e6cb;">
                <%= request.getAttribute("successMessage") %>
            </div>
        <% } %>
        <% if(request.getAttribute("errorMessage") != null) { %>
            <div style="background: #f8d7da; color: #721c24; padding: 15px; border-radius: 10px; margin-bottom: 20px; text-align: center; border: 1px solid #f5c6cb;">
                <%= request.getAttribute("errorMessage") %>
            </div>
        <% } %>

        <section>
            <h2>Current Election Overview</h2>
            <div class="stats-card">
                <div class="stat-item">
                    <div class="stat-number"><%= totalVotes %></div>
                    <div class="stat-label">Total Votes Cast</div>
                </div>
                <div class="stat-item">
                    <div class="stat-number"><%= approvedList.size() %></div>
                    <div class="stat-label">Active Candidates</div>
                </div>
                <div class="stat-item">
                    <div class="stat-number"><%= pendingList.size() %></div>
                    <div class="stat-label">Pending Approvals</div>
                </div>
            </div>
        </section>

        <section>
            <h2>📊 Live Election Results</h2>
            <p style="color: #666; margin-bottom: 20px;">Real-time vote counts for all active candidates.</p>

            <% if (approvedList.isEmpty()) { %>
                <div style="padding: 40px; text-align: center; background: #f8f9fa; border-radius: 12px; color: #888; border: 2px dashed #e0e0e0;">
                    <h3>No active candidates yet.</h3>
                    <p>Go to the "Pending Approvals" section below to approve candidates.</p>
                </div>
            <% } else { %>
            
                <div class="candidates-grid">
                    <% for(CandidateBean c : approvedList) { %>
                    <div class="candidate-card">
                        
                        <div class="candidate-image">
                            <img src="<%= (c.getImagePath() != null && !c.getImagePath().isEmpty()) ? c.getImagePath() : "picture/default.jpg" %>" alt="<%= c.getName() %>">
                        </div>

                        <div class="candidate-info">
                            <div class="candidate-header">
                                <span class="candidate-name"><%= c.getName() %></span>
                            </div>
                            
                            <div class="slogan-section">
                                "<%= c.getManifesto() %>"
                            </div>
                            
                            <div style="text-align: center; margin-top: 10px;">
                                <span style="background: #e0e0e0; padding: 4px 10px; border-radius: 15px; font-size: 0.85rem; color: #555;">
                                    <%= c.getFaculty() != null ? c.getFaculty() : "FSKM" %>
                                </span>
                            </div>
                        </div>

                        <div style="background: #f1f3f5; padding: 15px; text-align: center; border-top: 2px solid #e0e0e0;">
                            <div style="font-size: 0.9rem; color: #666; text-transform: uppercase; font-weight: 600; letter-spacing: 1px;">
                                Total Votes
                            </div>
                            <div style="font-size: 2.5rem; font-weight: 800; color: #667eea; margin-top: 5px;">
                                <%= c.getVoteCount() %>
                            </div>
                        </div>

                        <div style="padding: 10px; text-align: center; border-top: 1px solid #eee;">
                             <a href="EditCandidateServlet?id=<%= c.getCandidateId() %>" style="color: #ffc107; text-decoration: none; font-weight: bold; margin-right: 15px;">✏️ Edit</a>
                             <a href="DeleteCandidateServlet?id=<%= c.getCandidateId() %>" style="color: #dc3545; text-decoration: none; font-weight: bold;" onclick="return confirm('Are you sure? This deletes the candidate AND their votes.')">🗑️ Delete</a>
                        </div>

                    </div>
                    <% } %>
                </div>
            <% } %>
        </section>

        <section>
            <h2>📝 Pending Candidate Forms</h2>
            <p style="color: #666; margin-bottom: 20px;">Review forms submitted by appointed students. Check the photo and manifesto before approving.</p>
            
            <% if (pendingList.isEmpty()) { %>
                <div style="padding: 20px; text-align: center; background: #f8f9fa; border-radius: 10px; color: #888;">
                    No pending forms to review.
                </div>
            <% } else { %>
                <table>
                    <thead>
                        <tr>
                            <th>Photo</th>
                            <th>Student Name</th>
                            <th>Faculty</th>
                            <th>Manifesto</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for(CandidateBean c : pendingList) { %>
                        <tr>
                            <td><img src="<%= c.getImagePath() %>" class="candidate-thumb"></td>
                            <td><%= c.getName() %></td>
                            <td><%= c.getFaculty() %></td>
                            <td style="font-style: italic; color: #555;">"<%= c.getManifesto() %>"</td>
                            <td>
                                <a href="ApproveCandidateServlet?id=<%= c.getCandidateId() %>" class="btn-approve" onclick="return confirm('Approve this candidate?')">✅ Approve</a>
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
            <% } %>
        </section>

        <section>
            <h2>🔍 Appoint New Candidate</h2>
            <p style="color: #666; margin-bottom: 20px;">Search for a student to appoint as a candidate.</p>
            
            <form action="" method="GET" class="search-box">
                <input type="text" name="search" placeholder="Search by Student Name or ID..." value="<%= searchQuery != null ? searchQuery : "" %>">
                <button type="submit">Search</button>
            </form>

            <% if (studentList.isEmpty() && searchQuery != null) { %>
                <p style="color: #dc3545; background: #ffe6e6; padding: 15px; border-radius: 10px; border: 1px solid #f5c6cb;">
                    ❌ No eligible students found.
                </p>
            <% } else if (!studentList.isEmpty()) { %>
                <table>
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Name</th>
                            <th>Faculty</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for(UserBean s : studentList) { %>
                        <tr>
                            <td><%= s.getId() %></td>
                            <td><%= s.getName() %></td>
                            <td><%= s.getFaculty() %></td>
                            <td>
                                <form action="AppointCandidateServlet" method="POST">
                                    <input type="hidden" name="studentId" value="<%= s.getId() %>">
                                    <button type="submit" class="btn-appoint">Appoint</button>
                                </form>
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
            <% } %>
        </section>
    </main>
    
    <nav>
        <a href="LogoutServlet">Logout</a>
    </nav>
</body>
</html>