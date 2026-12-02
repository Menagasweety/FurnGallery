package com.FurnGallery.service.impl;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.FurnGallery.model.Order;
import com.FurnGallery.model.OrderItem;
import com.FurnGallery.service.InvoiceService;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

@Service
public class InvoiceServiceItextImpl implements InvoiceService {

    @Override
    public byte[] generateInvoice(Order order) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            Table headerTable = new Table(2);
            headerTable.setWidth(UnitValue.createPercentValue(100));

            try {
                InputStream logoStream = getClass().getResourceAsStream("/static/images/furngallery-logo.png");
                if (logoStream != null) {
                    byte[] logoBytes = logoStream.readAllBytes();
                    Image logo = new Image(ImageDataFactory.create(logoBytes));
                    logo.setWidth(100);
                    logo.setHeight(50);
                    Cell logoCell = new Cell().add(logo).setBorder(null);
                    headerTable.addCell(logoCell);
                } else {
                    java.io.File logoFile = new java.io.File("src/main/resources/static/images/furngallery-logo.png");
                    if (logoFile.exists()) {
                        Image logo = new Image(ImageDataFactory.create(logoFile.getAbsolutePath()));
                        logo.setWidth(100);
                        logo.setHeight(50);
                        Cell logoCell = new Cell().add(logo).setBorder(null);
                        headerTable.addCell(logoCell);
                    } else {
                        throw new Exception("Logo file not found");
                    }
                }
            } catch (Exception e) {
                Paragraph textLogo = new Paragraph("FurnGallery")
                        .setFontSize(24)
                        .setBold()
                        .setTextAlignment(TextAlignment.LEFT);
                Cell textLogoCell = new Cell().add(textLogo).setBorder(null);
                headerTable.addCell(textLogoCell);
            }

            Paragraph companyInfo = new Paragraph();
            companyInfo.add(new Paragraph("FurnGallery").setBold().setFontSize(14));
            companyInfo.add(new Paragraph("123 Furniture Street").setFontSize(10));
            companyInfo.add(new Paragraph("Design District, NY 10001").setFontSize(10));
            companyInfo.add(new Paragraph("GST: 27AAAPL1234C1Z5").setFontSize(10));
            companyInfo.add(new Paragraph("CIN: U12345DL2026PTC123456").setFontSize(10));

            Cell infoCell = new Cell().add(companyInfo).setBorder(null).setTextAlignment(TextAlignment.RIGHT);
            headerTable.addCell(infoCell);

            document.add(headerTable);
            document.add(new Paragraph("\n"));

            Paragraph invoiceTitle = new Paragraph("TAX INVOICE")
                    .setFontSize(24)
                    .setBold()
                    .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setPadding(10)
                    .setMarginBottom(20);
            document.add(invoiceTitle);

            Table detailsTable = new Table(2);
            detailsTable.setWidth(UnitValue.createPercentValue(100));

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy");

            Table leftDetails = new Table(2);
            leftDetails.setWidth(UnitValue.createPercentValue(100));

            leftDetails.addCell(new Cell().add(new Paragraph("Invoice No:")).setBorder(null).setBold());
            leftDetails.addCell(new Cell().add(new Paragraph("INV-" + order.getOrderId())).setBorder(null));

            leftDetails.addCell(new Cell().add(new Paragraph("Invoice Date:")).setBorder(null).setBold());
            leftDetails.addCell(new Cell().add(new Paragraph(order.getOrderDate().format(formatter))).setBorder(null));

            leftDetails.addCell(new Cell().add(new Paragraph("Order No:")).setBorder(null).setBold());
            leftDetails.addCell(new Cell().add(new Paragraph(order.getOrderId())).setBorder(null));

            leftDetails.addCell(new Cell().add(new Paragraph("Order Date:")).setBorder(null).setBold());
            leftDetails.addCell(new Cell().add(new Paragraph(order.getOrderDate().format(formatter))).setBorder(null));

            Cell leftCell = new Cell().add(leftDetails).setBorder(null);
            detailsTable.addCell(leftCell);

            Table rightDetails = new Table(2);
            rightDetails.setWidth(UnitValue.createPercentValue(100));

            rightDetails.addCell(new Cell().add(new Paragraph("Payment Method:")).setBorder(null).setBold());
            rightDetails.addCell(new Cell().add(new Paragraph(getPaymentMethodDisplay(order.getPaymentMethod()))).setBorder(null));

            rightDetails.addCell(new Cell().add(new Paragraph("Payment Status:")).setBorder(null).setBold());

