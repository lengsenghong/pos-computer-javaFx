package com.num.edu.pos_computer_num.service;

import com.num.edu.pos_computer_num.dao.CustomerDAO;
import com.num.edu.pos_computer_num.dao.OrderDAO;
import com.num.edu.pos_computer_num.model.Customer;
import com.num.edu.pos_computer_num.model.Order;
import com.num.edu.pos_computer_num.model.OrderItem;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * InvoiceService - UPDATED VERSION
 * Service class for managing invoice data and operations
 */
public class InvoiceService {

    private CustomerDAO customerDAO;
    private OrderDAO orderDAO;

    public InvoiceService() {
        this.customerDAO = new CustomerDAO();
        this.orderDAO = new OrderDAO();
    }

    /**
     * Generate invoice data for display
     */
    public InvoiceData generateInvoiceData(Order order) throws SQLException {
        // Load complete order if needed
        if (order.getItems() == null || order.getItems().isEmpty()) {
            Order fullOrder = orderDAO.getById(order.getId());
            if (fullOrder != null) {
                order = fullOrder;
            }
        }

        // Get customer information (optional)
        Customer customer = null;
        if (order.getCustomerName() != null && !order.getCustomerName().isEmpty()) {
            // Customer info already in order
            customer = new Customer();
            customer.setName(order.getCustomerName());
            customer.setPhone(order.getCustomerPhone());
            customer.setEmail(order.getCustomerEmail());
        }

        // Create invoice data
        InvoiceData invoiceData = new InvoiceData();
        invoiceData.setOrder(order);
        invoiceData.setCustomer(customer);

        // Format date
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        String dateStr = order.getCreatedAt() != null ?
                order.getCreatedAt().toLocalDateTime().format(formatter) :
                LocalDateTime.now().format(formatter);
        invoiceData.setFormattedDate(dateStr);

        // Set cashier name
        String cashierName = order.getCashierName() != null ?
                order.getCashierName() :
                SessionManager.getInstance().getCurrentUser().getFullName();
        invoiceData.setCashierName(cashierName);

        return invoiceData;
    }

