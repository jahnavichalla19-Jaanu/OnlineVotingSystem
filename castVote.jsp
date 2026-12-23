<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%>

<%@ page import="java.sql.*"%>

<%
if(session.getAttribute("voter_id")==null){
    response.sendRedirect("login.html");
    return;
}
%>

<!DOCTYPE html>
<html>
<head>

<meta charset="UTF-8">
<title>Cast Vote</title>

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
margin:35px auto;
}

.title{
text-align:center;
color:white;
margin-bottom:35px;
font-size:40px;
}

.cards{
display:grid;
grid-template-columns:repeat(auto-fit,minmax(320px,1fr));
gap:30px;
}

.card{

background:white;
border-radius:20px;
padding:25px;
text-align:center;
box-shadow:0 8px 20px rgba(0,0,0,.3);
transition:.3s;

}

.card:hover{
transform:translateY(-8px);
}

.photo{

width:140px;
height:140px;
border-radius:50%;
object-fit:cover;
border:5px solid #138808;

}

.symbol{

width:80px;
height:80px;
margin:15px auto;
display:block;
object-fit:contain;

}

.card h2{

margin-top:15px;
color:#0D47A1;

}

.party{

color:#FF9933;
font-size:22px;
margin:10px;

}

.info{

margin-top:10px;
font-size:17px;

}

.vote{

display:block;
margin-top:20px;
padding:14px;
background:#138808;
color:white;
text-decoration:none;
border-radius:30px;
font-weight:bold;
transition:.3s;

}

.vote:hover{

background:#FF9933;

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
    </div>

</nav>

<div class="container">

<h1 class="title">Cast Your Vote</h1>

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

ResultSet rs=st.executeQuery("SELECT * FROM candidates");

while(rs.next()){

%>

<div class="card">

<img class="photo"

src="candidatePhotos/<%=rs.getString("photo")%>"

onerror="this.src='candidatePhotos/default.jpg'">

<h2><%=rs.getString("full_name")%></h2>

<p class="party"><%=rs.getString("party_name")%></p>

<img class="symbol"

src="partySymbols/<%=rs.getString("party_symbol")%>"

onerror="this.src='partySymbols/default.png'">

<div class="info">

<b>Qualification</b><br>

<%=rs.getString("qualification")%>

</div>

<br>

<div class="info">

<b>Constituency</b><br>

<%=rs.getString("constituency")%>

</div>

<a class="vote"

href="castVoteProcess.jsp?candidate_id=<%=rs.getInt("candidate_id")%>">

Vote

</a>

</div>

<%

}

con.close();

}catch(Exception e){

out.println("<h2>"+e+"</h2>");

}

%>

</div>

</div>

</body>
</html>