<%@ page import="com.enterprise.todoapp.util.DBConnection" %>
<%@ page import="java.sql.Connection" %>
<%@ page import="java.sql.SQLException" %>
<html><body>
<h2>DB Test</h2>
<%
    try (Connection conn = DBConnection.getConnection()) {
        out.println("Connection OK: " + (conn != null && !conn.isClosed()));
    } catch (SQLException e) {
        out.println("Connection failed: " + e.getMessage());
        out.println("<pre>");
        java.io.StringWriter sw = new java.io.StringWriter();
        e.printStackTrace(new java.io.PrintWriter(sw));
        out.println(sw.toString());
        out.println("</pre>");
    }
%>
</body></html>
