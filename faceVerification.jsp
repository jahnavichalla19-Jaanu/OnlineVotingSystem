<%
String role = (String)session.getAttribute("role");

if(role.equals("admin")){

    response.sendRedirect("adminDashboard.html");

}else{

    response.sendRedirect("voterDashboard.jsp");

}
%>