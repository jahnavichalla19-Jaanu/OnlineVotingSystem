<!DOCTYPE html>
<html>
<head>

<meta charset="UTF-8">

<title>Vote Successful</title>

<link rel="stylesheet" href="css/style.css">
<style>

*{
    margin:0;
    padding:0;
    box-sizing:border-box;
    font-family:'Segoe UI',sans-serif;
}

body{
    background:#8f8f8f;      /* Plain grey background */
    height:100vh;
    display:flex;
    justify-content:center;
    align-items:center;
}

.card{
    width:550px;
    background:rgba(255,255,255,.12);
    backdrop-filter:blur(10px);
    border-radius:20px;
    padding:40px;
    text-align:center;
    box-shadow:0 15px 35px rgba(0,0,0,.3);
}

.icon{
    font-size:70px;
    margin-bottom:15px;
}

h1{
    color:#ff3b3b;
    font-size:42px;
    margin-bottom:20px;
}

p{
    color:white;
    font-size:22px;
    line-height:35px;
    margin-bottom:15px;
}

.btn{
    display:block;
    width:100%;
    padding:15px;
    margin-top:25px;
    background:#138808;
    color:white;
    text-decoration:none;
    border-radius:40px;
    font-size:20px;
    font-weight:bold;
    transition:.3s;
}

.btn:hover{
    background:#0d6e06;
}

</style>

</head>
<body>

<div class="card">

<div class="icon"></div>

<h1 style="color:#138808;">Vote Cast Successfully</h1>

<p>Your vote has been securely recorded.</p>

<p>Thank you for participating in the election.</p>

<p>You cannot vote again in this election.</p>

<a href="login.html" class="btn">
Logout
</a>

</div>

</body>