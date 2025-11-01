package com.bank.customer.repository;

import com.bank.customer.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<CustomerEntity, String> {

	@Query("SELECT MAX(c.customerId) FROM CustomerEntity c")
	String findMaxCustomerId();
}
