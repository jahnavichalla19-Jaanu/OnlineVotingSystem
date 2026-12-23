<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%>

<%@ page import="java.sql.*"%>

<!DOCTYPE html>
<html>

<head>

<meta charset="UTF-8">

<title>Publish Election Results</title>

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
width:95%;
margin:40px auto;
}

h1{
text-align:center;
color:white;
margin-bottom:35px;
}

.cards{
display:grid;
grid-template-columns:repeat(auto-fit,minmax(340px,1fr));
gap:25px;
}

.card{
background:white;
padding:25px;
border-radius:20px;
box-shadow:0 8px 20px rgba(0,0,0,.3);
transition:.3s;
}

.card:hover{
transform:translateY(-8px);
}

.card h2{
color:#0D47A1;
margin-bottom:15px;
}

.card p{
margin:10px 0;
font-size:17px;
}

.status{
display:inline-block;
padding:8px 18px;
border-radius:20px;
font-weight:bold;
color:white;
margin-top:10px;
}

.completed{
background:#138808;
}

.active{
background:#FF9933;
}

.publishBtn{

display:block;
margin-top:20px;
text-align:center;
padding:12px;
background:#138808;
color:white;
text-decoration:none;
border-radius:30px;
font-weight:bold;

}

.publishBtn:hover{

background:#0b6b05;

}

.disabled{

display:block;
margin-top:20px;
text-align:center;
padding:12px;
background:#999;
color:white;
border-radius:30px;
font-weight:bold;

}

.back{

display:inline-block;
margin-top:35px;
padding:12px 30px;
background:#0D47A1;
color:white;
text-decoration:none;
border-radius:30px;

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
         <a href="adminDashboard.html">Dashboard</a>
        <a href="login.html">Login</a>
    </div>

</nav>
<div class="container">

<h1>📢 Publish Election Results</h1>

<div class="cards">

<%

try{

Class.forName("com.mysql.cj.jdbc.Driver");

Connection con=DriverManager.getConnection(
"jdbc:mysql://localhost:3306/online_voting_system",
"root",
""
);

Statement st=con.createStatement();

ResultSet rs=st.executeQuery("SELECT * FROM elections");

while(rs.next()){

%>

<div class="card">

<h2>

<%=rs.getString("election_name")%>

</h2>

<p>

<b>Election ID :</b>

<%=rs.getInt("election_id")%>

</p>

<p>

<b>Election Type :</b>

<%=rs.getString("election_type")%>

</p>

<p>

<b>Constituency :</b>

<%=rs.getString("constituency")%>

</p>

<p>

<b>Status :</b>

<%=rs.getString("status")%>

</p>

<%

if(rs.getInt("results_published")==1){

%>

<span class="status completed">

✅ Results Published

</span>

<div class="disabled">

Already Published

</div>

<%

}else{

if(rs.getString("status").equalsIgnoreCase("Completed")){

%>

<a class="publishBtn"

href="publishResultsProcess.jsp?election_id=<%=rs.getInt("election_id")%>">

Publish Results

</a>

<%

}else{

%>

<span class="status active">

Voting Still Running

</span>

<div class="disabled">

Cannot Publish

</div>

<%

}

}

%>

</div>

<%

}

con.close();

}catch(Exception e){

out.println("<h2>"+e+"</h2>");

}

%>

</div>

<center>

<a class="back"

href="adminDashboard.html">

⬅ Back to Dashboard

</a>

</center>

</div>

</body>

</html>