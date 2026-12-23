<!DOCTYPE html>
<html>
<head>

<meta charset="UTF-8">
<title>OTP Verification</title>

<link rel="stylesheet" href="css/style.css">

<style>

body{
    background:#8f8f8f;
}

.card{
    width:450px;
    margin:120px auto;
    background:rgba(255,255,255,.12);
    backdrop-filter:blur(12px);
    border-radius:20px;
    padding:35px;
    text-align:center;
    box-shadow:0 15px 35px rgba(0,0,0,.3);
}

.card h1{
    color:white;
    margin-bottom:20px;
}

.card p{
    color:white;
    margin-bottom:20px;
}

.card input{
    width:100%;
    padding:14px;
    border:none;
    border-radius:10px;
    margin-bottom:20px;
    font-size:18px;
}

.card button{
    width:100%;
    padding:14px;
    border:none;
    border-radius:30px;
    background:#138808;
    color:white;
    font-size:18px;
    font-weight:bold;
    cursor:pointer;
}

.card button:hover{
    background:#0d6d06;
}

</style>

</head>

<body>

<nav>
<div class="card">

<%

if(request.getParameter("resent")!=null){

%>

<p style="color:lime;font-weight:bold;">

✓ A new OTP has been sent to your email.

</p>

<%

}

%>

<h1>Email OTP Verification</h1>

<p>
An OTP has been sent to your registered email address.
</p>

<!-- Verify OTP Form -->

<form action="verifyOTP.jsp" method="post">

<input type="text"
       name="otp"
       placeholder="Enter 6-digit OTP"
       required>

<button type="submit">
Verify OTP
</button>

</form>

<br>

<!-- Resend OTP Form -->

<form action="resendOTP.jsp" method="post">

<button type="submit">
Resend OTP
</button>

</form>

</div>

</body>
</html>