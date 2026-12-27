package com.example.customer_management_system.controller;

import com.example.customer_management_system.dto.PageResponse;
import org.springframework.data.domain.Pageable;
import com.example.customer_management_system.dto.CustomerInsightsResponse;
import com.example.customer_management_system.dto.CustomerRequest;
import com.example.customer_management_system.dto.CustomerResponse;
import com.example.customer_management_system.exception.DuplicateEmailException;
import com.example.customer_management_system.exception.ResourceNotFoundException;
import com.example.customer_management_system.service.CustomerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerService customerService;

    private static final String VALID_REQUEST_JSON = """
            {
              "firstName": "Ada",
              "lastName": "Lovelace",
              "email": "ada@example.com",
              "phone": "+27 555 0101",
              "company": "Analytical Engines",
              "status": "ACTIVE"
            }
            """;

    private CustomerResponse sampleResponse() {
        return new CustomerResponse(
                1L, "Ada", "Lovelace", "ada@example.com",
                "+27 555 0101", "Analytical Engines", "ACTIVE",
                LocalDateTime.of(2026, 12, 17, 12, 0));
    }

    // ---------- POST ----------

    @Test
    @DisplayName("POST /api/v1/customers: valid body returns 201 and created customer")
    void createCustomer_valid_returns201() throws Exception {
        when(customerService.createCustomer(any(CustomerRequest.class)))
                .thenReturn(sampleResponse());

        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Ada"))
                .andExpect(jsonPath("$.email").value("ada@example.com"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @DisplayName("POST /api/v1/customers: invalid body returns 400 with fieldErrors")
    void createCustomer_invalid_returns400() throws Exception {
        String invalid = """
                {
                  "firstName": "",
                  "lastName": "X",
                  "email": "not-an-email",
                  "status": "BANANA"
                }
                """;

        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.firstName").value("First name is required"))
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.status").exists());

        verifyNoInteractions(customerService);
    }

    @Test
    @DisplayName("POST /api/v1/customers: duplicate email returns 409")
    void createCustomer_duplicate_returns409() throws Exception {
        when(customerService.createCustomer(any(CustomerRequest.class)))
                .thenThrow(new DuplicateEmailException(
                        "Customer already exists with email: ada@example.com"));

        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("ada@example.com")));
    }

    @Test
    @DisplayName("POST /api/v1/customers: malformed JSON returns 400")
    void createCustomer_malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ not valid json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Malformed or missing JSON request body"));

        verifyNoInteractions(customerService);
    }

    // ---------- GET ----------

       @Test
    @DisplayName("GET /api/v1/customers: returns paged envelope")
    void getCustomers_returnsPage() throws Exception {
        PageResponse<CustomerResponse> envelope = new PageResponse<>(
                List.of(sampleResponse()), 0, 10, 1L, 1, true);

        when(customerService.getAllCustomers(any(Pageable.class))).thenReturn(envelope);

        mockMvc.perform(get("/api/v1/customers")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].email").value("ada@example.com"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.last").value(true));

        verify(customerService).getAllCustomers(any(Pageable.class));
        verify(customerService, never()).searchByLastName(anyString(), any(Pageable.class));
    }

    @Test
    @DisplayName("GET /api/v1/customers?lastName=lov: delegates to paged search")
    void getCustomers_withLastName_usesPagedSearch() throws Exception {
        PageResponse<CustomerResponse> envelope = new PageResponse<>(
                List.of(sampleResponse()), 0, 10, 1L, 1, true);

        when(customerService.searchByLastName(eq("lov"), any(Pageable.class)))
                .thenReturn(envelope);

        mockMvc.perform(get("/api/v1/customers").param("lastName", "lov"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].lastName").value("Lovelace"));

        verify(customerService).searchByLastName(eq("lov"), any(Pageable.class));
        verify(customerService, never()).getAllCustomers(any(Pageable.class));
    }

    @Test
    @DisplayName("GET /api/v1/customers/{id}: found returns 200")
    void getCustomerById_found_returns200() throws Exception {
        when(customerService.getCustomerById(1L)).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/v1/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("ada@example.com"));
    }

    @Test
    @DisplayName("GET /api/v1/customers/{id}: missing returns 404")
    void getCustomerById_missing_returns404() throws Exception {
        when(customerService.getCustomerById(99L))
                .thenThrow(new ResourceNotFoundException("Customer not found with id: 99"));

        mockMvc.perform(get("/api/v1/customers/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("99")));
    }

    @Test
    @DisplayName("GET /api/v1/customers/abc: non-numeric id returns 400")
    void getCustomerById_nonNumeric_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/customers/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("id")));

        verifyNoInteractions(customerService);
    }

    @Test
    @DisplayName("GET /api/v1/customers/insights: returns aggregated insights")
    void getInsights_returns200() throws Exception {
        when(customerService.getInsights()).thenReturn(new CustomerInsightsResponse(
                6L,
                Map.of("ACTIVE", 3L, "LEAD", 2L, "INACTIVE", 1L),
                2L,
                List.of(new CustomerInsightsResponse.CompanyCount("Analytical Engines", 2L))));

        mockMvc.perform(get("/api/v1/customers/insights"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCustomers").value(6))
                .andExpect(jsonPath("$.byStatus.ACTIVE").value(3))
                .andExpect(jsonPath("$.newCustomersLast30Days").value(2))
                .andExpect(jsonPath("$.topCompanies", hasSize(1)))
                .andExpect(jsonPath("$.topCompanies[0].company").value("Analytical Engines"))
                .andExpect(jsonPath("$.topCompanies[0].count").value(2));

        verify(customerService).getInsights();
    }

    // ---------- PUT ----------

    @Test
    @DisplayName("PUT /api/v1/customers/{id}: valid body returns 200")
    void updateCustomer_valid_returns200() throws Exception {
        when(customerService.updateCustomer(eq(1L), any(CustomerRequest.class)))
                .thenReturn(sampleResponse());

        mockMvc.perform(put("/api/v1/customers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("PUT /api/v1/customers/{id}: missing customer returns 404")
    void updateCustomer_missing_returns404() throws Exception {
        when(customerService.updateCustomer(eq(99L), any(CustomerRequest.class)))
                .thenThrow(new ResourceNotFoundException("Customer not found with id: 99"));

        mockMvc.perform(put("/api/v1/customers/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST_JSON))
                .andExpect(status().isNotFound());
    }

    // ---------- DELETE ----------

    @Test
    @DisplayName("DELETE /api/v1/customers/{id}: existing returns 204")
    void deleteCustomer_existing_returns204() throws Exception {
        doNothing().when(customerService).deleteCustomer(1L);

        mockMvc.perform(delete("/api/v1/customers/1"))
                .andExpect(status().isNoContent());

        verify(customerService).deleteCustomer(1L);
    }

    @Test
    @DisplayName("DELETE /api/v1/customers/{id}: missing returns 404")
    void deleteCustomer_missing_returns404() throws Exception {
        doThrow(new ResourceNotFoundException("Customer not found with id: 99"))
                .when(customerService).deleteCustomer(99L);

        mockMvc.perform(delete("/api/v1/customers/99"))
                .andExpect(status().isNotFound());
    }
}