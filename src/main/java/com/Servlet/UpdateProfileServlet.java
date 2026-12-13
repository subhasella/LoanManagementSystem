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

public class UpdateProfileServlet extends HttpServlet {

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
        int userId = user.getUserId();

        String step = request.getParameter("step");

        if ("update".equals(step)) {
            updateProfile(request, out, userId);
        } else {
            out.println("<h3>Update Profile</h3>");
            out.println("<form action='UpdateProfileServlet' method='post'>");
            out.println("<input type='hidden' name='userId' value='" + userId + "'>");
            out.println("<input type='hidden' name='step' value='update'>");
            out.println("Name: <input type='text' name='name' value='" + user.getName() + "'><br><br>");
            out.println("Email: <input type='text' name='email' value='" + user.getEmail() + "'><br><br>");
            out.println("<input type='submit' value='Update'>");
            out.println("</form>");
        }

        printBackButton(out, userId);
    }

    private void updateProfile(HttpServletRequest request, PrintWriter out, int userId) {
        String name = request.getParameter("name");
        String email = request.getParameter("email");

        UserDAO dao = new UserDAOImpl();
        String error = null;

        if (!isValidName(name)) {
            error = "Name should have only letters and spaces";
        } else if (!isValidEmail(email)) {
            error = "Please enter a valid email";
        } else if (dao.isEmailUsedByOther(email.trim(), userId)) {
            error = "This email is used by another user";
        }

        if (error != null) {
            out.println("<h3>" + error + "</h3>");
            return;
        }

        int result = dao.updateProfile(userId, name.trim(), email.trim());

        if (result > 0) {
            out.println("<h3>Profile updated successfully</h3>");
        } else {
            out.println("<h3>Profile not updated</h3>");
        }
    }

    private boolean isValidName(String s) {
        if (s == null || s.trim().length() == 0) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!Character.isLetter(c) && c != ' ') {
                return false;
            }
        }
        return true;
    }

    private boolean isValidEmail(String s) {
        if (s == null) {
            return false;
        }
        s = s.trim();
        int at = s.indexOf('@');
        int dot = s.lastIndexOf('.');
        return s.indexOf(' ') == -1 && at > 0 && dot > at + 1 && dot < s.length() - 1;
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