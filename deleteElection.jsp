<%@ page import="java.sql.*"%>

<%

int id=Integer.parseInt(request.getParameter("id"));

try{

Class.forName("com.mysql.cj.jdbc.Driver");

Connection con=DriverManager.getConnection(

"jdbc:mysql://localhost:3306/online_voting_system",

"root",

""

);

PreparedStatement ps=con.prepareStatement(

"delete from elections where election_id=?"

);

ps.setInt(1,id);

ps.executeUpdate();

con.close();

response.sendRedirect("manageElection.jsp");

}

catch(Exception e){

out.println(e);

}

%>