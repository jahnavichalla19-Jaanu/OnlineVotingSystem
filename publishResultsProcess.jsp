<%@ page import="java.sql.*"%>

<%

String electionId=request.getParameter("election_id");

try{

Class.forName("com.mysql.cj.jdbc.Driver");

Connection con=DriverManager.getConnection(
"jdbc:mysql://localhost:3306/online_voting_system",
"root",
""
);

PreparedStatement ps=con.prepareStatement(
"UPDATE elections SET results_published=1 WHERE election_id=?"
);

ps.setInt(1,Integer.parseInt(electionId));

ps.executeUpdate();

con.close();

response.sendRedirect("publishResults.jsp");

}catch(Exception e){

out.println(e);

}

%>