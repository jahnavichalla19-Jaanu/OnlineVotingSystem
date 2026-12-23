<%@ page import="java.sql.*" %>

<!DOCTYPE html>
<html>
<head>

<meta charset="UTF-8">

<title>Audit Logs</title>

<link rel="stylesheet" href="css/style.css">

<style>

.container{
    width:95%;
    margin:30px auto;
}
nav{
    display:flex;
    justify-content:space-between;
    align-items:center;
    padding:15px 50px;
    background:#0b3d91;
}

.nav-links{
    display:flex;
    gap:20px;
}

.nav-links a{
    color:white;
    text-decoration:none;
    font-weight:bold;
}

.logo-title{
    color:white;
}
.title{
    text-align:center;
    color:white;
    margin-bottom:30px;
}

.section{
    background:rgba(255,255,255,.12);
    backdrop-filter:blur(10px);
    border-radius:20px;
    padding:25px;
    margin-bottom:35px;
    box-shadow:0 8px 20px rgba(0,0,0,.3);
}

.section h2{
    color:#FF9933;
    margin-bottom:20px;
}

table{
    width:100%;
    border-collapse:collapse;
    background:white;
    border-radius:10px;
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
    color:black;
}

.back{
    display:inline-block;
    padding:12px 25px;
    background:#138808;
    color:white;
    text-decoration:none;
    border-radius:30px;
    font-weight:bold;
}

</style>

</head>

<body>

<nav>

    <div class="logo-box">

        <div class="logo-text">
            <div class="logo-title" style="font-size: x-large;"><b>Online Voting System</b></div>

        </div>

    </div>

    <div class="nav-links">
        <a href="index.html">Home</a>
        <a href="registration.html">Registration</a>
    </div>

</nav>

<div class="container">

<h1 class="title">Audit Logs</h1>

<%

Class.forName("com.mysql.cj.jdbc.Driver");

Connection con=DriverManager.getConnection(
"jdbc:mysql://localhost:3306/online_voting_system",
"root",
""
);

%>

<!-- ================= REGISTERED VOTERS ================= -->

<div class="section">

<h2>Registered Voters</h2>

<table>

<tr>
<th>Voter ID</th>
<th>Name</th>
<th>Constituency</th>
<th>Registered On</th>
</tr>

<%

Statement st1=con.createStatement();

ResultSet rs1=st1.executeQuery(
"SELECT voter_id,full_name,constituency,created_at FROM voters ORDER BY created_at DESC");

while(rs1.next()){

%>

<tr>

<td><%=rs1.getInt("voter_id")%></td>

<td><%=rs1.getString("full_name")%></td>

<td><%=rs1.getString("constituency")%></td>

<td><%=rs1.getTimestamp("created_at")%></td>

</tr>

<%

}

%>

</table>

</div>

<!-- ================= CANDIDATES ================= -->

<div class="section">

<h2>Registered Candidates</h2>

<table>

<tr>

<th>Candidate ID</th>
<th>Name</th>
<th>Party</th>
<th>Constituency</th>

</tr>

<%

Statement st2=con.createStatement();

ResultSet rs2=st2.executeQuery(
"SELECT candidate_id,full_name,party_name,constituency FROM candidates");

while(rs2.next()){

%>

<tr>

<td><%=rs2.getInt("candidate_id")%></td>

<td><%=rs2.getString("full_name")%></td>

<td><%=rs2.getString("party_name")%></td>

<td><%=rs2.getString("constituency")%></td>

</tr>

<%

}

%>

</table>

</div>

<!-- ================= VOTES ================= -->

<div class="section">

<h2>Voting History</h2>

<table>

<tr>

<th>Vote ID</th>
<th>Voter ID</th>
<th>Candidate ID</th>
<th>Election ID</th>
<th>Vote Time</th>

</tr>

<%

try{

Statement st3=con.createStatement();

ResultSet rs3=st3.executeQuery(
"SELECT vote_id,voter_id,candidate_id,election_id,vote_time FROM votes ORDER BY vote_time DESC");

while(rs3.next()){

%>

<tr>

<td><%=rs3.getInt("vote_id")%></td>

<td><%=rs3.getInt("voter_id")%></td>

<td><%=rs3.getInt("candidate_id")%></td>

<td><%=rs3.getInt("election_id")%></td>

<td><%=rs3.getTimestamp("vote_time")%></td>

</tr>

<%

}

}catch(Exception e){

%>

<tr>

<td colspan="5">

Your votes table does not contain a <b>vote_time</b> column.

</td>

</tr>

<%

}

con.close();

%>

</table>

</div>

<a href="adminDashboard.html" class="back">Back to Dashboard</a>

</div>

</body>
</html>