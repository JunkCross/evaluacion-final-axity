package com.axity.rentavehiculos.service;

import com.axity.rentavehiculos.dto.CustomerRequest;
import com.axity.rentavehiculos.dto.CustomerResponse;

import java.util.List;

public interface CustomerService {

    List<CustomerResponse> findAll(String search);

    CustomerResponse findById(Long id);

    CustomerResponse create(CustomerRequest request);

    CustomerResponse update(Long id, CustomerRequest request);

    void delete(Long id);
}
