<%@ page import="java.sql.*, util.MetricsUtil" %>
<%
Integer voterId = (Integer) session.getAttribute("voter_id");

if(voterId == null){
    response.sendRedirect("login.html");
    return;
}

String candidateParam = request.getParameter("candidate_id");

if(candidateParam == null){
    response.sendRedirect("castVote.jsp");
    return;
}

int candidateId = Integer.parseInt(candidateParam);

try{

    Class.forName("com.mysql.cj.jdbc.Driver");

    Connection con = DriverManager.getConnection(
        "jdbc:mysql://localhost:3306/online_voting_system",
        "root",
        ""
    );

    // Get election id of selected candidate

    PreparedStatement ps1 = con.prepareStatement(
        "SELECT election_id FROM candidates WHERE candidate_id=?"
    );

    ps1.setInt(1, candidateId);

    ResultSet rs = ps1.executeQuery();

    if(!rs.next()){

        out.println("<h2>Candidate Not Found</h2>");
        con.close();
        return;

    }

    int electionId = rs.getInt("election_id");

    // Check already voted

    PreparedStatement ps2 = con.prepareStatement(
        "SELECT * FROM votes WHERE voter_id=? AND election_id=?"
    );

    ps2.setInt(1, voterId);
    ps2.setInt(2, electionId);

    ResultSet rs2 = ps2.executeQuery();

    if(rs2.next()){

%>

<!DOCTYPE html>
<html>

<head>

<title>Already Voted</title>

<style>

body{

font-family:Poppins,sans-serif;
background:#9c9c9c;
display:flex;
justify-content:center;
align-items:center;
height:100vh;

}

.card{

background:white;
padding:40px;
border-radius:20px;
width:450px;
text-align:center;
box-shadow:0 10px 25px rgba(0,0,0,.3);

}

h1{

color:red;
margin-bottom:20px;

}

p{

font-size:18px;
margin-bottom:20px;

}

a{

display:inline-block;
padding:12px 25px;
background:#138808;
color:white;
text-decoration:none;
border-radius:30px;

}

a:hover{

background:#FF9933;

}

</style>

</head>

<body>

<div class="card">

<h1>Already Voted!</h1>

<p>You have already cast your vote in this election.</p>

<a href="voterDashboard.jsp">
Back to Dashboard
</a>

</div>

</body>

</html>

<%

    }else{

        // Save vote

        PreparedStatement ps3 = con.prepareStatement(
            "INSERT INTO votes(voter_id,candidate_id,election_id) VALUES(?,?,?)"
        );

        ps3.setInt(1,voterId);
        ps3.setInt(2,candidateId);
        ps3.setInt(3,electionId);

        ps3.executeUpdate();
        MetricsUtil.incrementVotesCast();

        // Update voter table

        PreparedStatement ps4 = con.prepareStatement(
            "UPDATE voters SET has_voted=1 WHERE voter_id=?"
        );

        ps4.setInt(1,voterId);

        ps4.executeUpdate();

        con.close();

        response.sendRedirect("voteSuccess.jsp");

    }

}catch(Exception e){

    out.println(e);

}
%>