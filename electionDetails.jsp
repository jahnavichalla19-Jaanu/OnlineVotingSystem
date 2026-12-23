<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%>

<%@ page import="java.sql.*"%>

<%
Integer voterId=(Integer)session.getAttribute("voter_id");

if(voterId==null){
    response.sendRedirect("login.html");
    return;
}
%>

<!DOCTYPE html>
<html>

<head>

<meta charset="UTF-8">

<title>Election Details</title>

<link rel="stylesheet"
href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.2/css/all.min.css">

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

font-size:30px;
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
font-weight:500;

}

.nav-links a:hover{

background:#FF9933;

}

.container{

width:95%;
margin:auto;
padding:40px;

}

.heading{

text-align:center;
margin-bottom:45px;

}

.heading h1{

font-size:42px;
color:white;

}

.heading p{

font-size:18px;
color:#f5f5f5;
margin-top:10px;

}

.cards{

display:grid;
grid-template-columns:repeat(auto-fit,minmax(360px,1fr));
gap:30px;

}

.card{

background:white;
border-radius:20px;
padding:28px;
box-shadow:0 8px 25px rgba(0,0,0,.3);
transition:.4s;

}

.card:hover{

transform:translateY(-8px);

}

.card h2{

color:#0D47A1;
margin-bottom:20px;

}

.info{

margin-bottom:12px;
font-size:17px;

}

.info b{

color:#0D47A1;

}

.status{

display:inline-block;
padding:10px 22px;
border-radius:25px;
color:white;
font-weight:bold;
margin-top:18px;

}

.active{

background:#138808;

}

.upcoming{

background:#FF9933;

}

.completed{

background:#d62828;

}

.voteBtn{

display:block;
margin-top:25px;
padding:14px;
text-align:center;
text-decoration:none;
background:#138808;
color:white;
border-radius:30px;
font-weight:bold;
transition:.3s;

}

.voteBtn:hover{

background:#0d6c06;

}

.disabled{

display:block;
margin-top:25px;
padding:14px;
text-align:center;
background:#999;
color:white;
border-radius:30px;
font-weight:bold;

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
        <a href="index.html">Home</a>
         <a href="voterDashboard.jsp">Dashboard</a>
        <a href="logout.jsp">Logout</a>
    </div>

</nav>
</nav>

<div class="container">

<div class="heading">

<h1>🗳 Election Details</h1>

<p>

View all upcoming, active and completed elections.

</p>

</div>

<div class="cards">
<%

try{

Class.forName("com.mysql.cj.jdbc.Driver");

Connection con = DriverManager.getConnection(
"jdbc:mysql://localhost:3306/online_voting_system",
"root",
""
);

Statement st = con.createStatement();

ResultSet rs = st.executeQuery("SELECT * FROM elections ORDER BY start_date DESC");

while(rs.next()){

String status = rs.getString("status");

%>

<div class="card">

<h2>

<i class="fa-solid fa-landmark"></i>

<%=rs.getString("election_name")%>

</h2>

<div class="info">

<b>Election ID :</b>

<%=rs.getInt("election_id")%>

</div>

<div class="info">

<b>Election Type :</b>

<%=rs.getString("election_type")%>

</div>

<div class="info">

<b>Constituency :</b>

<%=rs.getString("constituency")%>

</div>

<div class="info">

<b>Start Date :</b>

<%=rs.getString("start_date")%>

</div>

<div class="info">

<b>End Date :</b>

<%=rs.getString("end_date")%>

</div>

<%

if(status.equalsIgnoreCase("Active")){

%>

<div class="status active">

🟢 ACTIVE

</div>

<a class="voteBtn"

href="castVote.jsp?election_id=<%=rs.getInt("election_id")%>">

Cast Vote

</a>

<%

}else if(status.equalsIgnoreCase("Upcoming")){

%>

<div class="status upcoming">

🟡 UPCOMING

</div>

<div class="disabled">

Voting Not Started

</div>

<%

}else{

%>

<div class="status completed">

🔴 COMPLETED

</div>

<div class="disabled">

Voting Closed

</div>

<%

}

%>

</div>

<%

}

con.close();

}catch(Exception e){

%>

<h2 style="color:red;text-align:center;">

<%=e%>

</h2>

<%

}

%>
</div>

</div>

</body>

</html>