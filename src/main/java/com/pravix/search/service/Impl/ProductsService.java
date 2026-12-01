package com.pravix.search.service.Impl;

import com.pravix.search.entity.Product;
import com.pravix.search.repo.ProductsRepo;
import com.pravix.search.service.IProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductsService implements IProductService {

    @Autowired
    private ProductsRepo productsRepo;

    @Override
    public List<Product> getAllProducts() {
        List<Product> products = productsRepo.findAll();
        return products;
    }
}
