<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%>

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
<title>Voter Dashboard</title>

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

/* ---------- Navigation ---------- */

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
padding:10px 22px;
margin-left:15px;
border-radius:30px;
transition:.3s;
font-weight:500;
}

.nav-links a:hover{
background:#FF9933;
}

/* ---------- Dashboard ---------- */

.dashboard{
padding:40px;
}

.welcome{
text-align:center;
margin-bottom:40px;
color:white;
}

.welcome h1{
font-size:42px;
margin-bottom:10px;
}

.welcome p{
font-size:18px;
}

/* ---------- Cards ---------- */

.card-container{
display:grid;
grid-template-columns:repeat(auto-fit,minmax(260px,1fr));
gap:25px;
}

.card{
background:rgba(255,255,255,.15);
backdrop-filter:blur(12px);
border-radius:20px;
padding:30px;
text-align:center;
transition:.4s;
box-shadow:0 8px 25px rgba(0,0,0,.35);
}

.card:hover{
transform:translateY(-8px);
}

.card i{
font-size:55px;
color:#FF9933;
margin-bottom:20px;
}

.card h2{
color:white;
margin-bottom:15px;
}

.card p{
color:#f2f2f2;
margin-bottom:20px;
}

.card a{
display:inline-block;
padding:12px 28px;
background:#138808;
color:white;
text-decoration:none;
border-radius:30px;
font-weight:bold;
transition:.3s;
}

.card a:hover{
background:#FF9933;
}

.logout{
background:#d62828 !important;
}

.logout:hover{
background:#a00000 !important;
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
        <a href="registration.html">Registration</a>
    </div>

</nav>
<div class="dashboard">

<div class="welcome">

<h1>🗳️ Voter Dashboard</h1>

<p>Welcome to the Online Voting System</p>

</div>

<div class="card-container">

<div class="card">

<i class="fa-solid fa-user"></i>

<h2>View Profile</h2>

<p>View your voter registration details.</p>

<a href="viewProfile.jsp">Open</a>

</div>

<div class="card">

<i class="fa-solid fa-check-to-slot"></i>

<h2>Cast Vote</h2>

<p>Vote securely for your preferred candidate.</p>

<a href="castVote.jsp">Vote Now</a>

</div>

<div class="card">

<i class="fa-solid fa-calendar-days"></i>

<h2>Election Details</h2>

<p>View upcoming, active and completed elections.</p>

<a href="electionDetails.jsp">Open</a>

</div>



<div class="card">

<i class="fa-solid fa-clock-rotate-left"></i>

<h2>Voting History</h2>

<p>See your previous voting activities.</p>

<a href="votingHistory.jsp">Open</a>

</div>

<div class="card">

<i class="fa-solid fa-right-from-bracket"></i>

<h2>Logout</h2>

<p>Exit your account securely.</p>

<a href="login.html" class="logout">Logout</a>

</div>

</div>

</div>

</body>
</html>