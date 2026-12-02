package com.pravix.search.service.Impl;

import com.pravix.search.entity.Product;
import com.pravix.search.repo.ProductsRepo;
import com.pravix.search.service.IProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductsService implements IProductService {

    private final ProductsRepo productsRepo;

    public ProductsService(ProductsRepo productsRepo) {
        this.productsRepo = productsRepo;
    }

    @Override
    public List<Product> getAllProducts() {
        return productsRepo.findAll();
    }
}
