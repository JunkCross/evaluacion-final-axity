package com.axity.rentavehiculos.repository;

import com.axity.rentavehiculos.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    List<Customer> findByFullNameContainingIgnoreCaseOrderByFullName(String name);

    List<Customer> findAllByOrderByFullName();
}
