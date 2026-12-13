package com.dao;

import java.util.List;

import com.dto.DashboardDTO;
import com.dto.LoanDTO;
import com.dto.PaymentDTO;

public interface LoanDAO {

    String PENDING = "PENDING";
    String APPROVED = "APPROVED";
    String REJECTED = "REJECTED";

    int applyLoan(LoanDTO loan);

    List<LoanDTO> getLoansByUserId(int userId);

    List<LoanDTO> getAllLoans();

    List<LoanDTO> getLoansByStatus(String status);

    LoanDTO getLoanById(int loanId);

    int updateStatus(int loanId, String status);

    int deleteLoansByUserId(int userId);

    DashboardDTO getDashboard();

    int addPayment(PaymentDTO payment);

    List<PaymentDTO> getPaymentsByUserId(int userId);

    double getTotalPaid(int loanId);
}