package com.project.ShopFlow.service;

import com.project.ShopFlow.model.Product;
import com.project.ShopFlow.repo.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
//makes a class service layer component
//makes it clear for spring that this class is a service layer component and is used for business logics

public class ProductService {
    @Autowired
    private ProductRepository repo;


    public List<Product> getAllProducts() {
        return repo.findAll();
    }

    public Product getProductById(int productId){

        //for id not in data, findById returns null which may lead to nullPointerException.
        //to stop this, it says it'll return an optional, and it's our job to handle it.
        //Optional is a container object that may or may not contain a value.
        //thus we use orElse to give a default object in case of a null.
        //not a good idea though, use of orElse, you should give a status code;
        return repo.findById(productId).orElse(null);


    }

    public Product addProduct(Product product, MultipartFile imageFile) throws IOException {

        //since we need to save both the product and the image
        //we manually set the imageName, imageType but using the jpa repo functions which help us in getting the name and type of image
        //next is to convert the image in byte array, this is done using the jpa repo method getBytes()
        //getBytes() reads the entire image file in a byte array
        product.setImageName(imageFile.getName());
        product.setImageType(imageFile.getContentType());
        product.setImageData(imageFile.getBytes());
        return repo.save(product);


    }

    public Product updateProduct(int productId, Product product, MultipartFile imageFile) throws IOException {

        //here we don't need to create a new object
        //we make changes in the object we received
        //first the changes in the image need to be made separately
        //next we use save function to make changes in all other rows.

        product.setImageName(imageFile.getName());
        product.setImageType(imageFile.getContentType());
        product.setImageData(imageFile.getBytes());
        return repo.save(product);
    }

    public void deleteProduct(int productId) {
        //well just delete
        repo.deleteById(productId);
    }

    public List<Product> searchProducts(String keyword) {
        return repo.searchProducts(keyword);
    }
}
