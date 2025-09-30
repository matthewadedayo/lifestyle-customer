package com.lifestyle.customer.Repository;

import com.lifestyle.customer.Data.*;
import com.lifestyle.customer.Model.Address;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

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

    public CustomerResp createCustomer(String email, String phoneNumber, String password,
                                       String firstName, String lastName) {
        CustomerResp resp = null;
        try {
            resp = jdbcTemplate.execute("{call dbo.Insert_Customer(?, ?, ?, ?, ?)}",
                    (CallableStatementCallback<CustomerResp>) stmnt -> {
                        stmnt.setString(1, email);
                        stmnt.setString(2, phoneNumber);
                        stmnt.setString(3, password);
                        stmnt.setString(4, firstName);
                        stmnt.setString(5, lastName);

                        boolean hasResult = stmnt.execute();
                        if (hasResult) {
                            try (ResultSet rs = stmnt.getResultSet()) {
                                if (rs.next()) {
                                    CustomerResp result = new CustomerResp();
                                    result.setCustId(rs.getLong("custId"));
                                    result.setEmail(rs.getString("email"));
                                    result.setPhoneNumber(rs.getString("phoneNumber"));
                                    result.setFirstName(rs.getString("firstName"));
                                    result.setLastName(rs.getString("lastName"));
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

    public boolean phoneExists(String phoneNumer) {
        try {
            return Boolean.TRUE.equals(jdbcTemplate.execute("{call dbo.Check_PhoneExists(?)}",
                    (CallableStatementCallback<Boolean>) stmnt -> {
                        stmnt.setString(1, phoneNumer);

                        boolean hasResult = stmnt.execute();
                        if (hasResult) {
                            try (ResultSet rs = stmnt.getResultSet()) {
                                if (rs.next()) {
                                    return rs.getBoolean("PhoneExists");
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
                                    resp.setFirstName(rs.getString("firstName"));
                                    resp.setLastName(rs.getString("lastName"));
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

    ///  I caught only Database connectivity Issue
    public UserDetails getCustomerAsUser(String email) {
        try {
            return jdbcTemplate.execute("{call dbo.Get_CustomerAsUser(?)}",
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
                                    //resp.setIsEmailValidated(rs.getBoolean("isEmailValidated"));
                                    //log.info("Customer Details" + resp.toString());
                                    return resp;

                                }
                            }
                        }
                        return null;
                    }
            );
        }
        catch (CannotGetJdbcConnectionException connEx) {
            log.error("Database connection error while retrieving user {}: {}", email, connEx.getMessage(), connEx);
            throw connEx;
        }
    }



//    public CustomerResp validateCustomer(String email) {
//        try {
//            return jdbcTemplate.execute("{call dbo.Get_CustomerByEmail(?)}",
//                    (CallableStatementCallback<CustomerResp>) stmnt -> {
//                        stmnt.setString(1, email);
//
//                        boolean hasResult = stmnt.execute();
//                        if (hasResult) {
//                            try (ResultSet rs = stmnt.getResultSet()) {
//                                if (rs.next()) {
//                                    CustomerResp resp = new CustomerResp();
//                                    resp.setUsername(rs.getString("email"));
//                                    resp.setPasswordHash(rs.getString("password"));
//                                    resp.setFirstName(rs.getString("firstName"));
//                                    resp.setLastName(rs.getString("lastName"));
//                                    resp.setIsActive(rs.getBoolean("isActive"));
//                                    return resp;
//                                }
//                            }
//                        }
//                        return null;
//                    }
//            );
//        } catch (Exception e) {
//            log.error("Error Retrieving UserDetails with email {}: {}", email, e.getMessage(), e);
//            return null;
//        }
//    }

    public List<CustomerResp> getAllCustomer() {
        return jdbcTemplate.query(
                "{call dbo.Get_Customers()}",
                (rs, rowNum) -> {
                    CustomerResp customer = new CustomerResp();
                    customer.setCustId(rs.getLong("custId"));
                    customer.setEmail(rs.getString("email"));
                    customer.setPhoneNumber(rs.getString("phoneNumber"));
                    customer.setFirstName(rs.getString("firstName"));
                    customer.setLastName(rs.getString("lastName"));
                    customer.setActive(rs.getBoolean("isActive"));
                    customer.setEmailValidated(rs.getBoolean("isEmailValidated"));

                    return customer;
                }
        );
    }


    public CustomerResp getCustomerByEmail(String email) {
        try {
            return jdbcTemplate.execute(
                    "{call dbo.Get_Customer_By_Email(?)}",
                    (CallableStatement cs) -> {
                        cs.setString(1, email);
                        boolean hasResult = cs.execute();
                        CustomerResp customer = null;

                        if (hasResult) {
                            try (ResultSet rs = cs.getResultSet()) {
                                while (rs.next()) {
                                    if (customer == null) {
                                        customer = new CustomerResp();
                                        customer.setCustId(rs.getLong("custId"));
                                        customer.setEmail(rs.getString("email"));
                                        customer.setPhoneNumber(rs.getString("phoneNumber"));
                                        customer.setFirstName(rs.getString("firstName"));
                                        customer.setLastName(rs.getString("lastName"));
                                        customer.setActive(rs.getBoolean("isActive"));
                                        customer.setEmailValidated(rs.getBoolean("isEmailValidated"));
                                        customer.setAddress(new ArrayList<>());
                                    }

                                    Address address = new Address();
                                    address.setAddressId(rs.getLong("addressId"));
                                    address.setStreet(rs.getString("street"));
                                    address.setCity(rs.getString("city"));
                                    address.setState(rs.getString("state"));
                                    address.setZipCode(rs.getString("zipCode"));
                                    address.setCountry(rs.getString("country"));

                                    String typeStr = rs.getString("addressType");
                                    if (typeStr != null) {
                                        try {
                                            address.setAddressType(AddressType.valueOf(typeStr.toUpperCase()));
                                        } catch (IllegalArgumentException ex) {
                                            address.setAddressType(null);
                                        }
                                    }

                                    address.setLatitude(rs.getBigDecimal("latitude"));
                                    address.setLongitude(rs.getBigDecimal("longitude"));

                                    customer.getAddress().add(address);
                                }
                            }
                        }
                        return customer;
                    }
            );
        } catch (Exception ex) {
            log.error("Error fetching customer by email {}: {}", email, ex.getMessage(), ex);
            return null;
        }
    }

    public CustomerResp getCustomerById(Long custId) {
        try {
            return jdbcTemplate.execute(
                    "{call dbo.Get_Customer_By_Id(?)}",
                    (CallableStatement cs) -> {
                        cs.setLong(1, custId);
                        boolean hasResult = cs.execute();
                        CustomerResp customer = null;

                        if (hasResult) {
                            try (ResultSet rs = cs.getResultSet()) {
                                while (rs.next()) {
                                    if (customer == null) {
                                        customer = new CustomerResp();
                                        customer.setCustId(rs.getLong("custId"));
                                        customer.setEmail(rs.getString("email"));
                                        customer.setPhoneNumber(rs.getString("phoneNumber"));
                                        customer.setFirstName(rs.getString("firstName"));
                                        customer.setLastName(rs.getString("lastName"));
                                        customer.setActive(rs.getBoolean("isActive"));
                                        customer.setEmailValidated(rs.getBoolean("isEmailValidated"));
                                        customer.setAddress(new ArrayList<>());
                                    }
                                    Address address = new Address();
                                    address.setAddressId(rs.getLong("addressId"));
                                    address.setStreet(rs.getString("street"));
                                    address.setCity(rs.getString("city"));
                                    address.setState(rs.getString("state"));
                                    address.setZipCode(rs.getString("zipCode"));
                                    address.setCountry(rs.getString("country"));

                                    String typeStr = rs.getString("addressType");
                                    if (typeStr != null) {
                                        try {
                                            address.setAddressType(AddressType.valueOf(typeStr.toUpperCase()));
                                        } catch (IllegalArgumentException ex) {
                                            address.setAddressType(null);
                                        }
                                    }

                                    address.setLatitude(rs.getBigDecimal("latitude"));
                                    address.setLongitude(rs.getBigDecimal("longitude"));

                                    customer.getAddress().add(address);
                                }
                            }
                        }
                        return customer;
                    }
            );
        } catch (Exception ex) {
            log.error("Error fetching customer by id {}: {}", custId, ex.getMessage(), ex);
            return null;
        }
    }


    public CustomerUpdateResp updateCustomerById(CustomerUpdateReq req) {
        CustomerUpdateResp resp = new CustomerUpdateResp();
        try {
            return jdbcTemplate.execute(
                    "{call dbo.Update_Customer(?, ?, ?, ?, ?)}",
                    (CallableStatement stmnt) -> {
                        stmnt.setLong(1, req.getCustId());
                        stmnt.setString(2, req.getFirstName());
                        stmnt.setString(3, req.getLastName());
                        stmnt.setString(4, req.getEmail());
                        stmnt.setString(5, req.getPhoneNumber());

                        boolean hasResult = stmnt.execute();
                        if (hasResult) {
                            try (ResultSet rs = stmnt.getResultSet()) {
                                if (rs.next()) {
                                    resp.setCustId(rs.getLong("custId"));
                                    resp.setFirstName(rs.getString("firstName"));
                                    resp.setLastName(rs.getString("lastName"));
                                    resp.setEmail(rs.getString("email"));
                                    resp.setPhoneNumber(rs.getString("phoneNumber"));
                                    resp.setActive(rs.getBoolean("isActive"));
                                    resp.setEmailValidated(rs.getBoolean("isEmailValidated")
                                    );

                                    return resp;
                                }
                            }
                        }
                        return resp;
                    }
            );
        } catch (Exception e) {
            e.printStackTrace();
            log.error("Error Updating Customer: {}", e.getMessage(), e);

        }
        return resp;
    }

}




