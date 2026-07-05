package com.microservices.accounts.services;
import com.microservices.accounts.dto.CustomerDetailsDto;
public interface ICustomerService {
    /* 
     * @param mobileNumber
     * @return
     */
    CustomerDetailsDto fetchCustomerDetails(String mobileNumber);
}
