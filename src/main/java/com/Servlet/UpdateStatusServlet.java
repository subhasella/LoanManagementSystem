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

public class UpdateStatusServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String step = request.getParameter("step");
        LoanDAO dao = new LoanDAOImpl();

        if ("update".equals(step)) {
            String loanId = request.getParameter("loanId");
            String status = request.getParameter("status");

            if (!isWholeNumber(loanId)) {
                out.println("<h3>Loan ID must be a number</h3>");
            } else if (!LoanDAO.PENDING.equals(status) && !LoanDAO.APPROVED.equals(status)
                    && !LoanDAO.REJECTED.equals(status)) {
                out.println("<h3>Please select a valid status</h3>");
            } else if (dao.getLoanById(Integer.parseInt(loanId.trim())) == null) {
                out.println("<h3>Loan ID not found</h3>");
            } else {
                int result = dao.updateStatus(Integer.parseInt(loanId.trim()), status);

                if (result > 0) {
                    out.println("<h3>Loan " + loanId.trim() + " is now " + status + "</h3>");
                } else {
                    out.println("<h3>Status not updated</h3>");
                }
            }
        } else {
            List<LoanDTO> pending = dao.getLoansByStatus(LoanDAO.PENDING);

            if (pending.isEmpty()) {
                out.println("<h3>No pending loans</h3>");
            } else {
                out.println("<h3>Pending Loans</h3>");
                printLoanTable(out, pending);
            }

            out.println("<h3>Approve / Reject Loan</h3>");
            out.println("<form action='UpdateStatusServlet' method='post'>");
            out.println("<input type='hidden' name='step' value='update'>");
            out.println("Loan ID: <input type='text' name='loanId'><br><br>");
            out.println("New Status: <select name='status'>");
            out.println("<option value='Approved'>Approved</option>");
            out.println("<option value='Rejected'>Rejected</option>");
            out.println("<option value='Pending'>Pending</option>");
            out.println("</select><br><br>");
            out.println("<input type='submit' value='Update'>");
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