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
    if (currentUser == null || !currentUser.getRole().equalsIgnoreCase("admin")) {
        response.sendRedirect("login.jsp");
        return;
    }

    VoteDAO voteDao = new VoteDAO();
    UserDAO userDao = new UserDAO();

    // 2. Handle Search Logic
    String searchQuery = request.getParameter("search");
    
    // Compatibility Fix: Use <UserBean> explicitly
    List<UserBean> studentList = new ArrayList<UserBean>();
    
    if(searchQuery != null && !searchQuery.trim().isEmpty()){
        studentList = userDao.searchStudents(searchQuery);
    }
    
    // 3. Fetch Pending Approvals (Status = 'SUBMITTED')
    List<CandidateBean> pendingList = voteDao.getPendingCandidates(); 
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Admin Dashboard</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); min-height: 100vh; padding: 20px; }
        header { text-align: center; padding: 30px; color: white; animation: fadeInDown 0.8s ease-out; }
        main { max-width: 1200px; margin: 0 auto; animation: fadeInUp 0.8s ease-out; }
        
        section { background: white; border-radius: 15px; padding: 30px; margin-bottom: 30px; box-shadow: 0 10px 30px rgba(0,0,0,0.2); }
        h2 { color: #333; border-bottom: 3px solid #667eea; padding-bottom: 10px; margin-bottom: 20px; }
        
        /* Search Box */
        .search-box { display: flex; gap: 10px; margin-bottom: 20px; }
        .search-box input { flex: 1; padding: 12px; border: 2px solid #ddd; border-radius: 8px; font-size: 1rem; }
        .search-box button { padding: 12px 25px; background: #667eea; color: white; border: none; border-radius: 8px; cursor: pointer; font-weight: bold; }

        /* Table Styles */
        table { width: 100%; border-collapse: collapse; margin-top: 10px; }
        th, td { padding: 15px; text-align: left; border-bottom: 1px solid #eee; vertical-align: middle; }
        th { background: #f8f9fa; color: #555; font-weight: 600; }
        
        /* Thumbnail Image in Table */
        .candidate-thumb { width: 60px; height: 60px; object-fit: cover; border-radius: 50%; border: 2px solid #667eea; }

        .btn-appoint { background: #28a745; color: white; padding: 10px 20px; border: none; border-radius: 6px; cursor: pointer; font-weight: 600; transition: 0.3s; }
        .btn-appoint:hover { background: #218838; transform: translateY(-2px); }
        
        .btn-approve { background: #007bff; color: white; padding: 8px 15px; text-decoration: none; border-radius: 5px; display: inline-block; font-weight: 600; }
        .btn-approve:hover { background: #0056b3; }
        
        @keyframes fadeInDown { from { opacity: 0; transform: translateY(-30px); } to { opacity: 1; transform: translateY(0); } }
        @keyframes fadeInUp { from { opacity: 0; transform: translateY(30px); } to { opacity: 1; transform: translateY(0); } }
    </style>
</head>
<body>
    <header>
        <h1>Admin Control Panel</h1>
        <p>Manage Elections & Appoint Candidates</p>
    </header>
    
    <main>
        <section>
            <h2>📝 Pending Candidate Forms</h2>
            <p style="color: #666; margin-bottom: 15px;">Review the forms submitted by appointed students. <strong>Check the photo and manifesto</strong> before approving.</p>
            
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
                            <th>Submitted Manifesto</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for(CandidateBean c : pendingList) { %>
                        <tr>
                            <td>
                                <img src="<%= c.getImagePath() %>" alt="Photo" class="candidate-thumb">
                            </td>
                            <td><%= c.getName() %></td>
                            <td><%= c.getFaculty() %></td>
                            <td style="font-style: italic; color: #555;">"<%= c.getManifesto() %>"</td>
                            <td>
                                <a href="ApproveCandidateServlet?id=<%= c.getCandidateId() %>" class="btn-approve">✅ Approve</a>
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
            <% } %>
        </section>

        <section>
            <h2>🔍 Appoint New Candidate</h2>
            <p style="color: #666; margin-bottom: 15px;">Search for a student to appoint. They will receive a notification to fill out their form.</p>
            
            <form action="" method="GET" class="search-box">
                <input type="text" name="search" placeholder="Search by Name or ID..." value="<%= searchQuery != null ? searchQuery : "" %>">
                <button type="submit">Search</button>
            </form>

            <% if (studentList.isEmpty() && searchQuery != null) { %>
                <p style="color: #dc3545; background: #ffe6e6; padding: 10px; border-radius: 5px;">No eligible students found (or they are already candidates).</p>
            <% } else if (!studentList.isEmpty()) { %>
                <table>
                    <thead>
                        <tr>
                            <th>Student ID</th>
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
                                <form action="AppointServlet" method="POST">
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
</body>
</html>