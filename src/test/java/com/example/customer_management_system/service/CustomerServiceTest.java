package com.example.customer_management_system.service;

import com.example.customer_management_system.dto.CustomerInsightsResponse;
import com.example.customer_management_system.dto.CustomerRequest;
import com.example.customer_management_system.dto.CustomerResponse;
import com.example.customer_management_system.exception.DuplicateEmailException;
import com.example.customer_management_system.exception.ResourceNotFoundException;
import com.example.customer_management_system.model.Customer;
import com.example.customer_management_system.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private CustomerRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new CustomerRequest(
                "Ada", "Lovelace", "ada@example.com",
                "+27 555 0101", "Analytical Engines", "ACTIVE");
    }

    /** Builds a Customer with an id — the entity has no setId(), so reflection is used. */
    private Customer customerWithId(Long id) {
        Customer c = new Customer();
        c.setFirstName("Ada");
        c.setLastName("Lovelace");
        c.setEmail("ada@example.com");
        c.setPhone("+27 555 0101");
        c.setCompany("Analytical Engines");
        c.setStatus("ACTIVE");
        ReflectionTestUtils.setField(c, "id", id);
        return c;
    }

    // ---------- createCustomer ----------

    @Test
    @DisplayName("createCustomer: maps request to entity, saves, and returns response")
    void createCustomer_savesAndReturnsResponse() {
        when(customerRepository.findByEmail("ada@example.com")).thenReturn(Optional.empty());
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer c = invocation.getArgument(0);
            ReflectionTestUtils.setField(c, "id", 1L);
            return c;
        });

        CustomerResponse response = customerService.createCustomer(validRequest);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.firstName()).isEqualTo("Ada");
        assertThat(response.email()).isEqualTo("ada@example.com");
        assertThat(response.status()).isEqualTo("ACTIVE");
        assertThat(response.createdAt()).isNotNull();

        ArgumentCaptor<Customer> captor = ArgumentCaptor.forClass(Customer.class);
        verify(customerRepository).save(captor.capture());
        assertThat(captor.getValue().getCompany()).isEqualTo("Analytical Engines");
    }

    @Test
    @DisplayName("createCustomer: duplicate email throws DuplicateEmailException and never saves")
    void createCustomer_duplicateEmail_throws() {
        when(customerRepository.findByEmail("ada@example.com"))
                .thenReturn(Optional.of(customerWithId(1L)));

        assertThatThrownBy(() -> customerService.createCustomer(validRequest))
                .isInstanceOf(DuplicateEmailException.class)
                .hasMessageContaining("ada@example.com");

        verify(customerRepository, never()).save(any());
    }

    // ---------- getCustomerById ----------

    @Test
    @DisplayName("getCustomerById: found returns response")
    void getCustomerById_found() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customerWithId(1L)));

        CustomerResponse response = customerService.getCustomerById(1L);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.lastName()).isEqualTo("Lovelace");
    }

    @Test
    @DisplayName("getCustomerById: missing throws ResourceNotFoundException")
    void getCustomerById_missing_throws() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.getCustomerById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ---------- updateCustomer ----------

    @Test
    @DisplayName("updateCustomer: same email skips uniqueness lookup and updates fields")
    void updateCustomer_updatesFields() {
        Customer existing = customerWithId(1L);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(customerRepository.save(any(Customer.class))).thenAnswer(inv -> inv.getArgument(0));

        CustomerRequest update = new CustomerRequest(
                "Ada", "King", "ada@example.com",
                "+27 555 0000", "Acme Corp", "LEAD");

        CustomerResponse response = customerService.updateCustomer(1L, update);

        assertThat(response.lastName()).isEqualTo("King");
        assertThat(response.phone()).isEqualTo("+27 555 0000");
        assertThat(response.company()).isEqualTo("Acme Corp");
        assertThat(response.status()).isEqualTo("LEAD");

        verify(customerRepository, never()).findByEmail(anyString());
    }

    @Test
    @DisplayName("updateCustomer: changing to a taken email throws DuplicateEmailException")
    void updateCustomer_newEmailTaken_throws() {
        Customer existing = customerWithId(1L);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(customerRepository.findByEmail("grace@example.com"))
                .thenReturn(Optional.of(customerWithId(2L)));

        CustomerRequest update = new CustomerRequest(
                "Ada", "Lovelace", "grace@example.com",
                null, null, "ACTIVE");

        assertThatThrownBy(() -> customerService.updateCustomer(1L, update))
                .isInstanceOf(DuplicateEmailException.class)
                .hasMessageContaining("grace@example.com");

        verify(customerRepository, never()).save(any());
    }

    @Test
    @DisplayName("updateCustomer: missing id throws ResourceNotFoundException")
    void updateCustomer_missing_throws() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.updateCustomer(99L, validRequest))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ---------- deleteCustomer ----------

    @Test
    @DisplayName("deleteCustomer: existing id is deleted")
    void deleteCustomer_existing() {
        when(customerRepository.existsById(1L)).thenReturn(true);

        customerService.deleteCustomer(1L);

        verify(customerRepository).deleteById(1L);
    }

    @Test
    @DisplayName("deleteCustomer: missing id throws ResourceNotFoundException")
    void deleteCustomer_missing_throws() {
        when(customerRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> customerService.deleteCustomer(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(customerRepository, never()).deleteById(any());
    }

    // ---------- search ----------

    @Test
    @DisplayName("searchByLastName: maps entities to responses")
    void searchByLastName_mapsResponses() {
        when(customerRepository.findByLastNameContainingIgnoreCase("lov"))
                .thenReturn(List.of(customerWithId(1L)));

        List<CustomerResponse> results = customerService.searchByLastName("lov");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).email()).isEqualTo("ada@example.com");
    }

    // ---------- insights ----------

    @Test
    @DisplayName("getInsights: aggregates counts, status breakdown and top companies")
    void getInsights_aggregates() {
        when(customerRepository.count()).thenReturn(6L);
        when(customerRepository.countByStatusGrouped()).thenReturn(List.of(
                new Object[]{"ACTIVE", 3L},
                new Object[]{"LEAD", 2L},
                new Object[]{"INACTIVE", 1L}
        ));
        when(customerRepository.countByCreatedAtAfter(any(LocalDateTime.class))).thenReturn(2L);
        when(customerRepository.findCompaniesByCustomerCount()).thenReturn(List.of(
                new Object[]{"Analytical Engines", 2L},
                new Object[]{"Compilers Inc", 1L}
        ));

        CustomerInsightsResponse insights = customerService.getInsights();

        assertThat(insights.totalCustomers()).isEqualTo(6);
        assertThat(insights.byStatus())
                .containsEntry("ACTIVE", 3L)
                .containsEntry("LEAD", 2L)
                .containsEntry("INACTIVE", 1L);
        assertThat(insights.newCustomersLast30Days()).isEqualTo(2);
        assertThat(insights.topCompanies()).hasSize(2);
        assertThat(insights.topCompanies().get(0).company()).isEqualTo("Analytical Engines");
        assertThat(insights.topCompanies().get(0).count()).isEqualTo(2);
    }
}
