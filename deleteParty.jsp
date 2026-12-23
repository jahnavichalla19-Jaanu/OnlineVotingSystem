<%@ page import="java.sql.*"%>

<%

int id=Integer.parseInt(request.getParameter("id"));

Class.forName("com.mysql.cj.jdbc.Driver");

Connection con=DriverManager.getConnection(

"jdbc:mysql://localhost:3306/online_voting_system",

"root",

""

);

PreparedStatement ps=con.prepareStatement(

"DELETE FROM parties WHERE party_id=?"

);

ps.setInt(1,id);

ps.executeUpdate();

con.close();

response.sendRedirect("manageParties.jsp");

%>