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

public class NavServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String page = request.getParameter("page");

        if ("register".equals(page)) {
            RequestDispatcher rd = request.getRequestDispatcher("register.html");
            rd.include(request, response);
        } else if ("admin".equals(page)) {
            out.println("<h2>Admin Menu</h2>");
            RequestDispatcher rd = request.getRequestDispatcher("admin.html");
            rd.include(request, response);
        } else if ("customer".equals(page)) {
            showCustomerMenu(request, response, out);
        } else {
            RequestDispatcher rd = request.getRequestDispatcher("login.html");
            rd.include(request, response);
        }
    }

    private void showCustomerMenu(HttpServletRequest request, HttpServletResponse response,
            PrintWriter out) throws ServletException, IOException {

        UserDTO user = null;
        try {
            int userId = Integer.parseInt(request.getParameter("userId").trim());
            UserDAO dao = new UserDAOImpl();
            user = dao.getUserById(userId);
        } catch (Exception e) {
            user = null;
        }

        if (user == null) {
            out.println("<h3>Please login again</h3>");
            RequestDispatcher rd = request.getRequestDispatcher("login.html");
            rd.include(request, response);
            return;
        }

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