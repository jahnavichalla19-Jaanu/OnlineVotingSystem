<%@ page import="java.util.Properties"%>
<%@ page import="java.util.Random"%>

<%@ page import="jakarta.mail.Session"%>
<%@ page import="jakarta.mail.Message"%>
<%@ page import="jakarta.mail.Transport"%>
<%@ page import="jakarta.mail.Authenticator"%>
<%@ page import="jakarta.mail.PasswordAuthentication"%>
<%@ page import="jakarta.mail.internet.InternetAddress"%>
<%@ page import="jakarta.mail.internet.MimeMessage"%>

<%
String email = (String)session.getAttribute("email");

if(email == null){

    response.sendRedirect("login.html");
    return;

}

// Generate New OTP
Random random = new Random();

int otp = 100000 + random.nextInt(900000);

// Store New OTP
session.setAttribute("otp", otp);
session.setAttribute("otpTime", System.currentTimeMillis());
session.setAttribute("otpAttempts", 0);

final String senderEmail = "onlinevotingsystem19@gmail.com";
final String senderPassword = "YOUR_APP_PASSWORD";

// Gmail SMTP
Properties props = new Properties();

props.put("mail.smtp.host","smtp.gmail.com");
props.put("mail.smtp.port","587");
props.put("mail.smtp.auth","true");
props.put("mail.smtp.starttls.enable","true");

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

// Create Mail

Message message = new MimeMessage(mailSession);

message.setFrom(new InternetAddress(senderEmail));

message.setRecipients(
Message.RecipientType.TO,
InternetAddress.parse(email)
);

message.setSubject("Online Voting System - New OTP");

message.setText(

"Dear Voter,\n\n" +

"Your New OTP is : " + otp +

"\n\nThis OTP is valid for 2 minutes only."

+

"\nDo not share this OTP with anyone."

+

"\n\nElection Commission of India"

);

Transport.send(message);

// Back to OTP page

response.sendRedirect("otp.jsp?resent=1");

%>