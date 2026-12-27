package com.example.customer_management_system.service;

import com.example.customer_management_system.dto.PageResponse;
import org.springframework.data.domain.Pageable;
import com.example.customer_management_system.dto.CustomerInsightsResponse;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import com.example.customer_management_system.dto.CustomerRequest;
import com.example.customer_management_system.dto.CustomerResponse;
import com.example.customer_management_system.exception.DuplicateEmailException;
import com.example.customer_management_system.exception.ResourceNotFoundException;
import com.example.customer_management_system.model.Customer;
import com.example.customer_management_system.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request) {
        customerRepository.findByEmail(request.email()).ifPresent(existing -> {
            throw new DuplicateEmailException(
                    "Customer already exists with email: " + request.email());
        });

        Customer customer = new Customer();
        request.applyTo(customer);

        return CustomerResponse.from(customerRepository.save(customer));
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(CustomerResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        return CustomerResponse.from(findCustomerOrThrow(id));
    }

    @Transactional
    public CustomerResponse updateCustomer(Long id, CustomerRequest request) {
        Customer existing = findCustomerOrThrow(id);

        if (!request.email().equals(existing.getEmail())) {
            customerRepository.findByEmail(request.email()).ifPresent(other -> {
                throw new DuplicateEmailException(
                        "Email already in use: " + request.email());
            });
        }

        request.applyTo(existing);

        return CustomerResponse.from(customerRepository.save(existing));
    }

    @Transactional
    public void deleteCustomer(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Customer not found with id: " + id);
        }
        customerRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> searchByLastName(String lastName) {
        return customerRepository.findByLastNameContainingIgnoreCase(lastName).stream()
                .map(CustomerResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public long countByStatus(String status) {
        return customerRepository.countByStatus(status);
    }

    /** Internal helper: fetches the entity or throws 404. */
    private Customer findCustomerOrThrow(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with id: " + id));
    }
    
    @Transactional(readOnly = true)
    public CustomerInsightsResponse getInsights() {
        long total = customerRepository.count();

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (Object[] row : customerRepository.countByStatusGrouped()) {
            String status = row[0] == null ? "UNKNOWN" : (String) row[0];
            byStatus.put(status, ((Number) row[1]).longValue());
        }

        long last30Days = customerRepository.countByCreatedAtAfter(
                LocalDateTime.now().minusDays(30));

        var topCompanies = customerRepository.findCompaniesByCustomerCount().stream()
                .limit(5)
                .map(row -> new CustomerInsightsResponse.CompanyCount(
                        (String) row[0], ((Number) row[1]).longValue()))
                .toList();

        return new CustomerInsightsResponse(total, byStatus, last30Days, topCompanies);
    }
    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> getAllCustomers(Pageable pageable) {
        return PageResponse.from(
                customerRepository.findAll(pageable).map(CustomerResponse::from));
    }

    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> searchByLastName(String lastName, Pageable pageable) {
        return PageResponse.from(
                customerRepository.findByLastNameContainingIgnoreCase(lastName, pageable)
                        .map(CustomerResponse::from));
    }
    
    
}