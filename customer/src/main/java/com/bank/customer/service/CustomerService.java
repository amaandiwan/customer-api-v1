package com.bank.customer.service;

import com.bank.common_domain.model.CustomerModel;
import com.bank.common_domain.entity.CustomerEntity;
import com.bank.common_repository.repository.CustomerRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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

	private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE;
	private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

	private CustomerEntity convertToEntity(CustomerModel model) {
		CustomerEntity entity = new CustomerEntity();
		BeanUtils.copyProperties(model, entity);

		if (model.getNomineePresent() == null || !model.getNomineePresent().equalsIgnoreCase("Yes")) {
			entity.setNomineePresent("No");
			entity.setNomineeName(null);
			entity.setNomineeRelation(null);
			entity.setNomineeContact(null);
		} else {
			entity.setNomineePresent("Yes");
		}
		return entity;
	}

	private CustomerModel convertToModel(CustomerEntity entity) {
		CustomerModel model = new CustomerModel();
		BeanUtils.copyProperties(entity, model);

		if (entity.getCustomerCreationDate() != null) {
			model.setCustomerCreationDate(entity.getCustomerCreationDate().format(dateFormatter));
		}
		if (entity.getCustomerUpdationTimestamp() != null) {
			model.setCustomerUpdationTimestamp(entity.getCustomerUpdationTimestamp().format(dateTimeFormatter));
		}

		model.setFullName(entity.getFullName());

		return model;
	}

	private String generateNextCustomerId() {
		String maxId = customerRepository.findMaxCustomerId();
		if (maxId == null) {
			return "1000000001";
		}
		try {
			BigInteger maxIdNum = new BigInteger(maxId);
			BigInteger nextIdNum = maxIdNum.add(BigInteger.ONE);
			return String.format("%010d", nextIdNum);
		} catch (NumberFormatException e) {
			return "1000000001";
		}
	}

	public CustomerModel createCustomer(CustomerModel model) {
		CustomerEntity entity = convertToEntity(model);
		entity.setCustomerId(generateNextCustomerId());
		entity.setCustomerCreationDate(LocalDate.now());
		entity.setCustomerUpdationTimestamp(LocalDateTime.now());

		entity = customerRepository.save(entity);

		try {
			createAccount(entity.getCustomerId());
		} catch (Exception e) {
			System.err.println("Failed to call account service: " + e.getMessage());
		}

		return convertToModel(entity);
	}

	private void createAccount(String customerId) {
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);

		Map<String, String> requestBody = Map.of("customerId", customerId);
		HttpEntity<Map<String, String>> request = new HttpEntity<>(requestBody, headers);
		restTemplate.postForEntity(accountApiServiceUrl, request, Void.class);
	}

	public CustomerModel updateCustomer(String id, CustomerModel model) {
		Optional<CustomerEntity> optEntity = customerRepository.findById(id);
		if (optEntity.isEmpty()) {
			return null;
		}

		CustomerEntity entity = optEntity.get();
		BeanUtils.copyProperties(model, entity, "customerId", "customerCreationDate");

		if (model.getNomineePresent() == null || !model.getNomineePresent().equalsIgnoreCase("Yes")) {
			entity.setNomineePresent("No");
			entity.setNomineeName(null);
			entity.setNomineeRelation(null);
			entity.setNomineeContact(null);
		} else {
			entity.setNomineePresent("Yes");
		}

		entity.setCustomerUpdationTimestamp(LocalDateTime.now());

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
