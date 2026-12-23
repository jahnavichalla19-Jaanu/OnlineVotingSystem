<%@ page import="java.sql.*"%>

<!DOCTYPE html>

<html>

<head>

<meta charset="UTF-8">

<title>Manage Parties</title>

<link rel="stylesheet" href="css/style.css">

</head>

<body>

<h1 align="center">Political Parties</h1>

<table border="1" align="center" cellpadding="10">

<tr>

<th>ID</th>

<th>Party</th>

<th>Symbol</th>

<th>President</th>

<th>Headquarters</th>

<th>Delete</th>

</tr>

<%

Class.forName("com.mysql.cj.jdbc.Driver");

Connection con=DriverManager.getConnection(

"jdbc:mysql://localhost:3306/online_voting_system",

"root",

""

);

Statement st=con.createStatement();

ResultSet rs=st.executeQuery("select * from parties");

while(rs.next()){

%>

<tr>

<td><%=rs.getInt("party_id")%></td>

<td><%=rs.getString("party_name")%></td>

<td>

<img

src="images/parties/<%=rs.getString("party_symbol")%>"

width="70">

</td>

<td><%=rs.getString("party_president")%></td>

<td><%=rs.getString("headquarters")%></td>

<td>

<a href="deleteParty.jsp?id=<%=rs.getInt("party_id")%>">

Delete

</a>

</td>

</tr>

<%

}

con.close();

%>

</table>

</body>

</html>