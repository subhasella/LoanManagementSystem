package com.Servlet;

import java.io.IOException;
import java.io.PrintWriter;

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
import com.dto.UserDTO;

public class ApplyLoanServlet extends HttpServlet {

    private static final double INTEREST_RATE = 10.0;
    private static final double MIN_AMOUNT = 10000;
    private static final double MAX_AMOUNT = 5000000;
    private static final int MIN_MONTHS = 3;
    private static final int MAX_MONTHS = 360;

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

        if ("apply".equals(step)) {
            applyLoan(request, out, userId);
        } else {
            out.println("<h3>Apply Loan</h3>");
            out.println("<p>Interest rate: " + INTEREST_RATE + "% per year</p>");
            out.println("<form action='ApplyLoanServlet' method='post'>");
            out.println("<input type='hidden' name='userId' value='" + userId + "'>");
            out.println("<input type='hidden' name='step' value='apply'>");
            RequestDispatcher rd = request.getRequestDispatcher("applyloan.html");
            rd.include(request, response);
            out.println("</form>");
        }

        printBackButton(out, userId);
    }

    private void applyLoan(HttpServletRequest request, PrintWriter out, int userId) {
        String amountText = request.getParameter("amount");
        String monthsText = request.getParameter("months");
        String error = null;

        double amount = 0;
        int months = 0;

        try {
            amount = Double.parseDouble(amountText.trim());
        } catch (Exception e) {
            error = "Amount must be a number";
        }

        if (error == null) {
            try {
                months = Integer.parseInt(monthsText.trim());
            } catch (Exception e) {
                error = "Months must be a whole number";
            }
        }

        if (error == null) {
            if (amount < MIN_AMOUNT || amount > MAX_AMOUNT) {
                error = "Amount must be between " + MIN_AMOUNT + " and " + MAX_AMOUNT;
            } else if (months < MIN_MONTHS || months > MAX_MONTHS) {
                error = "Months must be between " + MIN_MONTHS + " and " + MAX_MONTHS;
            }
        }

        if (error != null) {
            out.println("<h3>" + error + "</h3>");
            return;
        }

        double emi = calculateEmi(amount, months);

        LoanDTO loan = new LoanDTO();
        loan.setUserId(userId);
        loan.setAmount(amount);
        loan.setMonths(months);
        loan.setEmi(emi);
        loan.setStatus(LoanDAO.PENDING);

        LoanDAO dao = new LoanDAOImpl();
        int result = dao.applyLoan(loan);

        if (result > 0) {
            out.println("<h3>Loan applied successfully</h3>");
            out.println("<p>Monthly EMI: " + emi + "</p>");
            out.println("<p>Total payable: " + (Math.round(emi * months * 100.0) / 100.0) + "</p>");
            out.println("<p>Status: " + LoanDAO.PENDING + "</p>");
        } else {
            out.println("<h3>Loan not applied</h3>");
        }
    }

    private double calculateEmi(double principal, int months) {
        double monthlyRate = INTEREST_RATE / 12 / 100;
        double factor = Math.pow(1 + monthlyRate, months);
        double emi = principal * monthlyRate * factor / (factor - 1);
        return Math.round(emi * 100.0) / 100.0;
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