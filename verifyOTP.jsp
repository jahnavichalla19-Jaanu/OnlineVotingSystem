<%@ page language="java" contentType="text/html; charset=UTF-8"
pageEncoding="UTF-8"%>

<%
String enteredOTP = request.getParameter("otp");

// Check if OTP exists
Object otpObj = session.getAttribute("otp");

if(otpObj == null){
    response.sendRedirect("login.html");
    return;
}

// Check OTP generation time
Long otpTime = (Long)session.getAttribute("otpTime");

if(otpTime == null){
    response.sendRedirect("login.html");
    return;
}

// OTP expires after 2 minutes
long currentTime = System.currentTimeMillis();

if(currentTime - otpTime > 120000){

    session.invalidate();

%>

<script>

alert("OTP Expired! Please login again.");

location="login.html";

</script>

<%

return;

}

// Get entered OTP
String originalOTP = otpObj.toString();

// Verify OTP
if(originalOTP.equals(enteredOTP)){

    // Clear OTP session values
    session.removeAttribute("otp");
    session.removeAttribute("otpTime");
    session.removeAttribute("otpAttempts");

    response.sendRedirect("voterDashboard.jsp");

}else{

    Integer attempts = (Integer)session.getAttribute("otpAttempts");

    if(attempts == null){
        attempts = 0;
    }

    attempts++;

    session.setAttribute("otpAttempts", attempts);

    if(attempts >= 3){

        session.invalidate();

%>

<script>

alert("Maximum OTP attempts exceeded.\nPlease login again.");

location="login.html";

</script>

<%

    return;

    }

    int remaining = 3 - attempts;

%>

<!DOCTYPE html>

<html>

<head>

<meta charset="UTF-8">

<title>Invalid OTP</title>

<style>

*{
margin:0;
padding:0;
box-sizing:border-box;
font-family:Poppins,sans-serif;
}

body{
background:#8f8f8f;
display:flex;
justify-content:center;
align-items:center;
height:100vh;
}

.card{

width:450px;
background:white;
padding:40px;
border-radius:20px;
text-align:center;
box-shadow:0 10px 25px rgba(0,0,0,.3);

}

h1{

color:#d62828;
margin-bottom:20px;

}

p{

font-size:18px;
margin-bottom:15px;

}

a{

display:inline-block;
margin-top:20px;
padding:12px 30px;
background:#138808;
color:white;
text-decoration:none;
border-radius:30px;
font-weight:bold;

}

a:hover{

background:#FF9933;

}

</style>

</head>

<body>

<div class="card">

<h1>Invalid OTP</h1>

<p>The OTP you entered is incorrect.</p>

<p><b>Remaining Attempts : <%= remaining %></b></p>

<a href="otp.jsp">
Try Again
</a>

</div>

</body>

</html>

<%

}

%>