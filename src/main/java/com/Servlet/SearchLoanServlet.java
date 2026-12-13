package com.Servlet;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.dao.LoanDAO;
import com.dao.LoanDAOImpl;
import com.dto.LoanDTO;

public class SearchLoanServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String step = request.getParameter("step");

        if ("search".equals(step)) {
            String loanId = request.getParameter("loanId");

            if (!isWholeNumber(loanId)) {
                out.println("<h3>Loan ID must be a number</h3>");
            } else {
                LoanDAO dao = new LoanDAOImpl();
                LoanDTO loan = dao.getLoanById(Integer.parseInt(loanId.trim()));

                if (loan == null) {
                    out.println("<h3>Loan ID not found</h3>");
                } else {
                    out.println("<h3>Loan Details</h3>");
                    out.println("<table border='1'>");
                    out.println("<tr><td>Loan ID</td><td>" + loan.getLoanId() + "</td></tr>");
                    out.println("<tr><td>Customer ID</td><td>" + loan.getUserId() + "</td></tr>");
                    out.println("<tr><td>Customer Name</td><td>" + loan.getCustomerName() + "</td></tr>");
                    out.println("<tr><td>Amount</td><td>" + loan.getAmount() + "</td></tr>");
                    out.println("<tr><td>Months</td><td>" + loan.getMonths() + "</td></tr>");
                    out.println("<tr><td>EMI</td><td>" + loan.getEmi() + "</td></tr>");
                    out.println("<tr><td>Status</td><td>" + loan.getStatus() + "</td></tr>");
                    out.println("<tr><td>Total paid</td><td>" + dao.getTotalPaid(loan.getLoanId()) + "</td></tr>");
                    out.println("</table>");
                }
            }
        } else {
            out.println("<h3>Search Loan by ID</h3>");
            out.println("<form action='SearchLoanServlet' method='post'>");
            out.println("<input type='hidden' name='step' value='search'>");
            out.println("Loan ID: <input type='text' name='loanId'>");
            out.println("<input type='submit' value='Search'>");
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

    private void printBackButton(PrintWriter out) {
        out.println("<hr>");
        out.println("<form action='NavServlet' method='post'>");
        out.println("<input type='hidden' name='page' value='admin'>");
        out.println("<input type='submit' value='Back to Admin Menu'>");
        out.println("</form>");
    }
}