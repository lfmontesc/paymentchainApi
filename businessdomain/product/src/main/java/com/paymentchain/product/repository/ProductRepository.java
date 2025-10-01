
package com.paymentchain.product.repository;

import com.paymentchain.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author lfmontesc
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long>{
    
}
