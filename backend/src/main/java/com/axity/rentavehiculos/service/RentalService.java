package com.axity.rentavehiculos.service;

import com.axity.rentavehiculos.dto.RentalRequest;
import com.axity.rentavehiculos.dto.RentalResponse;
import com.axity.rentavehiculos.dto.ReturnRequest;

import java.util.List;

public interface RentalService {

    List<RentalResponse> findAll(String status);

    RentalResponse findById(Long id);

    RentalResponse create(RentalRequest request, String employeeNumber);

    RentalResponse registerReturn(Long id, ReturnRequest request);
}
