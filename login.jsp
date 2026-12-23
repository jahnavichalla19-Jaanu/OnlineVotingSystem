<%@ page import="java.sql.*" %>
<%@ page import="java.util.Properties" %>
<%@ page import="java.util.Random" %>
<%@ page import="jakarta.mail.Session" %>
<%@ page import="jakarta.mail.Message" %>
<%@ page import="jakarta.mail.Transport" %>
<%@ page import="jakarta.mail.Authenticator" %>
<%@ page import="jakarta.mail.PasswordAuthentication" %>

<%@ page import="jakarta.mail.internet.InternetAddress" %>
<%@ page import="jakarta.mail.internet.MimeMessage" %>
<%

String role = request.getParameter("role");
String registration_id = request.getParameter("registration_id");
String password = request.getParameter("password");

try{

    Class.forName("com.mysql.cj.jdbc.Driver");

    Connection con = DriverManager.getConnection(
    "jdbc:mysql://localhost:3306/online_voting_system",
    "root",
    ""
    );

    PreparedStatement ps;

    if("admin".equals(role)){

        ps = con.prepareStatement(
        "SELECT * FROM admin WHERE registration_id=? AND password=?");

        ps.setString(1, registration_id);
        ps.setString(2, password);

        ResultSet rs = ps.executeQuery();

        if(rs.next()){

            session.setAttribute("role","admin");
            session.setAttribute("admin_id", rs.getInt("admin_id"));

            con.close();

            response.sendRedirect("adminDashboard.html");

        }else{
%>

<script>
alert("Invalid Admin Credentials");
history.back();
</script>

<%
        }

    }else{

      
        ps = con.prepareStatement(
        "SELECT * FROM voters WHERE registration_id=? AND password=?");

        ps.setString(1, registration_id);
        ps.setString(2, password);

        ResultSet rs = ps.executeQuery();

        if(rs.next()){

            int voterId = rs.getInt("voter_id");
            String email = rs.getString("email");

            Random random = new Random();
            int otp = 100000 + random.nextInt(900000);

           session.setAttribute("otp", otp);
           session.setAttribute("otpTime", System.currentTimeMillis());
           session.setAttribute("otpAttempts", 0);
            session.setAttribute("voter_id", voterId);
            session.setAttribute("role", "voter");

            final String senderEmail = "onlinevotingsystem19@gmail.com";
            final String senderPassword = "pcoc iqws clgK icjm";

            Properties props = new Properties();

            props.put("mail.smtp.host", "smtp.gmail.com");
            props.put("mail.smtp.port", "587");
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");

            Session mailSession = Session.getInstance(
                props,
                new Authenticator(){
                    protected PasswordAuthentication getPasswordAuthentication(){
                        return new PasswordAuthentication(
                            senderEmail,
                            senderPassword
                        );
                    }
                }
            );

                
            Message message = new MimeMessage(mailSession);

            message.setFrom(new InternetAddress(senderEmail));

            message.setRecipients(
                Message.RecipientType.TO,
                InternetAddress.parse(email)
            );

            message.setSubject("Online Voting System - OTP Verification");

            message.setText(
    "Dear Voter,\n\n" +
    "Your OTP for Online Voting System login is: " + otp + "\n\n" +
    "This OTP is valid only for this login session.\n" +
    "Do not share this OTP with anyone.\n\n" +
    "Regards,\n" +
    "Election Commission of India"
);
            Transport.send(message);

            con.close();

            response.sendRedirect("otp.jsp");

        }else{
%>

<script>
alert("Invalid Registration ID or Password");
history.back();
</script>

<%
        }

    }

}catch(Exception e){

    out.println("<h3 style='color:red'>" + e + "</h3>");

}

%>