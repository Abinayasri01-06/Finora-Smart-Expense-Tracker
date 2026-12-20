
package com.expensetracker.controller;

import com.expensetracker.dto.IncomeRequest;
import com.expensetracker.dto.IncomeResponse;
import com.expensetracker.service.IncomeService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/incomes")
public class IncomeController {

    private final IncomeService incomeService;

    public IncomeController(IncomeService incomeService) {
        this.incomeService = incomeService;
    }

    // Add Income
    @PostMapping
    public ResponseEntity<IncomeResponse> addIncome(
            @Valid @RequestBody IncomeRequest request,
            Authentication authentication) {

        IncomeResponse response =
                incomeService.addIncome(request, authentication);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get All Incomes
    @GetMapping
    public ResponseEntity<List<IncomeResponse>> getAllIncomes(
            Authentication authentication) {

        return ResponseEntity.ok(
                incomeService.getAllIncomes(authentication)
        );
    }

    // Get Income By ID
    @GetMapping("/{id}")
    public ResponseEntity<IncomeResponse> getIncomeById(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                incomeService.getIncomeById(id, authentication)
        );
    }

    // Update Income
    @PutMapping("/{id}")
    public ResponseEntity<IncomeResponse> updateIncome(
            @PathVariable Long id,
            @Valid @RequestBody IncomeRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                incomeService.updateIncome(id, request, authentication)
        );
    }

    // Delete Income
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIncome(
            @PathVariable Long id,
            Authentication authentication) {

        incomeService.deleteIncome(id, authentication);

        return ResponseEntity.noContent().build();
    }
}