    /**
     * Format invoice for printing (Text format)
     */
    public String formatInvoiceForPrint(InvoiceData invoiceData) {
        StringBuilder sb = new StringBuilder();
        Order order = invoiceData.getOrder();
        Customer customer = invoiceData.getCustomer();

        sb.append("========================================\n");
        sb.append("              INVOICE                   \n");
        sb.append("========================================\n\n");

        sb.append("Invoice No: ").append(order.getOrderNumber()).append("\n");
        sb.append("Date: ").append(invoiceData.getFormattedDate()).append("\n");
        sb.append("Cashier: ").append(invoiceData.getCashierName()).append("\n\n");

        sb.append("Customer Information:\n");
        if (customer != null) {
            sb.append("Name: ").append(customer.getName()).append("\n");
            if (customer.getPhone() != null && !customer.getPhone().isEmpty()) {
                sb.append("Phone: ").append(customer.getPhone()).append("\n");
            }
            if (customer.getEmail() != null && !customer.getEmail().isEmpty()) {
                sb.append("Email: ").append(customer.getEmail()).append("\n");
            }
        } else {
            sb.append("Name: Walk-in Customer\n");
        }
        sb.append("\n");

        sb.append("Payment Type: ").append(order.getPaymentMethod() != null ? order.getPaymentMethod() : "CASH").append("\n\n");

        sb.append("----------------------------------------\n");
        sb.append("Items:\n");
        sb.append("----------------------------------------\n");

        int no = 1;
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                sb.append(String.format("%-3d %-30s $%8.2f\n",
                        no++,
                        item.getProductName(),
                        item.getSubtotal()));
            }
        }

        sb.append("----------------------------------------\n");
        sb.append(String.format("Subtotal: %20s $%.2f\n", "", order.getSubtotal()));
        sb.append(String.format("Tax (10%%): %19s $%.2f\n", "", order.getTax()));
        sb.append("========================================\n");
        sb.append(String.format("TOTAL: %24s $%.2f\n", "", order.getTotal()));
        sb.append("========================================\n\n");

        sb.append("Thank you for your business!\n");
        sb.append("Cambodia, PhnomPenh\n");
        sb.append("Khan Pou Senchey, Songkat Kakab 1\n");

        return sb.toString();
    }

    /**
     * Format invoice for HTML printing
     */
    public String formatInvoiceForHTMLPrint(InvoiceData invoiceData) {
        StringBuilder html = new StringBuilder();
        Order order = invoiceData.getOrder();
        Customer customer = invoiceData.getCustomer();

        html.append("<!DOCTYPE html><html><head>");
        html.append("<style>");
        html.append("body { font-family: Arial, sans-serif; padding: 40px; }");
        html.append("h1 { text-align: center; font-size: 48px; margin-bottom: 40px; }");
        html.append(".info { margin-bottom: 30px; }");
        html.append(".info-row { display: flex; justify-content: space-between; margin-bottom: 10px; }");
        html.append(".info-label { font-weight: bold; }");
        html.append("table { width: 100%; border-collapse: collapse; margin: 30px 0; }");
        html.append("th, td { padding: 10px; text-align: left; border-bottom: 1px solid #ddd; }");
        html.append("th { font-weight: bold; background-color: #f5f5f5; }");
        html.append(".totals { text-align: right; margin-top: 20px; }");
        html.append(".total-row { display: flex; justify-content: flex-end; margin: 10px 0; }");
        html.append(".total-label { margin-right: 50px; font-weight: bold; }");
        html.append(".grand-total { font-size: 20px; font-weight: bold; border-top: 2px solid #000; padding-top: 10px; }");
        html.append(".footer { text-align: center; margin-top: 50px; border-top: 1px solid #ddd; padding-top: 20px; }");
        html.append("</style></head><body>");

        html.append("<h1>INVOICE</h1>");

        html.append("<div class='info'>");
        html.append("<div class='info-row'>");
        html.append("<div><span class='info-label'>Client Name:</span> ").append(customer != null ? customer.getName() : "Walk-in Customer").append("</div>");
        html.append("<div><span class='info-label'>Batch No:</span> ").append(order.getOrderNumber()).append("</div>");
        html.append("</div>");

        html.append("<div class='info-row'>");
        html.append("<div><span class='info-label'>Contact No:</span> ").append(customer != null && customer.getPhone() != null ? customer.getPhone() : "N/A").append("</div>");
        html.append("<div><span class='info-label'>Date:</span> ").append(invoiceData.getFormattedDate()).append("</div>");
        html.append("</div>");

        html.append("<div class='info-row'>");
        html.append("<div><span class='info-label'>Email:</span> ").append(customer != null && customer.getEmail() != null ? customer.getEmail() : "N/A").append("</div>");
        html.append("<div><span class='info-label'>Service by:</span> ").append(invoiceData.getCashierName()).append("</div>");
        html.append("</div>");

        html.append("<div class='info-row'>");
        html.append("<div></div>");
        html.append("<div><span class='info-label'>Payment Type:</span> ").append(order.getPaymentMethod() != null ? order.getPaymentMethod() : "CASH").append("</div>");
        html.append("</div>");
        html.append("</div>");

        html.append("<table>");
        html.append("<thead><tr><th>No</th><th>Description</th><th style='text-align:right;'>Line Total</th></tr></thead>");
        html.append("<tbody>");

        int no = 1;
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                html.append("<tr>");
                html.append("<td>").append(no++).append("</td>");
                html.append("<td>").append(item.getProductName()).append("</td>");
                html.append("<td style='text-align:right;'>$").append(String.format("%.2f", item.getSubtotal())).append("</td>");
                html.append("</tr>");
            }
        }

        html.append("</tbody></table>");

        html.append("<div class='totals'>");
        html.append("<div class='total-row'><span class='total-label'>Sub Total</span><span>$").append(String.format("%.2f", order.getSubtotal())).append("</span></div>");
        html.append("<div class='total-row'><span class='total-label'>Tax</span><span>$").append(String.format("%.2f", order.getTax())).append("</span></div>");
        html.append("<div class='total-row grand-total'><span class='total-label'>Due Total</span><span>$").append(String.format("%.2f", order.getTotal())).append("</span></div>");
        html.append("</div>");

        html.append("<div class='footer'>");
        html.append("<p>Thank you for your business!</p>");
        html.append("<p>Cambodia, PhnomPenh<br>Khan Pou Senchey, Songkat Kakab 1</p>");
        html.append("</div>");

        html.append("</body></html>");

        return html.toString();
    }

    /**
     * Calculate invoice totals
     */
    public Map<String, Double> calculateTotals(Order order) {
        Map<String, Double> totals = new HashMap<>();
        totals.put("subtotal", order.getSubtotal());
        totals.put("tax", order.getTax());
        totals.put("discount", order.getDiscount());
        totals.put("total", order.getTotal());
        return totals;
    }

    /**
     * Validate invoice data
     */
    public boolean validateInvoiceData(Order order) {
        if (order == null) return false;
        if (order.getOrderNumber() == null || order.getOrderNumber().isEmpty()) return false;
        if (order.getItems() == null || order.getItems().isEmpty()) return false;
        if (order.getTotal() <= 0) return false;
        return true;
    }

    /**
     * Generate batch number (same as order number)
     */
    public String generateBatchNumber(String orderNumber) {
        // Extract numbers from order number
        String numbers = orderNumber.replaceAll("[^0-9]", "");
        return numbers.isEmpty() ? "000000" : numbers;
    }

    /**
     * Inner class to hold invoice data
     */
    public static class InvoiceData {
        private Order order;
        private Customer customer;
        private String formattedDate;
        private String cashierName;

        public Order getOrder() {
            return order;
        }

        public void setOrder(Order order) {
            this.order = order;
        }

        public Customer getCustomer() {
            return customer;
        }

        public void setCustomer(Customer customer) {
            this.customer = customer;
        }

        public String getFormattedDate() {
            return formattedDate;
        }

        public void setFormattedDate(String formattedDate) {
            this.formattedDate = formattedDate;
        }

        public String getCashierName() {
            return cashierName;
        }

        public void setCashierName(String cashierName) {
            this.cashierName = cashierName;
        }
    }
}