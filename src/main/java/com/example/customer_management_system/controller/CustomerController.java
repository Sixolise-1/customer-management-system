package com.example.customer_management_system.controller;

import com.example.customer_management_system.dto.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import com.example.customer_management_system.dto.CustomerInsightsResponse;
import com.example.customer_management_system.dto.CustomerRequest;
import com.example.customer_management_system.dto.CustomerResponse;
import com.example.customer_management_system.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponse createCustomer(@Valid @RequestBody CustomerRequest request) {
        return customerService.createCustomer(request);
    }

    @GetMapping
    public PageResponse<CustomerResponse> getCustomers(
            @RequestParam(required = false) String lastName,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {

        if (lastName != null && !lastName.isBlank()) {
            return customerService.searchByLastName(lastName, pageable);
        }
        return customerService.getAllCustomers(pageable);
    }

    @GetMapping("/{id}")
    public CustomerResponse getCustomerById(@PathVariable Long id) {
        return customerService.getCustomerById(id);
    }

    @PutMapping("/{id}")
    public CustomerResponse updateCustomer(@PathVariable Long id,
                                           @Valid @RequestBody CustomerRequest request) {
        return customerService.updateCustomer(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
    }
    
    @GetMapping("/insights")
    public CustomerInsightsResponse getInsights() {
        return customerService.getInsights();
    }
}
