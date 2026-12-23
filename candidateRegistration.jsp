<%@ page import="java.sql.*" %>

<%

String election_id = request.getParameter("election_id");
String full_name = request.getParameter("full_name");
String gender = request.getParameter("gender");
String dob = request.getParameter("dob");
String party_name = request.getParameter("party_name");
String party_symbol = request.getParameter("party_symbol");
String qualification = request.getParameter("qualification");
String manifesto = request.getParameter("manifesto");
String photo = request.getParameter("photo");
String constituency = request.getParameter("constituency");

try{

    Class.forName("com.mysql.cj.jdbc.Driver");

    Connection con = DriverManager.getConnection(
        "jdbc:mysql://localhost:3306/online_voting_system",
        "root",
        ""
    );

    PreparedStatement ps = con.prepareStatement(

    "INSERT INTO candidates(election_id,full_name,gender,dob,party_name,party_symbol,qualification,manifesto,photo,constituency) VALUES(?,?,?,?,?,?,?,?,?,?)"

    );

    ps.setInt(1, Integer.parseInt(election_id));
    ps.setString(2, full_name);
    ps.setString(3, gender);
    ps.setString(4, dob);
    ps.setString(5, party_name);
    ps.setString(6, party_symbol);
    ps.setString(7, qualification);
    ps.setString(8, manifesto);
    ps.setString(9, photo);
    ps.setString(10, constituency);

    int i = ps.executeUpdate();

    con.close();

    if(i > 0){

        response.sendRedirect("candidateRegistration.html?success=1");

    }else{

        out.println("<h2>Candidate Registration Failed</h2>");

    }

}catch(Exception e){

    out.println("<h3 style='color:red'>" + e + "</h3>");

}

%>