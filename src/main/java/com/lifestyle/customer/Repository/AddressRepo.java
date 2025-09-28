package com.lifestyle.customer.Repository;

import com.lifestyle.customer.Data.AddressResp;
import com.lifestyle.customer.Data.AddressType;
import com.lifestyle.customer.Data.AddressUpdateReq;
import com.lifestyle.customer.Data.AddressUpdateResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.ResultSet;

@Slf4j
@Repository
public class AddressRepo {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public AddressRepo(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public AddressResp createAddress(Long custId, String street, String city, String state, String zipCode,
                                     String addressType, String country, BigDecimal latitude, BigDecimal longitude) {
        AddressResp resp = new AddressResp();
        try {
            return jdbcTemplate.execute("{call dbo.Insert_Address(?, ?, ?, ?, ?, ?, ?, ?, ?)}",
                    (CallableStatementCallback<AddressResp>) stmnt -> {
                        stmnt.setLong(1, custId);
                        stmnt.setString(2, street);
                        stmnt.setString(3, city);
                        stmnt.setString(4, state);
                        stmnt.setString(5, zipCode);
                        stmnt.setString(6, addressType);
                        stmnt.setString(7, country);
                        stmnt.setBigDecimal(8, latitude);
                        stmnt.setBigDecimal(9, longitude);

                        boolean hasResult = stmnt.execute();
                        log.info("Successfully Created an Address== " + hasResult);
                        if (hasResult) {
                            try (ResultSet rs = stmnt.getResultSet()) {
                                if (rs.next()) {

                                    resp.setStreet(rs.getString("street"));
                                    resp.setCity(rs.getString("city"));
                                    resp.setState(rs.getString("state"));
                                    resp.setCountry(rs.getString("country"));
                                    resp.setZipCode(rs.getString("zipCode"));
                                    resp.setAddressType(AddressType.valueOf(rs.getString("addressType")));
                                    resp.setLatitude(rs.getBigDecimal("latitude"));
                                    resp.setLongitude(rs.getBigDecimal("longitude"));
                                    return resp;
                                }
                            }
                        }
                        return null;
                    }
            );
        } catch (Exception e) {
            e.printStackTrace();
            log.error("Error inserting Address: {}", e.getMessage(), e);
        }
        return resp;
    }

    public AddressUpdateResp updateCustomerAddressById(AddressUpdateReq req) {
        AddressUpdateResp resp = new AddressUpdateResp();
        try {
            return jdbcTemplate.execute(
                    "{call dbo.Update_Customer_Address(?, ?, ?, ?, ?, ?, ?, ?, ?)}",
                    (CallableStatement stmnt) -> {
                        stmnt.setLong(1, req.getAddressId());
                        stmnt.setString(2, req.getStreet());
                        stmnt.setString(3, req.getCity());
                        stmnt.setString(4, req.getState());
                        stmnt.setString(5, req.getZipCode());
                        stmnt.setString(6, req.getAddressType().name());
                        stmnt.setString(7, req.getCountry());
                        stmnt.setBigDecimal(8, req.getLatitude());
                        stmnt.setBigDecimal(9, req.getLongitude());

                        boolean hasResult = stmnt.execute();
                        AddressUpdateResp resultResp = new AddressUpdateResp();

                        if (hasResult) {
                            try (ResultSet rs = stmnt.getResultSet()) {
                                if (rs.next()) {
                                    resultResp.setAddressId(rs.getLong("addressId"));
                                    resultResp.setCustId(rs.getLong("custId"));
                                    resultResp.setStreet(rs.getString("street"));
                                    resultResp.setCity(rs.getString("city"));
                                    resultResp.setState(rs.getString("state"));
                                    resultResp.setZipCode(rs.getString("zipCode"));
                                    resultResp.setAddressType(AddressType.valueOf(rs.getString("addressType")));
                                    resultResp.setCountry(rs.getString("country"));
                                    resultResp.setLatitude(rs.getBigDecimal("latitude"));
                                    resultResp.setLongitude(rs.getBigDecimal("longitude")
                                    );

                                    return resultResp;
                                }
                            }
                        }
                        return resultResp;
                    }
            );
        } catch (Exception e) {
            e.printStackTrace();
            log.error("Error inserting Address: {}", e.getMessage(), e);

        }
        return resp;
    }


    public boolean deleteCustomerAddressById(Long addressId) {
        try {
            int rowsDeleted = jdbcTemplate.update("{call dbo.Delete_Address(?)}", addressId);
            log.info("Row Deleted = {}", rowsDeleted);
            return rowsDeleted > 0;
        } catch (Exception ex) {
            log.error("Error while deleting Address with id {}: {}", addressId, ex.getMessage(), ex);
            return false;
        }
    }



}







