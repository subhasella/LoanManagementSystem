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

public class ChangePasswordServlet extends HttpServlet {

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

        if ("change".equals(step)) {
            changePassword(request, out, user);
        } else {
            out.println("<h3>Change Password</h3>");
            out.println("<form action='ChangePasswordServlet' method='post'>");
            out.println("<input type='hidden' name='userId' value='" + userId + "'>");
            out.println("<input type='hidden' name='step' value='change'>");
            out.println("Old Password: <input type='password' name='oldPassword'><br><br>");
            out.println("New Password: <input type='password' name='newPassword'><br><br>");
            out.println("Confirm Password: <input type='password' name='confirm'><br><br>");
            out.println("<input type='submit' value='Change'>");
            out.println("</form>");
        }

        printBackButton(out, userId);
    }

    private void changePassword(HttpServletRequest request, PrintWriter out, UserDTO user) {
        String oldPassword = request.getParameter("oldPassword");
        String newPassword = request.getParameter("newPassword");
        String confirm = request.getParameter("confirm");

        String error = null;

        if (oldPassword == null || !oldPassword.trim().equals(user.getPassword())) {
            error = "Old password is wrong";
        } else if (newPassword == null || newPassword.trim().length() < 4) {
            error = "New password must have at least 4 characters";
        } else if (confirm == null || !newPassword.trim().equals(confirm.trim())) {
            error = "New password and confirm password are not same";
        }

        if (error != null) {
            out.println("<h3>" + error + "</h3>");
            return;
        }

        UserDAO dao = new UserDAOImpl();
        int result = dao.updatePassword(user.getUserId(), newPassword.trim());

        if (result > 0) {
            out.println("<h3>Password changed successfully</h3>");
        } else {
            out.println("<h3>Password not changed</h3>");
        }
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