            Cell paymentStatusCell = new Cell().add(new Paragraph(order.getPaymentStatus()))
                    .setBorder(null)
                    .setFontColor("PAID".equalsIgnoreCase(order.getPaymentStatus()) ? ColorConstants.GREEN : ColorConstants.RED)
                    .setBold();
            rightDetails.addCell(paymentStatusCell);

            String supplyState = order.getShippingState() != null && !order.getShippingState().isEmpty()
                    ? order.getShippingState()
                    : order.getUser().getState();

            rightDetails.addCell(new Cell().add(new Paragraph("Place of Supply:")).setBorder(null).setBold());
            rightDetails.addCell(new Cell().add(new Paragraph(supplyState)).setBorder(null));

            Cell rightCell = new Cell().add(rightDetails).setBorder(null).setTextAlignment(TextAlignment.RIGHT);
            detailsTable.addCell(rightCell);

            document.add(detailsTable);
            document.add(new Paragraph("\n"));

            String shippingName = order.getShippingName() != null && !order.getShippingName().isEmpty()
                    ? order.getShippingName()
                    : order.getUser().getName();

            String shippingCity = order.getShippingCity() != null && !order.getShippingCity().isEmpty()
                    ? order.getShippingCity()
                    : order.getUser().getCity();

            String shippingState = order.getShippingState() != null && !order.getShippingState().isEmpty()
                    ? order.getShippingState()
                    : order.getUser().getState();

            String shippingPincode = order.getShippingPincode() != null && !order.getShippingPincode().isEmpty()
                    ? order.getShippingPincode()
                    : order.getUser().getPincode();

            String shippingMobile = order.getShippingMobile() != null && !order.getShippingMobile().isEmpty()
                    ? order.getShippingMobile()
                    : order.getUser().getMobileNumber();

            Table customerTable = new Table(2);
            customerTable.setWidth(UnitValue.createPercentValue(100));

            Paragraph billTo = new Paragraph();
            billTo.add(new Paragraph("Bill To:").setBold().setFontSize(12));
            billTo.add(new Paragraph(shippingName).setFontSize(10));
            billTo.add(new Paragraph(order.getShippingAddress()).setFontSize(10));
            billTo.add(new Paragraph(shippingCity + ", " + shippingState + " - " + shippingPincode).setFontSize(10));
            billTo.add(new Paragraph("Phone: " + shippingMobile).setFontSize(10));
            billTo.add(new Paragraph("Email: " + order.getUser().getEmail()).setFontSize(10));

            Cell billCell = new Cell().add(billTo).setPadding(10).setBorder(null);
            customerTable.addCell(billCell);

            Paragraph shipTo = new Paragraph();
            shipTo.add(new Paragraph("Ship To:").setBold().setFontSize(12));
            shipTo.add(new Paragraph(shippingName).setFontSize(10));
            shipTo.add(new Paragraph(order.getShippingAddress()).setFontSize(10));
            shipTo.add(new Paragraph(shippingCity + ", " + shippingState + " - " + shippingPincode).setFontSize(10));
            shipTo.add(new Paragraph("Phone: " + shippingMobile).setFontSize(10));

            Cell shipCell = new Cell().add(shipTo).setPadding(10).setBorder(null);
            customerTable.addCell(shipCell);

            document.add(customerTable);
            document.add(new Paragraph("\n"));

            Table table = new Table(6);
            table.setWidth(UnitValue.createPercentValue(100));

            String[] headers = {"Sl No.", "Item", "Description", "Price (₹)", "Qty", "Total (₹)"};

            for (String header : headers) {
                Cell headerCell = new Cell()
                        .add(new Paragraph(header).setBold())
                        .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                        .setTextAlignment(TextAlignment.CENTER)
                        .setPadding(8);
                table.addCell(headerCell);
            }

            int slNo = 1;
            for (OrderItem item : order.getItems()) {
                String description = item.getProduct().getCategory();
                if (item.getSize() != null && !item.getSize().isEmpty()) {
                    description += " | Size: " + item.getSize();
                }

                double itemPrice = item.getPrice();
                int quantity = item.getQuantity();
                double rowTotal = itemPrice * quantity;

                table.addCell(new Cell().add(new Paragraph(String.valueOf(slNo++))).setTextAlignment(TextAlignment.CENTER));
                table.addCell(new Cell().add(new Paragraph(item.getProduct().getTitle())));
                table.addCell(new Cell().add(new Paragraph(description)));
                table.addCell(new Cell().add(new Paragraph("₹" + formatPrice(itemPrice))).setTextAlignment(TextAlignment.RIGHT));
                table.addCell(new Cell().add(new Paragraph(String.valueOf(quantity))).setTextAlignment(TextAlignment.CENTER));
                table.addCell(new Cell().add(new Paragraph("₹" + formatPrice(rowTotal))).setTextAlignment(TextAlignment.RIGHT));
            }

