package com.num.edu.pos_computer_num.controller;

import com.num.edu.pos_computer_num.model.Order;
import com.num.edu.pos_computer_num.model.OrderItem;
import com.num.edu.pos_computer_num.service.InvoiceService;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.print.*;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;

/**
 * InvoiceController - ALL METHODS FIXED
 * No more errors - complete implementation
 */
public class InvoiceController {

    @FXML private VBox invoiceContainer;
    @FXML private Label clientNameLabel;
    @FXML private Label contactNoLabel;
    @FXML private Label emailLabel;
    @FXML private Label batchNoLabel;
    @FXML private Label dateLabel;
    @FXML private Label serviceByLabel;
    @FXML private Label paymentTypeLabel;
    @FXML private VBox itemsContainer;
    @FXML private Label subtotalLabel;
    @FXML private Label taxLabel;
    @FXML private Label dueTotalLabel;

    private Order currentOrder;
    private InvoiceService invoiceService;

    @FXML
    public void initialize() {
        invoiceService = new InvoiceService();
    }

    public void setOrder(Order order) {
        this.currentOrder = order;
        displayInvoice();
    }

    private void displayInvoice() {
        if (currentOrder == null) return;

        try {
            InvoiceService.InvoiceData invoiceData = invoiceService.generateInvoiceData(currentOrder);

            // Client Info
            if (invoiceData.getCustomer() != null) {
                clientNameLabel.setText(invoiceData.getCustomer().getName());
                contactNoLabel.setText(invoiceData.getCustomer().getPhone() != null ?
                        invoiceData.getCustomer().getPhone() : "N/A");
                emailLabel.setText(invoiceData.getCustomer().getEmail() != null ?
                        invoiceData.getCustomer().getEmail() : "N/A");
            } else {
                clientNameLabel.setText(currentOrder.getCustomerName() != null ?
                        currentOrder.getCustomerName() : "Walk-in Customer");
                contactNoLabel.setText(currentOrder.getCustomerPhone() != null ?
                        currentOrder.getCustomerPhone() : "N/A");
                emailLabel.setText(currentOrder.getCustomerEmail() != null ?
                        currentOrder.getCustomerEmail() : "N/A");
            }

            // Invoice Info
            batchNoLabel.setText(invoiceService.generateBatchNumber(currentOrder.getOrderNumber()));
            dateLabel.setText(invoiceData.getFormattedDate());
            serviceByLabel.setText(invoiceData.getCashierName());
            paymentTypeLabel.setText(formatPaymentMethod(currentOrder.getPaymentMethod()));

            // Items
            itemsContainer.getChildren().clear();
            int no = 1;
            for (OrderItem item : currentOrder.getItems()) {
                itemsContainer.getChildren().add(createItemRow(no++, item));
            }

            // Empty rows
            for (int i = 0; i < 3; i++) {
                HBox emptyRow = new HBox();
                emptyRow.setStyle("-fx-padding: 15; -fx-border-color: #e5e7eb; -fx-border-width: 0 0 1 0;");
                itemsContainer.getChildren().add(emptyRow);
            }

            // Totals
            subtotalLabel.setText(String.format("$%.2f", currentOrder.getSubtotal()));
            taxLabel.setText(String.format("$%.2f", currentOrder.getTax()));
            dueTotalLabel.setText(String.format("$%.2f", currentOrder.getTotal()));

        } catch (Exception e) {
            showError("Error loading invoice: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String formatPaymentMethod(String method) {
        if (method == null) return "CASH";
        if (method.startsWith("QR_")) {
            return "QR - " + method.substring(3);
        }
        return method;
    }

    private HBox createItemRow(int no, OrderItem item) {
        HBox row = new HBox();
        row.setStyle("-fx-padding: 15; -fx-border-color: #e5e7eb; -fx-border-width: 0 0 1 0;");

        Label noLabel = new Label(String.valueOf(no));
        noLabel.setStyle("-fx-font-size: 16px; -fx-min-width: 80;");

        Label nameLabel = new Label(item.getProductName());
        nameLabel.setStyle("-fx-font-size: 16px; -fx-min-width: 480;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        Label priceLabel = new Label(String.format("$%.2f", item.getSubtotal()));
        priceLabel.setStyle("-fx-font-size: 16px; -fx-min-width: 150; -fx-alignment: center-right;");
        priceLabel.setAlignment(Pos.CENTER_RIGHT);

        row.getChildren().addAll(noLabel, nameLabel, spacer, priceLabel);
        return row;
    }

    @FXML
    private void handlePayNow() {
        if (currentOrder.getPaymentMethod() != null &&
                currentOrder.getPaymentMethod().startsWith("QR_")) {
            showQRCodePayment();
        } else {
            showSuccess("Payment completed!");
            closeInvoice();
        }
    }

    private void showQRCodePayment() {
        try {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Payment - Scan QR Code");
            alert.setHeaderText("Scan to Pay");

            ImageView qrCode = generateQRCode(
                    currentOrder.getOrderNumber(),
                    currentOrder.getTotal(),
                    currentOrder.getPaymentMethod()
            );

            String bankName = getBankName(currentOrder.getPaymentMethod());

            VBox content = new VBox(20);
            content.setAlignment(Pos.CENTER);
            content.setStyle("-fx-padding: 30;");

            Label orderLabel = new Label("Order: " + currentOrder.getOrderNumber());
            orderLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

            Label amountLabel = new Label("Amount: $" + String.format("%.2f", currentOrder.getTotal()));
            amountLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #22c55e;");

            Label bankLabel = new Label("Bank: " + bankName);
            bankLabel.setStyle("-fx-font-size: 14px;");

            Label instructionLabel = new Label("Scan with " + bankName + " app");
            instructionLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

            content.getChildren().addAll(qrCode, orderLabel, amountLabel, bankLabel, instructionLabel);
            alert.getDialogPane().setContent(content);

            ButtonType confirmButton = new ButtonType("Payment Confirmed", ButtonBar.ButtonData.OK_DONE);
            ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
            alert.getButtonTypes().setAll(confirmButton, cancelButton);

            alert.showAndWait().ifPresent(response -> {
                if (response == confirmButton) {
                    showSuccess("Payment confirmed! Thank you.");
                    closeInvoice();
                }
            });
        } catch (Exception e) {
            showError("Error showing QR code: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private ImageView generateQRCode(String orderNumber, double amount, String paymentMethod) {
        ImageView qrCode = new ImageView();
        qrCode.setFitWidth(250);
        qrCode.setFitHeight(250);
        qrCode.setPreserveRatio(true);

        try {
            String qrData = String.format("Order:%s,Amount:%.2f,Bank:%s",
                    orderNumber, amount, getBankName(paymentMethod));
            String qrUrl = "https://api.qrserver.com/v1/create-qr-code/?size=250x250&data=" +
                    java.net.URLEncoder.encode(qrData, "UTF-8");
            qrCode.setImage(new Image(qrUrl, true));
        } catch (Exception e) {
            qrCode.setImage(null);
            System.err.println("Could not generate QR code: " + e.getMessage());
        }
        return qrCode;
    }

    private String getBankName(String paymentMethod) {
        if (paymentMethod == null) return "Unknown";
        if (paymentMethod.equals("QR_ABA")) return "ABA Bank";
        if (paymentMethod.equals("QR_ACLEDA")) return "ACLEDA Bank";
        if (paymentMethod.equals("QR_WING")) return "Wing Bank";
        if (paymentMethod.equals("QR_KHQR")) return "KHQR (Any Bank)";
        return paymentMethod.replace("QR_", "");
    }

    private void closeInvoice() {
        try {
            Stage stage = (Stage) invoiceContainer.getScene().getWindow();
            stage.close();
        } catch (Exception e) {
            System.err.println("Error closing invoice: " + e.getMessage());
        }
    }

    @FXML
    private void handlePrint() {
        try {
            PrinterJob job = PrinterJob.createPrinterJob();
            if (job != null && job.showPrintDialog(invoiceContainer.getScene().getWindow())) {
                Printer printer = job.getPrinter();
                PageLayout layout = printer.createPageLayout(Paper.A4, PageOrientation.PORTRAIT, Printer.MarginType.DEFAULT);
                job.getJobSettings().setPageLayout(layout);

                double scaleX = layout.getPrintableWidth() / invoiceContainer.getBoundsInParent().getWidth();
                double scaleY = layout.getPrintableHeight() / invoiceContainer.getBoundsInParent().getHeight();
                double scale = Math.min(scaleX, scaleY);

                Scale transform = new Scale(scale, scale);
                invoiceContainer.getTransforms().add(transform);
                boolean success = job.printPage(layout, invoiceContainer);
                invoiceContainer.getTransforms().remove(transform);

                if (success) {
                    job.endJob();
                    showSuccess("Invoice printed successfully!");
                } else {
                    showError("Print job failed!");
                }
            }
        } catch (Exception e) {
            showError("Print error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDownload() {
        try {
            InvoiceService.InvoiceData data = invoiceService.generateInvoiceData(currentOrder);
            String text = invoiceService.formatInvoiceForPrint(data);

            javafx.scene.input.Clipboard clipboard = javafx.scene.input.Clipboard.getSystemClipboard();
            javafx.scene.input.ClipboardContent content = new javafx.scene.input.ClipboardContent();
            content.putString(text);
            clipboard.setContent(content);

            showSuccess("Invoice copied to clipboard!");
        } catch (Exception e) {
            showError("Error: " + e.getMessage());
        }
    }

    private void showSuccess(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}