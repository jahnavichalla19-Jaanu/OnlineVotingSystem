<%@page import="java.sql.*"%>

<%

String election_name=request.getParameter("election_name");

String election_type=request.getParameter("election_type");

String constituency=request.getParameter("constituency");

String start_date=request.getParameter("start_date");

String end_date=request.getParameter("end_date");

String status=request.getParameter("status");

try{

Class.forName("com.mysql.cj.jdbc.Driver");

Connection con=DriverManager.getConnection(

"jdbc:mysql://localhost:3306/online_voting_system",

"root",

""

);

PreparedStatement ps=con.prepareStatement(

"insert into elections(election_name,election_type,constituency,start_date,end_date,status) values(?,?,?,?,?,?)"

);

ps.setString(1,election_name);

ps.setString(2,election_type);

ps.setString(3,constituency);

ps.setString(4,start_date);

ps.setString(5,end_date);

ps.setString(6,status);

int i=ps.executeUpdate();

if(i>0){

%>

<!DOCTYPE html>

<html>

<head>

<title>Election Created</title>

<link rel="stylesheet" href="css/style.css">

<style>

.success{

width:600px;
margin:80px auto;
padding:40px;
text-align:center;
background:white;
border-radius:20px;
box-shadow:0 10px 30px rgba(0,0,0,.3);

}

.success h1{

color:green;

}

table{

width:100%;
margin-top:20px;
border-collapse:collapse;

}

table td{

padding:12px;
border:1px solid #ddd;

}

a{

display:inline-block;
margin-top:25px;
padding:12px 30px;
background:#138808;
color:white;
text-decoration:none;
border-radius:8px;

}

</style>

</head>

<body>

<div class="success">

<h1> Election Created Successfully</h1>

<table>

<tr>

<td><b>Election Name</b></td>

<td><%=election_name%></td>

</tr>

<tr>

<td><b>Election Type</b></td>

<td><%=election_type%></td>

</tr>

<tr>

<td><b>Constituency</b></td>

<td><%=constituency%></td>

</tr>

<tr>

<td><b>Start Date</b></td>

<td><%=start_date%></td>

</tr>

<tr>

<td><b>End Date</b></td>

<td><%=end_date%></td>

</tr>

<tr>

<td><b>Status</b></td>

<td><%=status%></td>

</tr>

</table>

<a href="adminDashboard.html">

Back to Dashboard

</a>

</div>

</body>

</html>

<%

}

else{

out.println("Election Creation Failed");

}

con.close();

}

catch(Exception e){

out.println(e);

}

%>