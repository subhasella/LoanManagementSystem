package com.Servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.dao.UserDAO;
import com.dao.UserDAOImpl;
import com.dto.UserDTO;

public class CustomerListServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        UserDAO dao = new UserDAOImpl();
        List<UserDTO> list = dao.getAllCustomers();

        if (list.isEmpty()) {
            out.println("<h3>No customers found</h3>");
        } else {
            out.println("<h3>Customer List</h3>");
            printCustomerTable(out, list);
        }

        printBackButton(out);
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