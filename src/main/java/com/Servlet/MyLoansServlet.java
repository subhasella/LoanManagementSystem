package com.Servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.dao.LoanDAO;
import com.dao.LoanDAOImpl;
import com.dao.UserDAO;
import com.dao.UserDAOImpl;
import com.dto.LoanDTO;
import com.dto.PaymentDTO;
import com.dto.UserDTO;

public class MyLoansServlet extends HttpServlet {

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
        LoanDAO dao = new LoanDAOImpl();

        if ("payform".equals(step)) {
            showPayForm(out, dao, userId);
        } else if ("pay".equals(step)) {
            payEmi(request, out, dao, userId);
        } else if ("history".equals(step)) {
            showHistory(out, dao, userId);
        } else {
            showLoans(out, dao, userId);
        }

        printBackButton(out, userId);
    }

    private void showLoans(PrintWriter out, LoanDAO dao, int userId) {
        List<LoanDTO> list = dao.getLoansByUserId(userId);

        if (list.isEmpty()) {
            out.println("<h3>You have not applied for any loan</h3>");
            return;
        }

        out.println("<h3>My Loans</h3>");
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

    private void showPayForm(PrintWriter out, LoanDAO dao, int userId) {
        List<LoanDTO> list = dao.getLoansByUserId(userId);
        boolean found = false;

        out.println("<h3>Pay EMI</h3>");
        out.println("<table border='1'>");
        out.println("<tr><th>Loan ID</th><th>EMI</th><th>Months</th><th>Total Paid</th></tr>");
        for (LoanDTO loan : list) {
            if (LoanDAO.APPROVED.equalsIgnoreCase(loan.getStatus())) {
                found = true;
                out.println("<tr>");
                out.println("<td>" + loan.getLoanId() + "</td>");
                out.println("<td>" + loan.getEmi() + "</td>");
                out.println("<td>" + loan.getMonths() + "</td>");
                out.println("<td>" + dao.getTotalPaid(loan.getLoanId()) + "</td>");
                out.println("</tr>");
            }
        }
        out.println("</table>");

        if (!found) {
            out.println("<h3>You have no approved loans to pay</h3>");
            return;
        }

        out.println("<br>");
        out.println("<form action='MyLoansServlet' method='post'>");
        out.println("<input type='hidden' name='userId' value='" + userId + "'>");
        out.println("<input type='hidden' name='step' value='pay'>");
        out.println("Loan ID: <input type='text' name='loanId'>");
        out.println("<input type='submit' value='Pay EMI'>");
        out.println("</form>");
    }

    private void payEmi(HttpServletRequest request, PrintWriter out, LoanDAO dao, int userId) {
        String loanIdText = request.getParameter("loanId");
        int loanId = 0;

        try {
            loanId = Integer.parseInt(loanIdText.trim());
        } catch (Exception e) {
            out.println("<h3>Loan ID must be a number</h3>");
            return;
        }

        LoanDTO loan = dao.getLoanById(loanId);

        if (loan == null || loan.getUserId() != userId) {
            out.println("<h3>This is not your loan ID</h3>");
            return;
        }

        if (!LoanDAO.APPROVED.equalsIgnoreCase(loan.getStatus())) {
            out.println("<h3>This loan is not approved yet</h3>");
            return;
        }

        double totalPayable = loan.getEmi() * loan.getMonths();
        double paid = dao.getTotalPaid(loanId);

        if (paid >= totalPayable - 0.01) {
            out.println("<h3>This loan is fully paid</h3>");
            return;
        }

        PaymentDTO payment = new PaymentDTO();
        payment.setLoanId(loanId);
        payment.setAmount(loan.getEmi());
        payment.setPayDate(java.time.LocalDate.now().toString());

        int result = dao.addPayment(payment);

        if (result > 0) {
            out.println("<h3>EMI paid successfully</h3>");
            out.println("<p>Amount paid now: " + loan.getEmi() + "</p>");
            out.println("<p>Total paid so far: " + dao.getTotalPaid(loanId) + "</p>");
        } else {
            out.println("<h3>Payment failed</h3>");
        }
    }

    private void showHistory(PrintWriter out, LoanDAO dao, int userId) {
        List<PaymentDTO> list = dao.getPaymentsByUserId(userId);

        if (list.isEmpty()) {
            out.println("<h3>No payments made yet</h3>");
            return;
        }

        out.println("<h3>Payment History</h3>");
        out.println("<table border='1'>");
        out.println("<tr><th>Payment ID</th><th>Loan ID</th><th>Amount</th><th>Date</th></tr>");
        for (PaymentDTO p : list) {
            out.println("<tr>");
            out.println("<td>" + p.getPaymentId() + "</td>");
            out.println("<td>" + p.getLoanId() + "</td>");
            out.println("<td>" + p.getAmount() + "</td>");
            out.println("<td>" + p.getPayDate() + "</td>");
            out.println("</tr>");
        }
        out.println("</table>");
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