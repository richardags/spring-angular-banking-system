package com.bank.services;

import com.bank.exceptions.InsufficientFundsException;
import com.bank.models.Account;
import com.bank.models.Movement;
import com.bank.repositories.MovementRepository;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Transactional
public class MovementService {
    private static final BigDecimal DAILY_WITHDRAWAL_LIMIT = new BigDecimal("1000");
    
    @Autowired
    private MovementRepository movementRepository;
    
    @Autowired
    private AccountService accountService;
    
    public Movement createMovement(String accountNumber, BigDecimal amount) {
        Account account = accountService.getAccountByNumber(accountNumber);
        Movement movement = new Movement();
        movement.setType(amount.compareTo(BigDecimal.ZERO) < 0 ? "DEBIT" : "CREDIT");
        
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            if (account.getCurrentBalance().add(amount).compareTo(BigDecimal.ZERO) < 0) {
                throw new InsufficientFundsException("Insufficient funds");
            }
            
            if (amount.abs().compareTo(DAILY_WITHDRAWAL_LIMIT) > 0) {
                throw new RuntimeException("Daily withdrawal limit exceeded");
            }
        }
        
        movement.setDate(LocalDateTime.now());
        movement.setAccount(account);
        movement.setAmount(amount.abs()); // Store the absolute value of the amount
        
        BigDecimal newBalance = account.getCurrentBalance().add(amount);
        movement.setBalance(newBalance);
        account.setCurrentBalance(newBalance);
        
        return movementRepository.save(movement);
    }
    
    public List<Movement> getMovementsByDateRange(String accountNumber, 
                                                LocalDateTime startDate, 
                                                LocalDateTime endDate) {
        return movementRepository.findByAccountAccountNumberAndDateBetween(
            accountNumber, startDate, endDate);
    }
    
    public byte[] generateReport(String accountNumber, LocalDateTime startDate, LocalDateTime endDate) {
        List<Movement> movements = getMovementsByDateRange(accountNumber, startDate, endDate);
        Account account = accountService.getAccountByNumber(accountNumber);
        
        try {
            // Create document with margins (left, right, top, bottom)
            Document document = new Document(PageSize.A4, 36, 36, 60, 36);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PdfWriter.getInstance(document, out);
            
            document.open();
            
            // Title styling
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD);
            Font headingFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
            Font normalFont = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL);
            
            // Add title with spacing
            Paragraph title = new Paragraph("Movement Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);
            
            // Add report header info
            Paragraph accountInfo = new Paragraph();
            accountInfo.add(new Chunk("Account Number: ", headingFont));
            accountInfo.add(new Chunk(accountNumber + "\n", normalFont));
            accountInfo.add(new Chunk("Period: ", headingFont));
            accountInfo.add(new Chunk(startDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + 
                          " to " + endDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + "\n", normalFont));
            accountInfo.add(new Chunk("Initial Balance: ", headingFont));
            accountInfo.add(new Chunk(String.format("$%.2f", account.getInitialBalance()) + "\n", normalFont));
            accountInfo.setSpacingAfter(20);
            document.add(accountInfo);
            
            // Create and style table
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10f);
            table.setSpacingAfter(10f);
            
            // Set column widths
            float[] columnWidths = {3f, 1.5f, 1.5f, 1.5f};
            table.setWidths(columnWidths);
            
            // Add table headers with style
            PdfPCell headerCell;
            String[] headers = {"Date", "Type", "Amount", "Balance"};
            for (String header : headers) {
                headerCell = new PdfPCell(new Phrase(header, headingFont));
                headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                headerCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                headerCell.setPadding(8);
                headerCell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                table.addCell(headerCell);
            }
            
            // Add data rows
            for (Movement movement : movements) {
                PdfPCell cell;
                
                // Date cell
                cell = new PdfPCell(new Phrase(
                    movement.getDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")), 
                    normalFont));
                cell.setHorizontalAlignment(Element.ALIGN_LEFT);
                cell.setPadding(6);
                table.addCell(cell);
                
                // Type cell
                cell = new PdfPCell(new Phrase(movement.getType(), normalFont));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(6);
                table.addCell(cell);
                
                // Amount cell
                cell = new PdfPCell(new Phrase(
                    String.format("$%.2f", movement.getAmount()), 
                    normalFont));
                cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
                cell.setPadding(6);
                table.addCell(cell);
                
                // Balance cell
                cell = new PdfPCell(new Phrase(
                    String.format("$%.2f", movement.getBalance()), 
                    normalFont));
                cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
                cell.setPadding(6);
                table.addCell(cell);
            }
            
            document.add(table);
            document.close();
            
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF report", e);
        }
    }
}
