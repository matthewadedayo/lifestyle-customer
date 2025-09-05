package com.lifestyle.customer.Repository;

import com.lifestyle.customer.Data.CustomerReq;
import com.lifestyle.customer.Model.Customer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import java.sql.ResultSet;

@Repository
public interface CustomerRepo extends JpaRepository<Customer, Long> {

    @Procedure(procedureName = "Insert_Customer")
    Long createCustomer(
            @Param("phone") String phone,
            @Param("email") String email );

//    @Procedure(name= "updateTransactionLogStatus")
//    public void updateTransactionLogStatus(@Param("p_reference")String reference,
//                                            @Param("p_status")String status);
//
//   @Procedure(name = "transactionLogByReference")
//     Optional<TransactionLog>getTransactionLogRecordByReference(String reference);
//
//   @Procedure(name = "transactionLogBySessionId")
//     Optional<TransactionLog> getTransactionLogBySessionId(String sessionId);

//    @Autowired
//    private JdbcTemplate jdbcTemplate;
//
//    public Long createCustomer(CustomerReq request) {
//        try {
//            return jdbcTemplate.execute("{call dbo.Insert_Customer(?, ?)}",
//                    (CallableStatementCallback<Long>) stmnt -> {
//                        stmnt.setString(1, request.getPhone());
//                        stmnt.setString(2, request.getEmail());
//                        boolean hasResult = stmnt.execute();
//                        if (hasResult) {
//                            try (ResultSet rs = stmnt.getResultSet()) {
//                                if (rs.next()) {
//                                    return rs.getLong("custId");
//                                }
//                            }
//                        }
//                        throw new RuntimeException("No custId returned from Database");
//                    }
//            );
//        } catch (Exception ex) {
//            throw new RuntimeException("Unexpected error while inserting customer: " + ex.getMessage(), ex);
//        }
//    }

}

