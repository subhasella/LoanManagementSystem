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

public class RegisterServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirm = request.getParameter("confirm");

        UserDAO dao = new UserDAOImpl();
        String error = null;

        if (!isValidName(name)) {
            error = "Name should have only letters and spaces";
        } else if (!isValidEmail(email)) {
            error = "Please enter a valid email";
        } else if (password == null || password.trim().length() < 4) {
            error = "Password must have at least 4 characters";
        } else if (confirm == null || !password.trim().equals(confirm.trim())) {
            error = "Password and confirm password are not same";
        } else if (dao.isEmailExists(email.trim())) {
            error = "This email is already registered";
        }

        if (error != null) {
            out.println("<h3>" + error + "</h3>");
            RequestDispatcher rd = request.getRequestDispatcher("register.html");
            rd.include(request, response);
            return;
        }

        UserDTO user = new UserDTO();
        user.setName(name.trim());
        user.setEmail(email.trim());
        user.setPassword(password.trim());

        int result = dao.registerUser(user);

        if (result > 0) {
            out.println("<h3>Registered successfully. Please login</h3>");
            RequestDispatcher rd = request.getRequestDispatcher("login.html");
            rd.include(request, response);
        } else {
            out.println("<h3>Registration failed</h3>");
            RequestDispatcher rd = request.getRequestDispatcher("register.html");
            rd.include(request, response);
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
}