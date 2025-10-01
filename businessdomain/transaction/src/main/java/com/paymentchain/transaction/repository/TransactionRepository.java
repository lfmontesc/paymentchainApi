
package com.paymentchain.transaction.repository;

import com.paymentchain.transaction.entity.Transaction;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 *
 * @author lfmontesc
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
   
   @Query("SELECT t FROM Transaction t WHERE t.ibanAccount = ?1")
   public List<Transaction> findByIbanAccount(String ibanAccount);
      
}
