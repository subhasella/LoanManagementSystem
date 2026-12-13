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
import com.dto.LoanDTO;
import com.dto.UserDTO;

public class CustomerLoansServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String step = request.getParameter("step");

        if ("show".equals(step)) {
            String customerId = request.getParameter("customerId");

            if (!isWholeNumber(customerId)) {
                out.println("<h3>Customer ID must be a number</h3>");
            } else {
                UserDAO userDao = new UserDAOImpl();
                UserDTO customer = userDao.getUserById(Integer.parseInt(customerId.trim()));

                if (customer == null || customer.getEmail().equalsIgnoreCase(UserDAO.ADMIN_EMAIL)) {
                    out.println("<h3>Customer ID not found</h3>");
                } else {
                    LoanDAO loanDao = new LoanDAOImpl();
                    List<LoanDTO> list = loanDao.getLoansByUserId(customer.getUserId());

                    if (list.isEmpty()) {
                        out.println("<h3>" + customer.getName() + " has no loans</h3>");
                    } else {
                        out.println("<h3>Loans of " + customer.getName() + "</h3>");
                        printLoanTable(out, list, loanDao);
                    }
                }
            }
        } else {
            out.println("<h3>Loans of a Customer</h3>");
            out.println("<form action='CustomerLoansServlet' method='post'>");
            out.println("<input type='hidden' name='step' value='show'>");
            out.println("Customer ID: <input type='text' name='customerId'>");
            out.println("<input type='submit' value='Show'>");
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

    private void printLoanTable(PrintWriter out, List<LoanDTO> list, LoanDAO dao) {
        out.println("<table border='1'>");
        out.println("<tr><th>Loan ID</th><th>Amount</th><th>Months</th><th>EMI</th>"
                + "<th>Status</th><th>Total Paid</th></tr>");
        for (LoanDTO loan : list) {
            out.println("<tr>");
            out.println("<td>" + loan.getLoanId() + "</td>");
            out.println("<td>" + loan.getAmount() + "</td>");
            out.println("<td>" + loan.getMonths() + "</td>");
            out.println("<td>" + loan.getEmi() + "</td>");
            out.println("<td>" + loan.getStatus() + "</td>");
            out.println("<td>" + dao.getTotalPaid(loan.getLoanId()) + "</td>");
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