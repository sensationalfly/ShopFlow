package com.project.ShopFlow.repo;

import com.project.ShopFlow.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
//marks a class to deal with db operations(DAO:data access object)
public interface ProductRepository extends JpaRepository<Product,Integer>//brings sping data JPA interface and gives ready-made CRUD methods
{
    //this is an interface because if it isn't we'd have to implement all the methods of jpa repository interface by ourselves.
    //all CRUD have to be written manually
    //therefore we make the repo class an interface too and through this we inherit the functions.
    //and pass the implementation of those functions to JPA which does it at runtime using reflection+proxies
    //proxy is a fake object created at runtime which wraps the real object.




    //when searching not on primary key and on different columns
    //we don't have inbuilt jpa repo methods to work on.
    //Thus, we need to make a method by ourselves.
    //using @Query we can make custom queries
    //uses JPQL language
    @Query("SELECT p from Product p WHERE "+
            "LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(p.brand) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(p.category) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Product> searchProducts(String keyword);


}








