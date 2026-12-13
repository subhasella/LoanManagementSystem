package com.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.dto.DashboardDTO;
import com.dto.LoanDTO;
import com.dto.PaymentDTO;

public class LoanDAOImpl implements LoanDAO {

    private static final String SELECT_ALL =
            "SELECT l.loan_id, l.user_id, l.amount, l.months, l.emi, l.status, u.name AS customer_name "
            + "FROM loans l JOIN user u ON l.user_id = u.id ";

    private LoanDTO mapRow(ResultSet rs) throws Exception {
        LoanDTO loan = new LoanDTO();
        loan.setLoanId(rs.getInt("loan_id"));
        loan.setUserId(rs.getInt("user_id"));
        loan.setAmount(rs.getDouble("amount"));
        loan.setMonths(rs.getInt("months"));
        loan.setEmi(rs.getDouble("emi"));
        loan.setStatus(rs.getString("status"));
        loan.setCustomerName(rs.getString("customer_name"));
        return loan;
    }

    public int applyLoan(LoanDTO loan) {
        int result = 0;
        try {
            Connection con = DBConnection.getConnection();
            String sql = "INSERT INTO loans (user_id, amount, months, emi, status) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, loan.getUserId());
            ps.setDouble(2, loan.getAmount());
            ps.setInt(3, loan.getMonths());
            ps.setDouble(4, loan.getEmi());
            ps.setString(5, loan.getStatus());
            result = ps.executeUpdate();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    public List<LoanDTO> getLoansByUserId(int userId) {
        List<LoanDTO> list = new ArrayList<LoanDTO>();
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(SELECT_ALL + "WHERE l.user_id = ? ORDER BY l.loan_id");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<LoanDTO> getAllLoans() {
        List<LoanDTO> list = new ArrayList<LoanDTO>();
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(SELECT_ALL + "ORDER BY l.loan_id");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<LoanDTO> getLoansByStatus(String status) {
        List<LoanDTO> list = new ArrayList<LoanDTO>();
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(SELECT_ALL + "WHERE l.status = ? ORDER BY l.loan_id");
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public LoanDTO getLoanById(int loanId) {
        LoanDTO loan = null;
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(SELECT_ALL + "WHERE l.loan_id = ?");
            ps.setInt(1, loanId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                loan = mapRow(rs);
            }
            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return loan;
    }

    public int updateStatus(int loanId, String status) {
        int result = 0;
        try {
            Connection con = DBConnection.getConnection();
            String sql = "UPDATE loans SET status = ? WHERE loan_id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, loanId);
            result = ps.executeUpdate();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    public int deleteLoansByUserId(int userId) {
        int result = 0;
        try {
            Connection con = DBConnection.getConnection();

            String sql1 = "DELETE FROM payment WHERE loan_id IN (SELECT loan_id FROM loans WHERE user_id = ?)";
            PreparedStatement ps1 = con.prepareStatement(sql1);
            ps1.setInt(1, userId);
            ps1.executeUpdate();
            ps1.close();

            String sql2 = "DELETE FROM loans WHERE user_id = ?";
            PreparedStatement ps2 = con.prepareStatement(sql2);
            ps2.setInt(1, userId);
            result = ps2.executeUpdate();
            ps2.close();

            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    private int getCount(String sql, String value) {
        int count = 0;
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            if (value != null) {
                ps.setString(1, value);
            }
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                count = rs.getInt(1);
            }
            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return count;
    }

    private double getApprovedAmount() {
        double total = 0;
        try {
            Connection con = DBConnection.getConnection();
            String sql = "SELECT SUM(amount) FROM loans WHERE status = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, APPROVED);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                total = rs.getDouble(1);
            }
            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return total;
    }

    public DashboardDTO getDashboard() {
        DashboardDTO d = new DashboardDTO();
        d.setTotalCustomers(getCount("SELECT COUNT(*) FROM user WHERE email <> ?", UserDAO.ADMIN_EMAIL));
        d.setTotalLoans(getCount("SELECT COUNT(*) FROM loans", null));
        d.setPendingLoans(getCount("SELECT COUNT(*) FROM loans WHERE status = ?", PENDING));
        d.setApprovedLoans(getCount("SELECT COUNT(*) FROM loans WHERE status = ?", APPROVED));
        d.setRejectedLoans(getCount("SELECT COUNT(*) FROM loans WHERE status = ?", REJECTED));
        d.setApprovedAmount(getApprovedAmount());
        return d;
    }

    public int addPayment(PaymentDTO payment) {
        int result = 0;
        try {
            Connection con = DBConnection.getConnection();
            String sql = "INSERT INTO payment (loan_id, amount, pay_date) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, payment.getLoanId());
            ps.setDouble(2, payment.getAmount());
            ps.setDate(3, java.sql.Date.valueOf(payment.getPayDate()));
            result = ps.executeUpdate();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    public List<PaymentDTO> getPaymentsByUserId(int userId) {
        List<PaymentDTO> list = new ArrayList<PaymentDTO>();
        try {
            Connection con = DBConnection.getConnection();
            String sql = "SELECT p.payment_id, p.loan_id, p.amount, p.pay_date "
                    + "FROM payment p JOIN loans l ON p.loan_id = l.loan_id "
                    + "WHERE l.user_id = ? ORDER BY p.pay_date, p.payment_id";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                PaymentDTO p = new PaymentDTO();
                p.setPaymentId(rs.getInt("payment_id"));
                p.setLoanId(rs.getInt("loan_id"));
                p.setAmount(rs.getDouble("amount"));
                p.setPayDate(rs.getDate("pay_date").toString());
                list.add(p);
            }
            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public double getTotalPaid(int loanId) {
        double total = 0;
        try {
            Connection con = DBConnection.getConnection();
            String sql = "SELECT SUM(amount) FROM payment WHERE loan_id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, loanId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                total = rs.getDouble(1);
            }
            rs.close();
            ps.close();
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return total;
    }
}