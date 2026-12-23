<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%>

<%@ page import="java.sql.*"%>

<%
Integer voterId = (Integer)session.getAttribute("voter_id");

if(voterId == null){
    response.sendRedirect("login.html");
    return;
}
%>

<!DOCTYPE html>
<html>

<head>

<meta charset="UTF-8">

<title>My Profile</title>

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
width:700px;
margin:40px auto;
}

.card{
background:white;
border-radius:20px;
padding:35px;
box-shadow:0 10px 25px rgba(0,0,0,.3);
}

.profile-img{

width:140px;
height:140px;
border-radius:50%;
display:block;
margin:auto;
border:5px solid #138808;
object-fit:cover;

}

h1{
text-align:center;
margin:20px 0;
color:#0D47A1;
}

table{
width:100%;
border-collapse:collapse;
}

td{
padding:14px;
border-bottom:1px solid #ddd;
font-size:18px;
}

td:first-child{
font-weight:bold;
color:#0D47A1;
width:40%;
}

.back{

display:block;
margin-top:30px;
text-align:center;
padding:14px;
background:#138808;
color:white;
text-decoration:none;
border-radius:30px;
font-weight:bold;

}

.back:hover{

background:#FF9933;

}

.statusYes{

color:green;
font-weight:bold;

}
.profile-photo{

    width:170px;
    height:170px;
    border-radius:50%;
    object-fit:cover;
    border:6px solid #138808;
    display:block;
    margin:20px auto;
    box-shadow:0 8px 20px rgba(0,0,0,.3);

}

.statusNo{

color:red;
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
        <a href="registration.html">Registration</a>
    </div>

</nav>

<div class="container">

<div class="card">

<%

try{

Class.forName("com.mysql.cj.jdbc.Driver");

Connection con=DriverManager.getConnection(
"jdbc:mysql://localhost:3306/online_voting_system",
"root",
""
);

PreparedStatement ps=con.prepareStatement(
"SELECT * FROM voters WHERE voter_id=?"
);

ps.setInt(1,voterId);

ResultSet rs=ps.executeQuery();

if(rs.next()){

%>

<img
src="voterPhotos/<%=rs.getString("photo")%>"
class="profile-img"
onerror="this.src='voterPhotos/default.jpg'">

<h1>My Profile</h1>

<table>

<tr>
<td>Registration ID</td>
<td><%=rs.getString("registration_id")%></td>
</tr>

<tr>
<td>Full Name</td>
<td><%=rs.getString("full_name")%></td>
</tr>

<tr>
<td>Aadhaar Number</td>
<td><%=rs.getString("aadhaar_number")%></td>
</tr>

<tr>
<td>Gender</td>
<td><%=rs.getString("gender")%></td>
</tr>

<tr>
<td>Date of Birth</td>
<td><%=rs.getString("dob")%></td>
</tr>

<tr>
<td>Email</td>
<td><%=rs.getString("email")%></td>
</tr>

<tr>
<td>Mobile</td>
<td><%=rs.getString("mobile")%></td>
</tr>

<tr>
<td>Address</td>
<td><%=rs.getString("address")%></td>
</tr>

<tr>
<td>Constituency</td>
<td><%=rs.getString("constituency")%></td>
</tr>

<tr>
<td>Email Verified</td>

<td>

<%

if(rs.getInt("is_verified")==1){

%>

<span style="color:green;font-weight:bold;">
Verified
</span>

<%

}else{

%>

<span style="color:red;font-weight:bold;">
Not Verified
</span>

<%

}

%>

</td>

</tr>

<tr>

<td>Voting Status</td>

<td>

<%

if(rs.getInt("has_voted")==1){

%>

<span style="color:green;font-weight:bold;">
Already Voted
</span>

<%

}else{

%>

<span style="color:red;font-weight:bold;">
Not Yet Voted
</span>

<%

}

%>

</td>

</tr>

</table>

<%

}

con.close();

}catch(Exception e){

out.println("<h3>"+e+"</h3>");

}

%>

<a href="voterDashboard.jsp" class="back">

⬅ Back to Dashboard

</a>

</div>

</div>

</body>

</html>