package com.bank.controllers;

import com.bank.models.Movement;
import com.bank.models.MovementRequest;
import com.bank.services.MovementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/movements")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost", "http://localhost:80"})
@Tag(name = "Movement", description = "Movement management APIs")
public class MovementController {
    @Autowired
    private MovementService movementService;
    
    @Operation(
        summary = "Create a new movement",
        description = "Creates a new movement (debit or credit) for an account"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Movement created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input or business rule violation"),
        @ApiResponse(responseCode = "404", description = "Account not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping
    public ResponseEntity<Movement> createMovement(
            @RequestBody MovementRequest request) {
        try {
            return ResponseEntity.ok(
                movementService.createMovement(request.getAccountNumber(), request.getAmount()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping
    public ResponseEntity<List<Movement>> getMovements(
            @RequestParam String accountNumber,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        try {
            LocalDateTime start = null, end = null;
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ISO_DATE_TIME;
                start = LocalDateTime.parse(startDate, formatter);
                end = LocalDateTime.parse(endDate, formatter);
            } catch (Exception e1) {
                DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
                start = LocalDateTime.parse(startDate, formatter);
                end = LocalDateTime.parse(endDate, formatter);
            }
            
            return ResponseEntity.ok(
                movementService.getMovementsByDateRange(accountNumber, start, end));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/report")
    public ResponseEntity<byte[]> generateReport(
            @RequestParam String accountNumber,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        try {
            LocalDateTime start = null, end = null;
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ISO_DATE_TIME;
                start = LocalDateTime.parse(startDate, formatter);
                end = LocalDateTime.parse(endDate, formatter);
            } catch (Exception e1) {
                try {
                    // Try with just the date part
                    start = LocalDateTime.parse(startDate.split("\\.")[0]);
                    end = LocalDateTime.parse(endDate.split("\\.")[0]);
                } catch (Exception e2) {
                    // If it's just a date without time, add the time part
                    start = LocalDateTime.parse(startDate + "T00:00:00");
                    end = LocalDateTime.parse(endDate + "T23:59:59");
                }
            }
            
            byte[] report = movementService.generateReport(accountNumber, start, end);
            return ResponseEntity.ok()
                .header("Content-Type", "application/pdf")
                .header("Content-Disposition", "attachment; filename=movements-report.pdf")
                .header("Access-Control-Expose-Headers", "Content-Disposition")
                .body(report);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}
