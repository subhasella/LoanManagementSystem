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
import com.dto.LoanDTO;

public class FilterLoansServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String step = request.getParameter("step");

        if ("filter".equals(step)) {
            String status = request.getParameter("status");

            if (!LoanDAO.PENDING.equals(status) && !LoanDAO.APPROVED.equals(status)
                    && !LoanDAO.REJECTED.equals(status)) {
                out.println("<h3>Please select a valid status</h3>");
            } else {
                LoanDAO dao = new LoanDAOImpl();
                List<LoanDTO> list = dao.getLoansByStatus(status);

                if (list.isEmpty()) {
                    out.println("<h3>No " + status + " loans found</h3>");
                } else {
                    out.println("<h3>" + status + " Loans</h3>");
                    printLoanTable(out, list);
                }
            }
        } else {
            out.println("<h3>Filter Loans by Status</h3>");
            out.println("<form action='FilterLoansServlet' method='post'>");
            out.println("<input type='hidden' name='step' value='filter'>");
            out.println("Status: <select name='status'>");
            out.println("<option value='Pending'>PENDING</option>");
            out.println("<option value='Approved'>APPROVED</option>");
            out.println("<option value='Rejected'>REJECTED</option>");
            out.println("</select>");
            out.println("<input type='submit' value='Show'>");
            out.println("</form>");
        }

        printBackButton(out);
    }

    private void printLoanTable(PrintWriter out, List<LoanDTO> list) {
        out.println("<table border='1'>");
        out.println("<tr><th>Loan ID</th><th>Customer ID</th><th>Customer Name</th>"
                + "<th>Amount</th><th>Months</th><th>EMI</th><th>Status</th></tr>");
        for (LoanDTO loan : list) {
            out.println("<tr>");
            out.println("<td>" + loan.getLoanId() + "</td>");
            out.println("<td>" + loan.getUserId() + "</td>");
            out.println("<td>" + loan.getCustomerName() + "</td>");
            out.println("<td>" + loan.getAmount() + "</td>");
            out.println("<td>" + loan.getMonths() + "</td>");
            out.println("<td>" + loan.getEmi() + "</td>");
            out.println("<td>" + loan.getStatus() + "</td>");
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