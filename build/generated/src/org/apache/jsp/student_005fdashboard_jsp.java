package org.apache.jsp;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.jsp.*;
import com.election.model.UserBean;
import com.election.model.CandidateBean;
import com.election.controller.VoteDAO;
import com.election.controller.UserDAO;
import java.util.List;
import java.util.ArrayList;

public final class student_005fdashboard_jsp extends org.apache.jasper.runtime.HttpJspBase
    implements org.apache.jasper.runtime.JspSourceDependent {

  private static final JspFactory _jspxFactory = JspFactory.getDefaultFactory();

  private static java.util.List<String> _jspx_dependants;

  private org.glassfish.jsp.api.ResourceInjector _jspx_resourceInjector;

  public java.util.List<String> getDependants() {
    return _jspx_dependants;
  }

  public void _jspService(HttpServletRequest request, HttpServletResponse response)
        throws java.io.IOException, ServletException {

    PageContext pageContext = null;
    HttpSession session = null;
    ServletContext application = null;
    ServletConfig config = null;
    JspWriter out = null;
    Object page = this;
    JspWriter _jspx_out = null;
    PageContext _jspx_page_context = null;

    try {
      response.setContentType("text/html;charset=UTF-8");
      pageContext = _jspxFactory.getPageContext(this, request, response,
      			null, true, 8192, true);
      _jspx_page_context = pageContext;
      application = pageContext.getServletContext();
      config = pageContext.getServletConfig();
      session = pageContext.getSession();
      out = pageContext.getOut();
      _jspx_out = out;
      _jspx_resourceInjector = (org.glassfish.jsp.api.ResourceInjector) application.getAttribute("com.sun.appserv.jsp.resource.injector");

      out.write("\n");
      out.write(" \n");
      out.write(" \n");
      out.write("\n");
      out.write("\n");
      out.write("\n");
      out.write("\n");
      out.write("\n");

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

      out.write("\n");
      out.write("\n");
      out.write("<!DOCTYPE html>\n");
      out.write("<html lang=\"en\">\n");
      out.write("<head>\n");
      out.write("    <meta charset=\"UTF-8\">\n");
      out.write("    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n");
      out.write("    <title>Admin Dashboard</title>\n");
      out.write("    <style>\n");
      out.write("        /* --- CORE STYLES --- */\n");
      out.write("        * { margin: 0; padding: 0; box-sizing: border-box; }\n");
      out.write("        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); min-height: 100vh; padding: 20px; }\n");
      out.write("        \n");
      out.write("        header { text-align: center; padding: 40px 20px; animation: fadeInDown 0.8s ease-out; }\n");
      out.write("        header h1 { color: white; font-size: 2.5rem; font-weight: 700; text-shadow: 2px 2px 4px rgba(0,0,0,0.2); margin-bottom: 15px; }\n");
      out.write("        header p { color: white; font-size: 1.1rem; opacity: 0.95; }\n");
      out.write("        \n");
      out.write("        main { max-width: 1200px; margin: 0 auto; animation: fadeInUp 0.8s ease-out; }\n");
      out.write("        \n");
      out.write("        section { background: white; border-radius: 20px; padding: 40px; box-shadow: 0 20px 60px rgba(0,0,0,0.3); margin-bottom: 30px; }\n");
      out.write("        \n");
      out.write("        h2 { color: #333; margin-bottom: 30px; font-size: 1.8rem; position: relative; padding-bottom: 15px; }\n");
      out.write("        h2::after { content: ''; position: absolute; bottom: 0; left: 0; width: 60px; height: 4px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border-radius: 2px; }\n");
      out.write("\n");
      out.write("        /* --- STATS CARDS --- */\n");
      out.write("        .stats-card { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 20px; margin-bottom: 30px; }\n");
      out.write("        .stat-item { background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%); padding: 25px; border-radius: 12px; text-align: center; border: 2px solid rgba(102, 126, 234, 0.2); }\n");
      out.write("        .stat-number { font-size: 2.5rem; font-weight: 700; color: #667eea; margin-bottom: 8px; }\n");
      out.write("        .stat-label { color: #555; font-size: 0.95rem; font-weight: 500; }\n");
      out.write("\n");
      out.write("        /* --- CANDIDATE GRID (Live Results) --- */\n");
      out.write("        .candidates-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap: 25px; margin-top: 30px; }\n");
      out.write("        \n");
      out.write("        .candidate-card { background: #fafafa; border-radius: 15px; overflow: hidden; box-shadow: 0 4px 15px rgba(0,0,0,0.1); transition: all 0.3s ease; border: 2px solid #e0e0e0; display: flex; flex-direction: column; }\n");
      out.write("        .candidate-card:hover { transform: translateY(-5px); box-shadow: 0 8px 25px rgba(102, 126, 234, 0.3); border-color: #667eea; }\n");
      out.write("\n");
      out.write("        .candidate-image { width: 100%; height: 250px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); display: flex; align-items: center; justify-content: center; overflow: hidden; }\n");
      out.write("        .candidate-image img { width: 100%; height: 100%; object-fit: cover; }\n");
      out.write("        \n");
      out.write("        .candidate-info { padding: 25px; flex-grow: 1; }\n");
      out.write("        .candidate-header { display: flex; justify-content: center; margin-bottom: 10px; }\n");
      out.write("        .candidate-name { font-size: 1.4rem; font-weight: 700; color: #333; }\n");
      out.write("        \n");
      out.write("        .slogan-section { background: #f8f9fa; padding: 15px; border-radius: 8px; text-align: center; border: 1px dashed #667eea; margin-top: 10px; }\n");
      out.write("        .slogan-text { font-size: 0.95rem; color: #555; font-style: italic; }\n");
      out.write("\n");
      out.write("        /* --- TABLES --- */\n");
      out.write("        table { width: 100%; border-collapse: separate; border-spacing: 0; margin-top: 10px; border-radius: 12px; overflow: hidden; border: 1px solid #e0e0e0; }\n");
      out.write("        th, td { padding: 18px; text-align: left; border-bottom: 1px solid #eee; }\n");
      out.write("        th { background: #f8f9fa; color: #555; font-weight: 700; text-transform: uppercase; font-size: 0.85rem; }\n");
      out.write("        \n");
      out.write("        .candidate-thumb { width: 50px; height: 50px; object-fit: cover; border-radius: 50%; border: 2px solid #667eea; }\n");
      out.write("\n");
      out.write("        /* --- FORM ELEMENTS --- */\n");
      out.write("        .search-box { display: flex; gap: 15px; margin-bottom: 25px; }\n");
      out.write("        .search-box input { flex: 1; padding: 15px; border: 2px solid #e0e0e0; border-radius: 10px; font-size: 1rem; }\n");
      out.write("        .search-box button { padding: 15px 30px; background: #667eea; color: white; border: none; border-radius: 10px; cursor: pointer; font-weight: 600; }\n");
      out.write("\n");
      out.write("        .btn-appoint { background: #28a745; color: white; padding: 8px 16px; border: none; border-radius: 6px; cursor: pointer; font-weight: 600; }\n");
      out.write("        .btn-approve { background: #007bff; color: white; padding: 8px 16px; text-decoration: none; border-radius: 6px; font-weight: 600; display: inline-block; }\n");
      out.write("\n");
      out.write("        /* --- ANIMATIONS --- */\n");
      out.write("        @keyframes fadeInDown { from { opacity: 0; transform: translateY(-30px); } to { opacity: 1; transform: translateY(0); } }\n");
      out.write("        @keyframes fadeInUp { from { opacity: 0; transform: translateY(30px); } to { opacity: 1; transform: translateY(0); } }\n");
      out.write("        \n");
      out.write("        nav { text-align: center; margin-top: 20px; }\n");
      out.write("        nav a { display: inline-block; padding: 12px 30px; background: white; color: #667eea; text-decoration: none; border-radius: 10px; font-weight: 600; }\n");
      out.write("    </style>\n");
      out.write("</head>\n");
      out.write("<body>\n");
      out.write("    <header>\n");
      out.write("        <h1>Admin Control Panel</h1>\n");
      out.write("        <p>Welcome, <strong>");
      out.print( currentUser.getName() );
      out.write("</strong>. Manage elections and view real-time results.</p>\n");
      out.write("    </header>\n");
      out.write("    \n");
      out.write("    <main>\n");
      out.write("        ");
 if(request.getAttribute("successMessage") != null) { 
      out.write("\n");
      out.write("            <div style=\"background: #d4edda; color: #155724; padding: 15px; border-radius: 10px; margin-bottom: 20px; text-align: center; border: 1px solid #c3e6cb;\">\n");
      out.write("                ");
      out.print( request.getAttribute("successMessage") );
      out.write("\n");
      out.write("            </div>\n");
      out.write("        ");
 } 
      out.write("\n");
      out.write("        ");
 if(request.getAttribute("errorMessage") != null) { 
      out.write("\n");
      out.write("            <div style=\"background: #f8d7da; color: #721c24; padding: 15px; border-radius: 10px; margin-bottom: 20px; text-align: center; border: 1px solid #f5c6cb;\">\n");
      out.write("                ");
      out.print( request.getAttribute("errorMessage") );
      out.write("\n");
      out.write("            </div>\n");
      out.write("        ");
 } 
      out.write("\n");
      out.write("\n");
      out.write("        <section>\n");
      out.write("            <h2>Current Election Overview</h2>\n");
      out.write("            <div class=\"stats-card\">\n");
      out.write("                <div class=\"stat-item\">\n");
      out.write("                    <div class=\"stat-number\">");
      out.print( totalVotes );
      out.write("</div>\n");
      out.write("                    <div class=\"stat-label\">Total Votes Cast</div>\n");
      out.write("                </div>\n");
      out.write("                <div class=\"stat-item\">\n");
      out.write("                    <div class=\"stat-number\">");
      out.print( approvedList.size() );
      out.write("</div>\n");
      out.write("                    <div class=\"stat-label\">Active Candidates</div>\n");
      out.write("                </div>\n");
      out.write("                <div class=\"stat-item\">\n");
      out.write("                    <div class=\"stat-number\">");
      out.print( pendingList.size() );
      out.write("</div>\n");
      out.write("                    <div class=\"stat-label\">Pending Approvals</div>\n");
      out.write("                </div>\n");
      out.write("            </div>\n");
      out.write("        </section>\n");
      out.write("\n");
      out.write("        <section>\n");
      out.write("            <h2>📊 Live Election Results</h2>\n");
      out.write("            <p style=\"color: #666; margin-bottom: 20px;\">Real-time vote counts for all active candidates.</p>\n");
      out.write("\n");
      out.write("            ");
 if (approvedList.isEmpty()) { 
      out.write("\n");
      out.write("                <div style=\"padding: 40px; text-align: center; background: #f8f9fa; border-radius: 12px; color: #888; border: 2px dashed #e0e0e0;\">\n");
      out.write("                    <h3>No active candidates yet.</h3>\n");
      out.write("                    <p>Go to the \"Pending Approvals\" section below to approve candidates.</p>\n");
      out.write("                </div>\n");
      out.write("            ");
 } else { 
      out.write("\n");
      out.write("            \n");
      out.write("                <div class=\"candidates-grid\">\n");
      out.write("                    ");
 for(CandidateBean c : approvedList) { 
      out.write("\n");
      out.write("                    <div class=\"candidate-card\">\n");
      out.write("                        \n");
      out.write("                        <div class=\"candidate-image\">\n");
      out.write("                            <img src=\"");
      out.print( (c.getImagePath() != null && !c.getImagePath().isEmpty()) ? c.getImagePath() : "picture/default.jpg" );
      out.write("\" alt=\"");
      out.print( c.getName() );
      out.write("\">\n");
      out.write("                        </div>\n");
      out.write("\n");
      out.write("                        <div class=\"candidate-info\">\n");
      out.write("                            <div class=\"candidate-header\">\n");
      out.write("                                <span class=\"candidate-name\">");
      out.print( c.getName() );
      out.write("</span>\n");
      out.write("                            </div>\n");
      out.write("                            \n");
      out.write("                            <div class=\"slogan-section\">\n");
      out.write("                                \"");
      out.print( c.getManifesto() );
      out.write("\"\n");
      out.write("                            </div>\n");
      out.write("                            \n");
      out.write("                            <div style=\"text-align: center; margin-top: 10px;\">\n");
      out.write("                                <span style=\"background: #e0e0e0; padding: 4px 10px; border-radius: 15px; font-size: 0.85rem; color: #555;\">\n");
      out.write("                                    ");
      out.print( c.getFaculty() != null ? c.getFaculty() : "FSKM" );
      out.write("\n");
      out.write("                                </span>\n");
      out.write("                            </div>\n");
      out.write("                        </div>\n");
      out.write("\n");
      out.write("                        <div style=\"background: #f1f3f5; padding: 15px; text-align: center; border-top: 2px solid #e0e0e0;\">\n");
      out.write("                            <div style=\"font-size: 0.9rem; color: #666; text-transform: uppercase; font-weight: 600; letter-spacing: 1px;\">\n");
      out.write("                                Total Votes\n");
      out.write("                            </div>\n");
      out.write("                            <div style=\"font-size: 2.5rem; font-weight: 800; color: #667eea; margin-top: 5px;\">\n");
      out.write("                                ");
      out.print( c.getVoteCount() );
      out.write("\n");
      out.write("                            </div>\n");
      out.write("                        </div>\n");
      out.write("\n");
      out.write("                        <div style=\"padding: 10px; text-align: center; border-top: 1px solid #eee;\">\n");
      out.write("                             <a href=\"EditCandidateServlet?id=");
      out.print( c.getCandidateId() );
      out.write("\" style=\"color: #ffc107; text-decoration: none; font-weight: bold; margin-right: 15px;\">✏️ Edit</a>\n");
      out.write("                             <a href=\"DeleteCandidateServlet?id=");
      out.print( c.getCandidateId() );
      out.write("\" style=\"color: #dc3545; text-decoration: none; font-weight: bold;\" onclick=\"return confirm('Are you sure? This deletes the candidate AND their votes.')\">🗑️ Delete</a>\n");
      out.write("                        </div>\n");
      out.write("\n");
      out.write("                    </div>\n");
      out.write("                    ");
 } 
      out.write("\n");
      out.write("                </div>\n");
      out.write("            ");
 } 
      out.write("\n");
      out.write("        </section>\n");
      out.write("\n");
      out.write("        <section>\n");
      out.write("            <h2>📝 Pending Candidate Forms</h2>\n");
      out.write("            <p style=\"color: #666; margin-bottom: 20px;\">Review forms submitted by appointed students. Check the photo and manifesto before approving.</p>\n");
      out.write("            \n");
      out.write("            ");
 if (pendingList.isEmpty()) { 
      out.write("\n");
      out.write("                <div style=\"padding: 20px; text-align: center; background: #f8f9fa; border-radius: 10px; color: #888;\">\n");
      out.write("                    No pending forms to review.\n");
      out.write("                </div>\n");
      out.write("            ");
 } else { 
      out.write("\n");
      out.write("                <table>\n");
      out.write("                    <thead>\n");
      out.write("                        <tr>\n");
      out.write("                            <th>Photo</th>\n");
      out.write("                            <th>Student Name</th>\n");
      out.write("                            <th>Faculty</th>\n");
      out.write("                            <th>Manifesto</th>\n");
      out.write("                            <th>Action</th>\n");
      out.write("                        </tr>\n");
      out.write("                    </thead>\n");
      out.write("                    <tbody>\n");
      out.write("                        ");
 for(CandidateBean c : pendingList) { 
      out.write("\n");
      out.write("                        <tr>\n");
      out.write("                            <td><img src=\"");
      out.print( c.getImagePath() );
      out.write("\" class=\"candidate-thumb\"></td>\n");
      out.write("                            <td>");
      out.print( c.getName() );
      out.write("</td>\n");
      out.write("                            <td>");
      out.print( c.getFaculty() );
      out.write("</td>\n");
      out.write("                            <td style=\"font-style: italic; color: #555;\">\"");
      out.print( c.getManifesto() );
      out.write("\"</td>\n");
      out.write("                            <td>\n");
      out.write("                                <a href=\"ApproveCandidateServlet?id=");
      out.print( c.getCandidateId() );
      out.write("\" class=\"btn-approve\" onclick=\"return confirm('Approve this candidate?')\">✅ Approve</a>\n");
      out.write("                            </td>\n");
      out.write("                        </tr>\n");
      out.write("                        ");
 } 
      out.write("\n");
      out.write("                    </tbody>\n");
      out.write("                </table>\n");
      out.write("            ");
 } 
      out.write("\n");
      out.write("        </section>\n");
      out.write("\n");
      out.write("        <section>\n");
      out.write("            <h2>🔍 Appoint New Candidate</h2>\n");
      out.write("            <p style=\"color: #666; margin-bottom: 20px;\">Search for a student to appoint as a candidate.</p>\n");
      out.write("            \n");
      out.write("            <form action=\"\" method=\"GET\" class=\"search-box\">\n");
      out.write("                <input type=\"text\" name=\"search\" placeholder=\"Search by Student Name or ID...\" value=\"");
      out.print( searchQuery != null ? searchQuery : "" );
      out.write("\">\n");
      out.write("                <button type=\"submit\">Search</button>\n");
      out.write("            </form>\n");
      out.write("\n");
      out.write("            ");
 if (studentList.isEmpty() && searchQuery != null) { 
      out.write("\n");
      out.write("                <p style=\"color: #dc3545; background: #ffe6e6; padding: 15px; border-radius: 10px; border: 1px solid #f5c6cb;\">\n");
      out.write("                    ❌ No eligible students found.\n");
      out.write("                </p>\n");
      out.write("            ");
 } else if (!studentList.isEmpty()) { 
      out.write("\n");
      out.write("                <table>\n");
      out.write("                    <thead>\n");
      out.write("                        <tr>\n");
      out.write("                            <th>ID</th>\n");
      out.write("                            <th>Name</th>\n");
      out.write("                            <th>Faculty</th>\n");
      out.write("                            <th>Action</th>\n");
      out.write("                        </tr>\n");
      out.write("                    </thead>\n");
      out.write("                    <tbody>\n");
      out.write("                        ");
 for(UserBean s : studentList) { 
      out.write("\n");
      out.write("                        <tr>\n");
      out.write("                            <td>");
      out.print( s.getId() );
      out.write("</td>\n");
      out.write("                            <td>");
      out.print( s.getName() );
      out.write("</td>\n");
      out.write("                            <td>");
      out.print( s.getFaculty() );
      out.write("</td>\n");
      out.write("                            <td>\n");
      out.write("                                <form action=\"AppointCandidateServlet\" method=\"POST\">\n");
      out.write("                                    <input type=\"hidden\" name=\"studentId\" value=\"");
      out.print( s.getId() );
      out.write("\">\n");
      out.write("                                    <button type=\"submit\" class=\"btn-appoint\">Appoint</button>\n");
      out.write("                                </form>\n");
      out.write("                            </td>\n");
      out.write("                        </tr>\n");
      out.write("                        ");
 } 
      out.write("\n");
      out.write("                    </tbody>\n");
      out.write("                </table>\n");
      out.write("            ");
 } 
      out.write("\n");
      out.write("        </section>\n");
      out.write("    </main>\n");
      out.write("    \n");
      out.write("    <nav>\n");
      out.write("        <a href=\"LogoutServlet\">Logout</a>\n");
      out.write("    </nav>\n");
      out.write("</body>\n");
      out.write("</html>");
    } catch (Throwable t) {
      if (!(t instanceof SkipPageException)){
        out = _jspx_out;
        if (out != null && out.getBufferSize() != 0)
          out.clearBuffer();
        if (_jspx_page_context != null) _jspx_page_context.handlePageException(t);
        else throw new ServletException(t);
      }
    } finally {
      _jspxFactory.releasePageContext(_jspx_page_context);
    }
  }
}
