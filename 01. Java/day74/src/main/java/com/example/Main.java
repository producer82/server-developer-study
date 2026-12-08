package com.example;

import com.example.domain.Product;
import com.example.service.ProductService;

public class Main 
{
    public static void main( String[] args )
    {
        ProductService productService = new ProductService();
        productService.addProduct(new Product(
            0, "Monitor", 100000, 10
        ));
        productService.addProduct(new Product(
            1, "Keyboard", 50000, 20
        ));
        System.out.println(productService.getAllProducts());
        productService.changePrice(0, 120000);
        productService.changeStock(0, 5);
        productService.deleteProduct(1);
        System.out.println(productService.getAllProducts());
        System.out.println(productService.findProduct(0).getPrice() + " " + productService.findProduct(0).getStock());

        try {
            productService.addProduct(new Product(
                0, "Keyboard", 50000, 20
            ));
        }
        catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        try {
            productService.findProduct(3);
        }
        catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
        try {
            productService.deleteProduct(3);
        }
        catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
        try {
            productService.changeStock(0, -50);
        }
        catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
        try {
            productService.changePrice(0, -5000);
        }
        catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}
