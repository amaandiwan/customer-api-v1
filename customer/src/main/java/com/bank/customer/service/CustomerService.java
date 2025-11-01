package com.bank.customer.service;

import com.bank.customer.entity.CustomerEntity;
import com.bank.customer.model.CustomerModel;
import com.bank.customer.repository.CustomerRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CustomerService {

	@Autowired
	private CustomerRepository customerRepository;
	
	@Autowired
    private RestTemplate restTemplate;
	
	@Value("${spring.dependencies.account.apiUrl}")
    private String accountApiServiceUrl;

	private CustomerEntity convertToEntity(CustomerModel model) {
		CustomerEntity entity = new CustomerEntity();
		BeanUtils.copyProperties(model, entity);

		// Conditional nominee fields handling
		if (model.getNomineePresent() == null || !model.getNomineePresent().equalsIgnoreCase("Yes")) {
			entity.setNomineePresent("No");
			entity.setNomineeName(null);
			entity.setNomineeRelation(null);
			entity.setNomineeContact(null);
		} else {
			entity.setNomineePresent("Yes");
			entity.setNomineeName(model.getNomineeName());
			entity.setNomineeRelation(model.getNomineeRelation());
			entity.setNomineeContact(model.getNomineeContact());
		}
		return entity;
	}

	private CustomerModel convertToModel(CustomerEntity entity) {
		CustomerModel model = new CustomerModel();
		BeanUtils.copyProperties(entity, model);
		return model;
	}

	private String generateNextCustomerId() {
		String maxId = customerRepository.findMaxCustomerId();
		if (maxId == null) {
			return "1000000001"; // starting 10-digit string id
		}
		try {
			BigInteger maxIdNum = new BigInteger(maxId);
			BigInteger nextIdNum = maxIdNum.add(BigInteger.ONE);
			return String.format("%010d", nextIdNum);
		} catch (NumberFormatException e) {
			// fallback for malformed maxId
			return "1000000001";
		}
	}

	public CustomerModel createCustomer(CustomerModel model) {
        CustomerEntity entity = convertToEntity(model);
        entity.setCustomerId(generateNextCustomerId());
        entity = customerRepository.save(entity);
		try {
			createAccount(entity.getCustomerId());
		} catch (Exception e) {
			// Log the error but do not fail customer creation
			System.err.println("Failed to call account service: " + e.getMessage());
		}

		return convertToModel(entity);
	}

	private void createAccount(String customerId) {
		String url = accountApiServiceUrl;

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);

		Map<String, String> requestBody = Map.of("customerId", customerId);

		HttpEntity<Map<String, String>> request = new HttpEntity<>(requestBody, headers);

		restTemplate.postForEntity(url, request, Void.class);
	}

	public CustomerModel updateCustomer(String id, CustomerModel model) {
		Optional<CustomerEntity> optEntity = customerRepository.findById(id);
		if (optEntity.isEmpty()) {
			return null;
		}
		CustomerEntity entity = optEntity.get();
		BeanUtils.copyProperties(model, entity);

		// customerId is not changed on update
		entity = customerRepository.save(entity);
		return convertToModel(entity);
	}

	public boolean deleteCustomer(String id) {
		if (!customerRepository.existsById(id)) {
			return false;
		}
		customerRepository.deleteById(id);
		return true;
	}

	public CustomerModel getCustomer(String id) {
		return customerRepository.findById(id).map(this::convertToModel).orElse(null);
	}

	public List<CustomerModel> getAllCustomers() {
		return customerRepository.findAll().stream().map(this::convertToModel).collect(Collectors.toList());
	}
}
