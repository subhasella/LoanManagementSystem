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

public class SearchCustomerServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String step = request.getParameter("step");

        if ("search".equals(step)) {
            String keyword = request.getParameter("keyword");

            if (keyword == null || keyword.trim().length() == 0) {
                out.println("<h3>Please enter a name or email</h3>");
            } else {
                UserDAO dao = new UserDAOImpl();
                List<UserDTO> list = dao.searchCustomers(keyword.trim());

                if (list.isEmpty()) {
                    out.println("<h3>No matching customer found</h3>");
                } else {
                    out.println("<h3>Search Result</h3>");
                    printCustomerTable(out, list);
                }
            }
        } else {
            out.println("<h3>Search Customer</h3>");
            out.println("<form action='SearchCustomerServlet' method='post'>");
            out.println("<input type='hidden' name='step' value='search'>");
            out.println("Name or Email: <input type='text' name='keyword'>");
            out.println("<input type='submit' value='Search'>");
            out.println("</form>");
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