package com.axity.rentavehiculos.service;

import com.axity.rentavehiculos.dto.CustomerRequest;
import com.axity.rentavehiculos.dto.CustomerResponse;
import com.axity.rentavehiculos.entity.Customer;
import com.axity.rentavehiculos.exception.BusinessException;
import com.axity.rentavehiculos.exception.ResourceNotFoundException;
import com.axity.rentavehiculos.mapper.EntityMapper;
import com.axity.rentavehiculos.repository.CustomerRepository;
import com.axity.rentavehiculos.repository.RentalRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final RentalRepository rentalRepository;
    private final int minAge;

    public CustomerServiceImpl(CustomerRepository customerRepository, RentalRepository rentalRepository,
                               @Value("${app.business.customer-min-age:18}") int minAge) {
        this.customerRepository = customerRepository;
        this.rentalRepository = rentalRepository;
        this.minAge = minAge;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponse> findAll(String search) {
        List<Customer> list;
        if (search == null || search.isBlank()) {
            list = customerRepository.findAllByOrderByFullName();
        } else {
            list = customerRepository.findByFullNameContainingIgnoreCaseOrderByFullName(search.trim());
        }
        return list.stream().map(EntityMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse findById(Long id) {
        return EntityMapper.toResponse(getCustomer(id));
    }

    @Override
    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        validateAge(request.birthDate());
        Customer customer = new Customer();
        fill(customer, request);
        return EntityMapper.toResponse(customerRepository.save(customer));
    }

    @Override
    @Transactional
    public CustomerResponse update(Long id, CustomerRequest request) {
        Customer customer = getCustomer(id);
        validateAge(request.birthDate());
        fill(customer, request);
        return EntityMapper.toResponse(customerRepository.save(customer));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Customer customer = getCustomer(id);
        if (rentalRepository.existsByCustomerId(id)) {
            throw new BusinessException("No se puede eliminar el cliente porque tiene rentas registradas");
        }
        customerRepository.delete(customer);
    }

    private Customer getCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id " + id));
    }

    private void validateAge(LocalDate birthDate) {
        int age = Period.between(birthDate, LocalDate.now()).getYears();
        if (age < minAge) {
            throw new BusinessException("El cliente debe tener al menos " + minAge + " años");
        }
    }

    private void fill(Customer customer, CustomerRequest request) {
        customer.setFullName(request.fullName().trim());
        customer.setAddress(request.address().trim());
        customer.setBirthDate(request.birthDate());
        customer.setPhone(request.phone());
    }
}
