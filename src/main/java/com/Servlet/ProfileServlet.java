package com.Servlet;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.dao.UserDAO;
import com.dao.UserDAOImpl;
import com.dto.UserDTO;

public class ProfileServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        UserDTO user = getUser(request);
        if (user == null) {
            out.println("<h3>Please login again</h3>");
            RequestDispatcher rd = request.getRequestDispatcher("login.html");
            rd.include(request, response);
            return;
        }

        out.println("<h3>My Profile</h3>");
        out.println("<table border='1'>");
        out.println("<tr><td>User ID</td><td>" + user.getUserId() + "</td></tr>");
        out.println("<tr><td>Name</td><td>" + user.getName() + "</td></tr>");
        out.println("<tr><td>Email</td><td>" + user.getEmail() + "</td></tr>");
        out.println("</table>");

        printBackButton(out, user.getUserId());
    }

    private UserDTO getUser(HttpServletRequest request) {
        try {
            int userId = Integer.parseInt(request.getParameter("userId").trim());
            UserDAO dao = new UserDAOImpl();
            return dao.getUserById(userId);
        } catch (Exception e) {
            return null;
        }
    }

    private void printBackButton(PrintWriter out, int userId) {
        out.println("<hr>");
        out.println("<form action='NavServlet' method='post'>");
        out.println("<input type='hidden' name='page' value='customer'>");
        out.println("<input type='hidden' name='userId' value='" + userId + "'>");
        out.println("<input type='submit' value='Back to Menu'>");
        out.println("</form>");
    }
}