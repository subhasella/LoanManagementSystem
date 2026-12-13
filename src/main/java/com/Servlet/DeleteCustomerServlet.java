package com.Servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.dao.LoanDAO;
import com.dao.LoanDAOImpl;
import com.dao.UserDAO;
import com.dao.UserDAOImpl;
import com.dto.UserDTO;

public class DeleteCustomerServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String step = request.getParameter("step");
        UserDAO userDao = new UserDAOImpl();

        if ("delete".equals(step)) {
            String customerId = request.getParameter("customerId");

            if (!isWholeNumber(customerId)) {
                out.println("<h3>Customer ID must be a number</h3>");
            } else {
                int id = Integer.parseInt(customerId.trim());
                UserDTO customer = userDao.getUserById(id);

                if (customer == null || customer.getEmail().equalsIgnoreCase(UserDAO.ADMIN_EMAIL)) {
                    out.println("<h3>Customer ID not found</h3>");
                } else {
                    LoanDAO loanDao = new LoanDAOImpl();
                    loanDao.deleteLoansByUserId(id);
                    int result = userDao.deleteUser(id);

                    if (result > 0) {
                        out.println("<h3>Customer " + customer.getName() + " and their loans deleted</h3>");
                    } else {
                        out.println("<h3>Customer not deleted</h3>");
                    }
                }
            }
        } else {
            List<UserDTO> list = userDao.getAllCustomers();

            if (!list.isEmpty()) {
                out.println("<h3>Customers</h3>");
                printCustomerTable(out, list);
            }

            out.println("<h3>Delete Customer</h3>");
            out.println("<form action='DeleteCustomerServlet' method='post'>");
            out.println("<input type='hidden' name='step' value='delete'>");
            out.println("Customer ID: <input type='text' name='customerId'>");
            out.println("<input type='submit' value='Delete'>");
            out.println("</form>");
        }

        printBackButton(out);
    }

    private boolean isWholeNumber(String s) {
        if (s == null || s.trim().length() == 0) {
            return false;
        }
        try {
            Integer.parseInt(s.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private void printCustomerTable(PrintWriter out, List<UserDTO> list) {
        out.println("<table border='1'>");
        out.println("<tr><th>Customer ID</th><th>Name</th><th>Email</th></tr>");
        for (UserDTO user : list) {
            out.println("<tr>");
            out.println("<td>" + user.getUserId() + "</td>");
            out.println("<td>" + user.getName() + "</td>");
            out.println("<td>" + user.getEmail() + "</td>");
            out.println("</tr>");
        }
        out.println("</table>");
    }

    private void printBackButton(PrintWriter out) {
        out.println("<hr>");
        out.println("<form action='NavServlet' method='post'>");
        out.println("<input type='hidden' name='page' value='admin'>");
        out.println("<input type='submit' value='Back to Admin Menu'>");
        out.println("</form>");
    }
}