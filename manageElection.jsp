<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.sql.*"%>

<!DOCTYPE html>
<html>
<head>

<meta charset="UTF-8">

<title>Manage Elections</title>

<link rel="stylesheet" href="css/style.css">

<style>
nav{
    display:flex;
    justify-content:space-between;
    align-items:center;
    background:#4a4a4a;
    padding:15px 50px;
}

.logo-title{
    color:white;
    font-size:28px;
    font-weight:bold;
}

.nav-links{
    display:flex;
    align-items:center;
    gap:20px;
}

.nav-links a{
    color:white;
    text-decoration:none;
    padding:10px 20px;
    border-radius:25px;
    font-weight:bold;
    transition:0.3s;
}

.nav-links a:hover{
    background:#FF9933;
    color:white;
}

h1{

text-align:center;
color:white;
margin-bottom:30px;

}

table{

width:100%;
border-collapse:collapse;
background:white;
border-radius:15px;
overflow:hidden;

}

th{

background:#138808;
color:white;
padding:15px;

}

td{

padding:12px;
text-align:center;
border-bottom:1px solid #ddd;

}

.delete{

background:#d62828;
color:white;
padding:8px 18px;
text-decoration:none;
border-radius:6px;

}

.edit{

background:#ff9933;
color:white;
padding:8px 18px;
text-decoration:none;
border-radius:6px;

}

</style>

</head>

<body>

<nav>

    <div class="logo">
        <div class="logo-title">
            <b>Online Voting System</b>
        </div>
    </div>

    <div class="nav-links">
        <a href="adminDashboard.html">Dashboard</a>
        <a href="login.html">Logout</a>
    </div>

</nav>

<div class="container">

<h1>Manage Elections</h1>

<table>

<tr>

<th>ID</th>

<th>Election Name</th>

<th>Type</th>

<th>Constituency</th>

<th>Start Date</th>

<th>End Date</th>

<th>Status</th>

<th>Edit</th>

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

Statement st=con.createStatement();

ResultSet rs=st.executeQuery("select * from elections");

while(rs.next()){

%>

<tr>

<td><%=rs.getInt("election_id")%></td>

<td><%=rs.getString("election_name")%></td>

<td><%=rs.getString("election_type")%></td>

<td><%=rs.getString("constituency")%></td>

<td><%=rs.getString("start_date")%></td>

<td><%=rs.getString("end_date")%></td>

<td><%=rs.getString("status")%></td>

<td>

<a class="edit"

href="updateElection.jsp?id=<%=rs.getInt("election_id")%>">

Edit

</a>

</td>

<td>

<a class="delete"

href="deleteElection.jsp?id=<%=rs.getInt("election_id")%>"

onclick="return confirm('Delete this election?')">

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