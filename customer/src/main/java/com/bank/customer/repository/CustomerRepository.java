package com.bank.customer.repository;

import com.bank.customer.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<CustomerEntity, String> {

    // Return max customerId as String (lexical max due to fixed length numeric strings)
    @Query("SELECT MAX(c.customerId) FROM CustomerEntity c")
    String findMaxCustomerId();
}