            document.add(table);
            document.add(new Paragraph("\n"));

            double itemSubtotal = order.getSubtotal();
            double shippingCharge = order.getShippingCharge();
            double taxableAmount = itemSubtotal + shippingCharge;
            double gst = order.getGst();
            double grandTotal = order.getTotalAmount();

            Table totalTable = new Table(2);
            totalTable.setWidth(UnitValue.createPercentValue(40));
            totalTable.setHorizontalAlignment(HorizontalAlignment.RIGHT);

            totalTable.addCell(new Cell().add(new Paragraph("Items Subtotal:").setBold())
                    .setBorder(null).setTextAlignment(TextAlignment.RIGHT));
            totalTable.addCell(new Cell().add(new Paragraph("₹" + formatPrice(itemSubtotal)))
                    .setBorder(null).setTextAlignment(TextAlignment.RIGHT));

            totalTable.addCell(new Cell().add(new Paragraph("Shipping Charge:").setBold())
                    .setBorder(null).setTextAlignment(TextAlignment.RIGHT));
            totalTable.addCell(new Cell().add(new Paragraph("₹" + formatPrice(shippingCharge)))
                    .setBorder(null).setTextAlignment(TextAlignment.RIGHT));

            totalTable.addCell(new Cell().add(new Paragraph("Taxable Amount:").setBold())
                    .setBorder(null).setTextAlignment(TextAlignment.RIGHT));
            totalTable.addCell(new Cell().add(new Paragraph("₹" + formatPrice(taxableAmount)))
                    .setBorder(null).setTextAlignment(TextAlignment.RIGHT));

            totalTable.addCell(new Cell().add(new Paragraph("GST (18%):").setBold())
                    .setBorder(null).setTextAlignment(TextAlignment.RIGHT));
            totalTable.addCell(new Cell().add(new Paragraph("₹" + formatPrice(gst)))
                    .setBorder(null).setTextAlignment(TextAlignment.RIGHT));

            totalTable.addCell(new Cell().add(new Paragraph("GRAND TOTAL:").setBold().setFontSize(12))
                    .setBorder(null)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setPaddingTop(10));
            totalTable.addCell(new Cell().add(new Paragraph("₹" + formatPrice(grandTotal)).setBold().setFontSize(12))
                    .setBorder(null)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setPaddingTop(10)
                    .setFontColor(ColorConstants.RED));

            document.add(totalTable);

            document.add(new Paragraph("\n"));
            document.add(new Paragraph("Amount in words: " + convertToWords(grandTotal))
                    .setFontSize(10)
                    .setItalic());

            document.add(new Paragraph("\n"));
            Table termsTable = new Table(1);
            termsTable.setWidth(UnitValue.createPercentValue(100));

            Paragraph terms = new Paragraph();
            terms.add(new Paragraph("Terms and Conditions:").setBold().setFontSize(10));
            terms.add(new Paragraph("1. This is a computer generated invoice - No signature required").setFontSize(9));
            terms.add(new Paragraph("2. 7 Days Replacement Guarantee*").setFontSize(9));
            terms.add(new Paragraph("3. Goods once sold will not be taken back or exchanged after 7 days").setFontSize(9));
            terms.add(new Paragraph("4. All disputes are subject to Delhi jurisdiction").setFontSize(9));

            Cell termsCell = new Cell().add(terms)
                    .setBorder(null)
                    .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                    .setPadding(10);
            termsTable.addCell(termsCell);

            document.add(termsTable);

            document.add(new Paragraph("\n"));
            Paragraph footer = new Paragraph("Thank you for shopping with FurnGallery! Visit us again at www.furngallery.com")
                    .setFontSize(10)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontColor(ColorConstants.BLUE);
            document.add(footer);

            document.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return baos.toByteArray();
    }

    private String formatPrice(double price) {
        return String.format("%,.2f", price);
    }

    private String getPaymentMethodDisplay(String method) {
        switch (method) {
            case "COD":
                return "Cash on Delivery";
            case "CARD":
                return "Credit/Debit Card";
            case "UPI":
                return "UPI Payment";
            case "PART":
                return "Part Payment";
            default:
                return method;
        }
    }

    private String convertToWords(double amount) {
        long rupees = (long) amount;
        int paise = (int) Math.round((amount - rupees) * 100);

        if (paise > 0) {
            return rupees + " Rupees and " + paise + " Paise Only";
        } else {
            return rupees + " Rupees Only";
        }
    }

    @Override
    public String getInvoiceFilename(Order order) {
        return "INVOICE_" + order.getOrderId() + ".pdf";
    }
}