<%@ page import="java.sql.*" %>
<%@ page import="java.util.Base64" %>

<%

Integer voterId=(Integer)session.getAttribute("voter_id");

if(voterId==null){

    response.sendRedirect("login.html");
    return;

}

String face=request.getParameter("faceData");

if(face==null || face.equals("")){

    out.println("No face captured.");
    return;

}

face=face.substring(face.indexOf(",")+1);

byte[] imageBytes=Base64.getDecoder().decode(face);

Class.forName("com.mysql.cj.jdbc.Driver");

Connection con=DriverManager.getConnection(

"jdbc:mysql://localhost:3306/online_voting_system",

"root",

""

);

PreparedStatement ps=con.prepareStatement(

"INSERT INTO face_data(voter_id,face_image) VALUES(?,?)"

);

ps.setInt(1,voterId);

ps.setBytes(2,imageBytes);

ps.executeUpdate();

con.close();

response.sendRedirect("voterDashboard.jsp");

%>