<!DOCTYPE html>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="jp.example.Utils" %>
<%@ page import="com.google.api.client.auth.oauth2.Credential" %>
<html>
<head>
  <link href='//fonts.googleapis.com/css?family=Roboto' rel='stylesheet' type='text/css'>
  <link type="text/css" rel="stylesheet" href="/stylesheets/main.css"/>
  <title>title</title>
</head>
<body>
<%
  String userId = request.getSession().getId();
  // Use the session id to retrieve access token.
  Credential credential = Utils.newFlow().loadCredential(userId);

  if (credential == null) {
%>
    <a href="login">Sign In with Google</a>
<%
  } else {
    // Use the credentials to get user info from the OAuth2.0 API.
    String username = Utils.getUserInfo(credential);
    String img = username.split(";")[1];
    username = username.split(";")[0];
%>
  <p> Hello, <%= username %>!</p>
<img src="<%= img %>" />
  <form action="logout" method="post">
    <button>Log Out</button>
  </form>
<%
  }
%>
</body>
</html>