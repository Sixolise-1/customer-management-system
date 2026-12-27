package com.example.customer_management_system.repository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.example.customer_management_system.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByEmail(String email);
    List<Customer> findByLastNameContainingIgnoreCase(String lastName);
    long countByStatus(String status);
    
@Query("SELECT c.status, COUNT(c) FROM Customer c GROUP BY c.status")
List<Object[]> countByStatusGrouped();

@Query("SELECT c.company, COUNT(c) FROM Customer c " +
       "WHERE c.company IS NOT NULL AND c.company <> '' " +
       "GROUP BY c.company ORDER BY COUNT(c) DESC")
List<Object[]> findCompaniesByCustomerCount();

long countByCreatedAtAfter(LocalDateTime cutoff);
Page<Customer> findByLastNameContainingIgnoreCase(String lastName, Pageable pageable);

}