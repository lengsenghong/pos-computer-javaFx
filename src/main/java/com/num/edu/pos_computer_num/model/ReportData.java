package com.num.edu.pos_computer_num.model;

/**
 * ReportData - Model class for report table rows
 */
public class ReportData {
    private String date;
    private int orderCount;
    private double revenue;
    private double avgOrder;

    public ReportData() {
    }

    public ReportData(String date, int orderCount, double revenue, double avgOrder) {
        this.date = date;
        this.orderCount = orderCount;
        this.revenue = revenue;
        this.avgOrder = avgOrder;
    }

    // Getters and Setters
    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(int orderCount) {
        this.orderCount = orderCount;
    }

    public double getRevenue() {
        return revenue;
    }

    public void setRevenue(double revenue) {
        this.revenue = revenue;
    }

    public double getAvgOrder() {
        return avgOrder;
    }

    public void setAvgOrder(double avgOrder) {
        this.avgOrder = avgOrder;
    }

    @Override
    public String toString() {
        return "ReportData{" +
                "date='" + date + '\'' +
                ", orderCount=" + orderCount +
                ", revenue=" + revenue +
                ", avgOrder=" + avgOrder +
                '}';
    }
}