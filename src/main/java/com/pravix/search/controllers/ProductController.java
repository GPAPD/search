package com.pravix.search.controllers;

import com.pravix.search.entity.Product;
import com.pravix.search.service.Impl.ProductsService;
import com.pravix.search.utill.StandardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("api/v1/product")
@CrossOrigin
public class ProductController {

    private final ProductsService productsService;

    public ProductController(ProductsService productsService) {
        this.productsService = productsService;
    }

    @GetMapping("/get")
    public ResponseEntity<StandardResponse> get(){
        try {
            List<Product> productList = productsService.getAllProducts();
            if(productList.isEmpty()){
                return new ResponseEntity<>(
                        new StandardResponse(201,"no item found",null),
                        HttpStatus.OK);
            }
            return new ResponseEntity<>(
                    new StandardResponse(201,"success",productList),
                    HttpStatus.OK);
        }catch (Exception ex) {
            return new ResponseEntity<>(
                    new StandardResponse(501,"internal sever error",null),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
