package com.project.ShopFlow.controller;

import com.project.ShopFlow.model.Product;
import com.project.ShopFlow.service.ProductService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
@CrossOrigin(origins = "http://localhost:5173")
//for security reasons access is only allowed from the same port.
//but our frontend and backend are on different ports.
//this causes CORS: Cross Origin Resource Sharing error.
//no resource sharing allowed cross the origins, on different ports.
//without SpringBoot you'd have to do many configs.
//But using @CrossOrigin we can deal with this CORS error.
@RestController
//cant use get mapping as it's for methods.
//therefore use request mapping as it works for class level.
//also rest controller also works at class level.
@RequestMapping("/api")

//since we are using this annotation we don't need to create a constructor manually.
//Lombok does it for us.
@AllArgsConstructor
public class ProductController {

    //Constructor injection
    private ProductService service;

    //removed due to the use of allArgConstructor
    //public ProductController(ProductService service){
    //this.service=service;
    //}

    //Response Entity is a wrapper class that represents HTTP response.
    //Lets you control status codes.
    //we return object of response entity containing the list of objects(Products).
    @GetMapping("/products")
    public ResponseEntity<List<Product>> getAllProduct(){
        return new ResponseEntity<>(service.getAllProducts(),HttpStatus.OK);
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<Product> getProductById(@PathVariable int productId){
        Product product=service.getProductById(productId);
        if(product!=null){
            return new ResponseEntity<>(product,HttpStatus.OK);
        }
        else
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    //Since we want to get data from the client and store it in the db
    //we use the post mapping annotation
    @PostMapping("/product")

    //Response entity to get full control over the Http response.
    //"?" is used because we don't know what data type to expect.
    //if we only had to add the product data then we'd have used @RequestBody to include the Product objects body.
    //but since we've included images too, we need to get the data in parts.
    //first part being the product object.
    //second part dealing with the image.
    //MultiPart is used when you want to send multiple pieces of data in a single request
    //Each Piece has its own type, headers and body content.
    //used because normal request only sends structured texts.
    public ResponseEntity<?> addProduct(@RequestPart Product product, @RequestPart MultipartFile imageFile){

        //many errors could occur during this process of taking input and adding in the db
        //if left unhandled these errors could crash our server.
        //therefore we use try catch to handle these exceptions.
        try{
            Product product1=service.addProduct(product,imageFile);
            return new ResponseEntity<>(product1,HttpStatus.OK);
            //if no exception thrown, we send ok status code and also a copy of the data stored in the db
        } catch (Exception e) {
            //if exception found , we handle it by giving an error status code and a custom message
            return new ResponseEntity<>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
        }


    }


    //since the frontend is asking for the image separately
    //we need to create another method which gives the image to the frontend everytime it needs it
    //the url for image request is same for all products and a specific product
    //so we just need to create a single mapping

    @GetMapping("/product/{productId}/image")
    public ResponseEntity<byte[]> getImageByProductId(@PathVariable int productId){

        //first we fetch the product(object matching the pid)
        Product product=service.getProductById(productId);

        //now that product has a byte array of an image stored in it.
        //we use the getter to get the byte array.
        byte[] image=product.getImageData();

        //now we should also return the type of the image stored, also a status code too.
        //ResponseEntity.ok() is a static helper method of class ResponseEntity
        //its equivalent to new "ResponseEntity<>(HttpStatus.OK);"

        //.contentType() is the header for the response
        //product.getImageType() gets the image type from the product object or row.
        //MediaType.valueOf converts the string of imageType obtained to MediaType object.
        //helps frontend get the image type and download it correctly.

        //.body(image) send the image file

        return ResponseEntity.ok().contentType(MediaType.valueOf(product.getImageType())).body(image);
    }

    //since this is to update existing data we use PutMapping
    @PutMapping("/product/{productId}")
    //we take 3 params ,product,it's id, and image
    public ResponseEntity<String> updateProduct(@PathVariable int productId,@RequestPart Product product,@RequestPart MultipartFile imageFile){


        //this is done because we ducked the exception int the service layer
        //we need to handle it here
        //this is an ioexception
        Product p1= null;
        try {
            p1 = service.updateProduct(productId,product,imageFile);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        if(p1!=null){
            return new ResponseEntity<>("updated",HttpStatus.OK);
        }else{
            return new ResponseEntity<>("failed to update",HttpStatus.BAD_REQUEST);
        }

    }

    //for deleting from the db we use this mapping
    @DeleteMapping("/product/{productId}")
    public ResponseEntity<String> deleteProduct(@PathVariable int productId){
        Product product=service.getProductById(productId);

        //if the product on this in is null we give a message and a status
        //else we ask the service class to handle it
        if(product!=null){
            service.deleteProduct(productId);
            return new ResponseEntity<>("product deleted",HttpStatus.OK);
        }else{
            return new ResponseEntity<>("product not found",HttpStatus.NOT_FOUND);
        }

    }

    @GetMapping("/products/search")
    public ResponseEntity<List<Product>> searchProducts(@RequestParam String keyword){
        List<Product> products= service.searchProducts(keyword);
        return new ResponseEntity<>(products,HttpStatus.OK);
    }

}
