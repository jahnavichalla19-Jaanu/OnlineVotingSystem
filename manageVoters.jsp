<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.sql.*"%>

<!DOCTYPE html>
<html>
<head>

<meta charset="UTF-8">

<title>Manage Voters</title>

<link rel="stylesheet" href="css/style.css">

<style>

.container{
width:95%;
margin:40px auto;
}

h1{
text-align:center;
color:white;
margin-bottom:30px;
}

.search-box{
text-align:center;
margin-bottom:20px;
}

.search-box input{
padding:12px;
width:300px;
border-radius:8px;
border:none;
}

.search-box button{
padding:12px 20px;
background:#138808;
color:white;
border:none;
border-radius:8px;
cursor:pointer;
}

table{
width:100%;
background:white;
border-collapse:collapse;
border-radius:15px;
overflow:hidden;
}

th{
background:#138808;
color:white;
padding:14px;
}

td{
padding:12px;
text-align:center;
border-bottom:1px solid #ddd;
}

.delete{
background:#d62828;
padding:8px 18px;
color:white;
text-decoration:none;
border-radius:6px;
}

</style>

</head>

<body>

<nav>

<div class="logo">

            <div class="logo-title" style="font-size: x-large;"><b>Online Voting System</b></div>
<div class="nav-links">

<a href="adminDashboard.html">Dashboard</a>

<a href="login.html">Logout</a>

</div>

</nav>

<div class="container">

<h1>Manage Voters</h1>

<div class="search-box">

<form method="get">

<input
type="text"
name="search"
placeholder="Registration ID">

<button type="submit">

Search

</button>

</form>

</div>

<table>

<tr>

<th>ID</th>

<th>Registration ID</th>

<th>Name</th>

<th>Aadhaar</th>

<th>Mobile</th>

<th>Email</th>

<th>Constituency</th>

<th>Verified</th>

<th>Voted</th>

<th>Delete</th>

</tr>

<%

try{

Class.forName("com.mysql.cj.jdbc.Driver");

Connection con=DriverManager.getConnection(

"jdbc:mysql://localhost:3306/online_voting_system",

"root",

""

);

String search=request.getParameter("search");

PreparedStatement ps;

if(search!=null && !search.trim().equals("")){

ps=con.prepareStatement(

"SELECT * FROM voters WHERE registration_id=?"

);

ps.setString(1,search);

}else{

ps=con.prepareStatement(

"SELECT * FROM voters"

);

}

ResultSet rs=ps.executeQuery();

while(rs.next()){

%>

<tr>

<td><%=rs.getInt("voter_id")%></td>

<td><%=rs.getString("registration_id")%></td>

<td><%=rs.getString("full_name")%></td>

<td><%=rs.getString("aadhaar_number")%></td>

<td><%=rs.getString("mobile")%></td>

<td><%=rs.getString("email")%></td>

<td><%=rs.getString("constituency")%></td>

<td>

<%= rs.getBoolean("is_verified") ? "Yes" : "No" %>

</td>

<td>

<%= rs.getBoolean("has_voted") ? "Yes" : "No" %>

</td>

<td>

<a class="delete"

href="deleteVoter.jsp?id=<%=rs.getInt("voter_id")%>"

onclick="return confirm('Delete this voter?');">

Delete

</a>

</td>

</tr>

<%

}

con.close();

}

catch(Exception e){

out.println(e);

}

%>

</table>

</div>

</body>
</html>