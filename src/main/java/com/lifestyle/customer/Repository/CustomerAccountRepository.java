package com.lifestyle.customer.Repository;

import com.lifestyle.customer.Model.CustomerAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerAccountRepository extends JpaRepository<CustomerAccount, Long> {
    boolean existsByAccountNumber(String accountNumber);
    CustomerAccount findByAccountNumber(String accountNumber);
    CustomerAccount findByVendorId(Long vendorId);
}
