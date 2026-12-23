<%@ page language="java" contentType="text/html;charset=UTF-8" %>
<%@ page import="java.sql.*" %>

<%
Integer voterId = (Integer)session.getAttribute("voter_id");

if(voterId==null){
    response.sendRedirect("login.html");
    return;
}
%>

<!DOCTYPE html>
<html>
<head>

<meta charset="UTF-8">

<title>Voting History</title>

<style>

*{
margin:0;
padding:0;
box-sizing:border-box;
font-family:Poppins,sans-serif;
}

body{
background:#9c9c9c;
}

nav{
display:flex;
justify-content:space-between;
align-items:center;
padding:20px 60px;
background:#3f3f3f;
}

.logo{
font-size:28px;
font-weight:bold;
color:white;
}

.logo span{
color:#FF9933;
}

.nav-links a{
color:white;
text-decoration:none;
margin-left:20px;
padding:10px 22px;
border-radius:30px;
transition:.3s;
}

.nav-links a:hover{
background:#FF9933;
}

.container{

width:90%;
margin:40px auto;
background:white;
padding:30px;
border-radius:20px;
box-shadow:0 10px 25px rgba(0,0,0,.3);

}

h1{

text-align:center;
margin-bottom:30px;
color:#0D47A1;

}

table{

width:100%;
border-collapse:collapse;

}

th{

background:#138808;
color:white;
padding:15px;

}

td{

padding:14px;
border-bottom:1px solid #ddd;
text-align:center;

}

tr:hover{

background:#f5f5f5;

}

.status{

background:#138808;
color:white;
padding:6px 15px;
border-radius:20px;

}

</style>

</head>

<body>
<nav>

    <div class="logo-box">

        <div class="logo-text">
                        <div class="logo-title" style="color: #f2f2f2; font-size: x-large;"><b>Online Voting System</b></div>
        </div>

    </div>

    <div class="nav-links">
         <a href="voterDashboard.jsp">Dashboard</a>
        <a href="logout.jsp">Logout</a>
    </div>

</nav>

<div class="container">

<h1>Voting History</h1>

<table>

<tr>

<th>Election</th>

<th>Candidate</th>

<th>Party</th>

<th>Constituency</th>

<th>Your Address</th>

<th>Date & Time</th>

<th>Status</th>

</tr>

<%

try{

Class.forName("com.mysql.cj.jdbc.Driver");

Connection con=DriverManager.getConnection(
"jdbc:mysql://localhost:3306/online_voting_system",
"root",
""
);

PreparedStatement ps=con.prepareStatement(

"SELECT e.election_name,c.full_name,c.party_name,"+
"c.constituency,v.address,vt.vote_time "+
"FROM votes vt "+
"JOIN candidates c ON vt.candidate_id=c.candidate_id "+
"JOIN elections e ON vt.election_id=e.election_id "+
"JOIN voters v ON vt.voter_id=v.voter_id "+
"WHERE vt.voter_id=?"

);

ps.setInt(1,voterId);

ResultSet rs=ps.executeQuery();

boolean found=false;

while(rs.next()){

found=true;

%>

<tr>

<td><%=rs.getString("election_name")%></td>

<td><%=rs.getString("full_name")%></td>

<td><%=rs.getString("party_name")%></td>

<td><%=rs.getString("constituency")%></td>

<td><%=rs.getString("address")%></td>

<td><%=rs.getTimestamp("vote_time")%></td>

<td>

<span class="status">

Vote Cast Successfully

</span>

</td>

</tr>

<%

}

if(!found){

%>

<tr>

<td colspan="7">

<h3>No Voting History Found</h3>

</td>

</tr>

<%

}

con.close();

}catch(Exception e){

out.println("<h3>"+e+"</h3>");

}

%>

</table>

</div>

</body>
</html>