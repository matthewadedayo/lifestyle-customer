package com.lifestyle.customer.Repository;

import com.lifestyle.customer.Data.CustomerReq;
import com.lifestyle.customer.Data.CustomerResp;
import com.lifestyle.customer.Data.UserDetails;
import com.lifestyle.customer.Model.Customer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Repository
public class CustomerRepo {

//public interface CustomerRepo extends JpaRepository<Customer, Long> {

//    @Procedure(procedureName = "Insert_Customer")
//    Long createCustomer(
//            @Param("phone") String phone,
//            @Param("email") String email );

//    @Procedure(name= "updateTransactionLogStatus")
//    public void updateTransactionLogStatus(@Param("p_reference")String reference,
//                                            @Param("p_status")String status);
//
//   @Procedure(name = "transactionLogByReference")
//     Optional<TransactionLog>getTransactionLogRecordByReference(String reference);
//
//   @Procedure(name = "transactionLogBySessionId")
//     Optional<TransactionLog> getTransactionLogBySessionId(String sessionId);

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public CustomerRepo(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public CustomerResp createCustomer(String email, String phoneNumber, String password ) {
        CustomerResp resp = null;
        try {
            resp = jdbcTemplate.execute("{call dbo.Insert_Customer(?, ?, ?)}",
                    (CallableStatementCallback<CustomerResp>) stmnt -> {
                        stmnt.setString(1, email);
                        stmnt.setString(2, phoneNumber);
                        stmnt.setString(3, password);

                        boolean hasResult = stmnt.execute();
                        if (hasResult) {
                            try (ResultSet rs = stmnt.getResultSet()) {
                                if (rs.next()) {
                                    CustomerResp result = new CustomerResp();
                                    result.setCustId(rs.getLong("custId"));
                                    result.setEmail(rs.getString("email"));
                                    result.setPhoneNumber(rs.getString("phoneNumber"));
                                    result.setActive(rs.getBoolean("isActive"));
                                    result.setEmailValidated(rs.getBoolean("isEmailValidated"));
                                    return result;
                                }
                            }
                        }
                        return null;
                    }
            );
        } catch (Exception e) {
            log.error("Error inserting Customer: {}", e.getMessage(), e);
        }

        return resp;
        }

    public boolean customerExists(String email) {
        try {
            return Boolean.TRUE.equals(jdbcTemplate.execute("{call dbo.Check_EmailExists(?)}",
                    (CallableStatementCallback<Boolean>) stmnt -> {
                        stmnt.setString(1, email);

                        boolean hasResult = stmnt.execute();
                        if (hasResult) {
                            try (ResultSet rs = stmnt.getResultSet()) {
                                if (rs.next()) {
                                    return rs.getBoolean("EmailExists");
                                }
                            }
                        }
                        return false;
                    }
            ));
        } catch (Exception e) {
            log.error("Error checking if email exists: {}", e.getMessage(), e);
            return false;
        }
    }

    public CustomerResp updatePassword(String email, String newPassword) {
        try {
            return jdbcTemplate.execute("{call dbo.Update_CustomerPassword(?, ?)}",
                    (CallableStatementCallback<CustomerResp>) stmnt -> {
                        stmnt.setString(1, email);
                        stmnt.setString(2, newPassword);

                        boolean hasResult = stmnt.execute();
                        if (hasResult) {
                            try (ResultSet rs = stmnt.getResultSet()) {
                                if (rs.next()) {
                                    CustomerResp resp = new CustomerResp();
                                    resp.setEmail(rs.getString("email"));
                                    resp.setPhoneNumber(rs.getString("phoneNumber"));
                                    return resp;
                                }
                            }
                        }
                        return null;
                    }
            );
        } catch (Exception e) {
            log.error("Error updating password for email {}: {}", email, e.getMessage(), e);
            return null;
        }
    }

    public CustomerResp updateCustomerStatus(String email) {
        try {
            return jdbcTemplate.execute("{call dbo.Update_Customer_Status(?)}",
                    (CallableStatementCallback<CustomerResp>) stmnt -> {
                        stmnt.setString(1, email);

                        boolean hasResult = stmnt.execute();
                        if (hasResult) {
                            try (ResultSet rs = stmnt.getResultSet()) {
                                if (rs.next()) {
                                    CustomerResp resp = new CustomerResp();
                                    resp.setCustId(rs.getLong("custId"));
                                    resp.setEmail(rs.getString("email"));
                                    resp.setPhoneNumber(rs.getString("phoneNumber"));
                                    resp.setActive(rs.getBoolean("isActive"));
                                    resp.setEmailValidated(rs.getBoolean("isEmailValidated"));
                                    return resp;
                                }
                            }
                        }
                        return null;
                    }
            );
        } catch (Exception e) {
            log.error("Error updating customer status for email {}: {}", email, e.getMessage(), e);
            return null;
        }
    }

    public UserDetails getCustomerByEmail(String email) {
        try {
            return jdbcTemplate.execute("{call dbo.Get_CustomerByEmail(?)}",
                    (CallableStatementCallback<UserDetails>) stmnt -> {
                        stmnt.setString(1, email);

                        boolean hasResult = stmnt.execute();
                        if (hasResult) {
                            try (ResultSet rs = stmnt.getResultSet()) {
                                if (rs.next()) {
                                    UserDetails resp = new UserDetails();
                                    resp.setUsername(rs.getString("email"));
                                    resp.setPasswordHash(rs.getString("password"));
                                    resp.setFirstName(rs.getString("firstName"));
                                    resp.setLastName(rs.getString("lastName"));
                                    resp.setIsActive(rs.getBoolean("isActive"));
                                    return resp;
                                }
                            }
                        }
                        return null;
                    }
            );
        } catch (Exception e) {
            log.error("Error Retrieving UserDetails with email {}: {}", email, e.getMessage(), e);
            return null;
        }
    }

    public List<CustomerResp> getCustomers() {
        return jdbcTemplate.query(
                "{call dbo.Get_Customers()}",
                (rs, rowNum) -> {
                    CustomerResp customer = new CustomerResp();
                    customer.setCustId(rs.getLong("custId"));
                    customer.setEmail(rs.getString("email"));
                    customer.setPhoneNumber(rs.getString("phoneNumber"));
                    customer.setActive(rs.getBoolean("isActive"));
                    customer.setEmailValidated(rs.getBoolean("isEmailValidated"));

                    return customer;
                }
        );
    }

}




