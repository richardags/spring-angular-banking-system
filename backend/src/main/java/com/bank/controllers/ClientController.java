package com.bank.controllers;

import com.bank.models.Client;
import com.bank.models.AccountStatement;
import com.bank.models.StatusUpdateRequest;
import com.bank.services.ClientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/clients")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost", "http://localhost:80"})
@Tag(name = "Client", description = "Client management APIs")
public class ClientController {
    @Autowired
    private ClientService clientService;
    
    @Operation(
        summary = "Create a new client",
        description = "Creates a new client with the provided information"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Client created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping
    public ResponseEntity<Client> createClient(@Valid @RequestBody Client client) {
        return new ResponseEntity<>(clientService.createClient(client), HttpStatus.CREATED);
    }
    
    @GetMapping
    public ResponseEntity<List<Client>> getAllClients() {
        return ResponseEntity.ok(clientService.getAllClients());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Client> getClientById(@PathVariable Long id) {
        return ResponseEntity.ok(clientService.getClientById(id));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Client> updateClient(@PathVariable Long id, @RequestBody Client client) {
        return ResponseEntity.ok(clientService.updateClient(id, client));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClient(@PathVariable Long id) {
        clientService.deleteClient(id);
        return ResponseEntity.noContent().build();
    }
    
    @Operation(
        summary = "Update client status",
        description = "Activate or deactivate a client"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Status updated successfully"),
        @ApiResponse(responseCode = "404", description = "Client not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PatchMapping("/{id}/status")
    public ResponseEntity<Client> updateClientStatus(
            @PathVariable Long id,
            @RequestBody StatusUpdateRequest statusUpdate) {
        return ResponseEntity.ok(clientService.updateClientStatus(id, statusUpdate.getStatus()));
    }
    
    @GetMapping(
        value = "/{id}/statement",
        produces = { "application/json", "application/xml" }
    )
    public ResponseEntity<AccountStatement> getAccountStatement(
            @PathVariable Long id,
            @RequestParam(required = false) String accountNumber,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return ResponseEntity.ok(clientService.getAccountStatement(id, accountNumber, startDate, endDate));
    }
}
