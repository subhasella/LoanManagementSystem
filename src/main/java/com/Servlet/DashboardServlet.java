package com.Servlet;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.dao.LoanDAO;
import com.dao.LoanDAOImpl;
import com.dto.DashboardDTO;

public class DashboardServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        LoanDAO dao = new LoanDAOImpl();
        DashboardDTO d = dao.getDashboard();

        out.println("<h3>Dashboard</h3>");
        out.println("<table border='1'>");
        out.println("<tr><td>Total customers</td><td>" + d.getTotalCustomers() + "</td></tr>");
        out.println("<tr><td>Total loans</td><td>" + d.getTotalLoans() + "</td></tr>");
        out.println("<tr><td>Pending loans</td><td>" + d.getPendingLoans() + "</td></tr>");
        out.println("<tr><td>Approved loans</td><td>" + d.getApprovedLoans() + "</td></tr>");
        out.println("<tr><td>Rejected loans</td><td>" + d.getRejectedLoans() + "</td></tr>");
        out.println("<tr><td>Total approved amount</td><td>" + d.getApprovedAmount() + "</td></tr>");
        out.println("</table>");

        printBackButton(out);
    }

    private void printBackButton(PrintWriter out) {
        out.println("<hr>");
        out.println("<form action='NavServlet' method='post'>");
        out.println("<input type='hidden' name='page' value='admin'>");
        out.println("<input type='submit' value='Back to Admin Menu'>");
        out.println("</form>");
    }
}