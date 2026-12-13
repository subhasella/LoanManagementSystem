package com.dto;

public class DashboardDTO {

    private int totalCustomers;
    private int totalLoans;
    private int pendingLoans;
    private int approvedLoans;
    private int rejectedLoans;
    private double approvedAmount;

    public DashboardDTO() {
    }

    public int getTotalCustomers() {
        return totalCustomers;
    }

    public void setTotalCustomers(int totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    public int getTotalLoans() {
        return totalLoans;
    }

    public void setTotalLoans(int totalLoans) {
        this.totalLoans = totalLoans;
    }

    public int getPendingLoans() {
        return pendingLoans;
    }

    public void setPendingLoans(int pendingLoans) {
        this.pendingLoans = pendingLoans;
    }

    public int getApprovedLoans() {
        return approvedLoans;
    }

    public void setApprovedLoans(int approvedLoans) {
        this.approvedLoans = approvedLoans;
    }

    public int getRejectedLoans() {
        return rejectedLoans;
    }

    public void setRejectedLoans(int rejectedLoans) {
        this.rejectedLoans = rejectedLoans;
    }

    public double getApprovedAmount() {
        return approvedAmount;
    }

    public void setApprovedAmount(double approvedAmount) {
        this.approvedAmount = approvedAmount;
    }
}