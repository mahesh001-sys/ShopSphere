
package com.shopsphere.customer;

import com.shopsphere.common.ApiResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@PreAuthorize("hasRole('ADMIN')")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Customer>> createCustomer(
            @Valid @RequestBody Customer customer) {

        Customer saved = customerService.createCustomer(customer);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Customer created successfully", saved));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Customer>>> getAllCustomers() {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Customers retrieved successfully",
                        customerService.getAllCustomers()));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<Customer>>> getActiveCustomers() {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Active customers retrieved successfully",
                        customerService.getActiveCustomers()));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Customer>>> searchCustomers(
            @RequestParam String keyword) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Customer search completed",
                        customerService.searchCustomers(keyword)));
    }

    @GetMapping("/email")
    public ResponseEntity<ApiResponse<Customer>> getCustomerByEmail(
            @RequestParam String email) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Customer retrieved successfully",
                        customerService.getCustomerByEmail(email)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Customer>> getCustomerById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Customer retrieved successfully",
                        customerService.getCustomerById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Customer>> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody Customer customer) {

        Customer updated = customerService.updateCustomer(id, customer);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Customer updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCustomer(
            @PathVariable Long id) {

        customerService.deleteCustomer(id);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Customer deleted successfully", null));
    }
}
