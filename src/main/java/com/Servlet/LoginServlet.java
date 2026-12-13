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

public class LoginServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (email == null || email.trim().length() == 0
                || password == null || password.trim().length() == 0) {
            out.println("<h3>Please enter email and password</h3>");
            RequestDispatcher rd = request.getRequestDispatcher("login.html");
            rd.include(request, response);
            return;
        }

        UserDAO dao = new UserDAOImpl();
        UserDTO user = dao.login(email.trim(), password.trim());

        if (user == null) {
            out.println("<h3>Invalid email or password</h3>");
            RequestDispatcher rd = request.getRequestDispatcher("login.html");
            rd.include(request, response);
        } else if (user.getEmail().equalsIgnoreCase(UserDAO.ADMIN_EMAIL)) {
            out.println("<h2>Welcome Admin " + user.getName() + "</h2>");
            RequestDispatcher rd = request.getRequestDispatcher("admin.html");
            rd.include(request, response);
        } else {
            printCustomerMenu(out, user);
        }
    }

    private void printCustomerMenu(PrintWriter out, UserDTO user) {
        int id = user.getUserId();

        out.println("<h2>Welcome " + user.getName() + "</h2>");
        out.println("<h3>Customer Menu</h3>");

        printButton(out, "ApplyLoanServlet", "Apply Loan", id, "form");
        printButton(out, "MyLoansServlet", "My Loans", id, null);
        printButton(out, "MyLoansServlet", "Pay EMI", id, "payform");
        printButton(out, "MyLoansServlet", "Payment History", id, "history");
        printButton(out, "ProfileServlet", "My Profile", id, null);
        printButton(out, "UpdateProfileServlet", "Update Profile", id, "form");
        printButton(out, "ChangePasswordServlet", "Change Password", id, "form");

        out.println("<form action='NavServlet' method='post'>");
        out.println("<input type='hidden' name='page' value='login'>");
        out.println("<input type='submit' value='Logout'>");
        out.println("</form>");
    }

    private void printButton(PrintWriter out, String action, String label, int userId, String step) {
        out.println("<form action='" + action + "' method='post'>");
        out.println("<input type='hidden' name='userId' value='" + userId + "'>");
        if (step != null) {
            out.println("<input type='hidden' name='step' value='" + step + "'>");
        }
        out.println("<input type='submit' value='" + label + "'>");
        out.println("</form>");
    }
}