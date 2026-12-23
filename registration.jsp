<%@page import="java.sql.*"%>

<%

String registration_id = request.getParameter("registration_id");
String aadhaar_number = request.getParameter("aadhaar_number");
String full_name = request.getParameter("full_name");
String gender = request.getParameter("gender");
String dob = request.getParameter("dob");
String mobile = request.getParameter("mobile");
String email = request.getParameter("email");
String address = request.getParameter("address");
String constituency = request.getParameter("constituency");
String photo = request.getParameter("photo");
String password = request.getParameter("password");

try{

Class.forName("com.mysql.cj.jdbc.Driver");

Connection con = DriverManager.getConnection(
"jdbc:mysql://localhost:3306/online_voting_system",
"root",
""
);

String sql="INSERT INTO voters(registration_id,aadhaar_number,full_name,gender,dob,mobile,email,address,constituency,photo,face_encoding,password,is_verified,has_voted) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

PreparedStatement ps=con.prepareStatement(sql);

ps.setString(1, registration_id);
ps.setString(2, aadhaar_number);
ps.setString(3, full_name);
ps.setString(4, gender);
ps.setString(5, dob);
ps.setString(6, mobile);
ps.setString(7, email);
ps.setString(8, address);
ps.setString(9, constituency);

ps.setString(10, photo);     // photo
ps.setBytes(11, null);      // face_encoding

ps.setString(12, password);

ps.setBoolean(13, false);   // is_verified

ps.setBoolean(14, false);   // has_voted

int i=ps.executeUpdate();

if(i>0){

response.sendRedirect("login.html");

}else{

out.println("Registration Failed");

}

con.close();

}catch(Exception e){

out.println(e);

}

%>