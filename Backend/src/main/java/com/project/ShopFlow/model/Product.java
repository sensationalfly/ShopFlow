package com.project.ShopFlow.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
@Entity
//Tells JPA that this class is a table in db.

@Data
//Using Lombok we can reduce the boilerplate code
// i.e. making getter, setter, toString etc. by ourselves
// therefore we use @Data which is a shortcut annotation that bundles several Lombok annotations together.

@NoArgsConstructor
//Used because jpa uses it.
//creates a constructor with no arguments in your class.
//JPA uses reflection to build object of rows when loading data from the db.
//Reflection uses no args constructors to create empty object
//This empty object is then filled by JPA with data of row from the table.
//This is when jpa fetches data from the db.

@AllArgsConstructor
//generates a constructor with all fields as parameters.
//made for us to communicate with JPA.
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    //Tells JPA to not expect this value from user and autogenerate it.
    //Always used with primary key.
    //"strategy" defines how primary key will be generated.
    //IDENTITY gives the auto increment for id column.
    private int id;
    private String name;
    private String description;
    private String brand;
    private String category;
    private BigDecimal price;

    //this is to change the format of the date.
//    @JsonFormat(shape=JsonFormat.Shape.STRING, pattern="dd-MM-yy")
    //frontend 3 handles this.

    private Date releaseDate;
    private Boolean productAvailable;
    private int stockQuantity;

    //for adding image
    private String imageName;
    private String imageType;

    //how do you handle image storage
    //one way could be storing the image on a cloud and storing the url of the cloud stored image in db
    //what we are doing is directly storing the image in the db.

    //to store directly, first convert the image to a byte array called blob
    //changes image to byte array when storing and back to image when accessing.

    @Lob
    //stands for large object
    //tells jpa that this field stores a large object
    private byte[] imageData;

}
