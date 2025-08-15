package com.lcwd.electronic.store.services.impl;

import com.lcwd.electronic.store.dtos.PageableResponse;
import com.lcwd.electronic.store.dtos.ProductDto;
import com.lcwd.electronic.store.entities.Category;
import com.lcwd.electronic.store.entities.Product;
import com.lcwd.electronic.store.exceptions.ResourceNotFoundException;
import com.lcwd.electronic.store.helper.Helper;
import com.lcwd.electronic.store.repositories.CategoryRepository;
import com.lcwd.electronic.store.repositories.ProductRepository;
import com.lcwd.electronic.store.services.ProductService;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Value("${product.image.path}")
    private String imagePath;

    Logger logger = LoggerFactory.getLogger(ProductServiceImpl.class);

    @Override
    public ProductDto create(ProductDto productDto) {
        String productId = UUID.randomUUID().toString();
        productDto.setProductId(productId);
        productDto.setAddedDate(new Date());
        Product product = modelMapper.map(productDto, Product.class);
        Product savedProduct = productRepository.save(product);
        return modelMapper.map(savedProduct, ProductDto.class);
    }

    @Override
    public ProductDto update(ProductDto productDto, String productId) {
        //fetch the product of given Id
      Product product=  productRepository.findById(productId).orElseThrow(()->new ResourceNotFoundException("Product not find with given Id !!"));

    product.setTitle(productDto.getTitle());
    product.setPrice(productDto.getPrice());
    product.setDescription(productDto.getDescription());
    product.setPrice(productDto.getPrice());
    product.setDiscountedPrice(productDto.getDiscountedPrice());
    product.setQuantity(productDto.getQuantity());
    product.setStock(productDto.isStock());
    product.setLive(productDto.isLive());
    product.setProductImageName(productDto.getProductImageName());

    Product updatedProduct = productRepository.save(product);
    return modelMapper.map(updatedProduct, ProductDto.class);
    }

    @Override
    public void delete(String productId) {
        Product product=  productRepository.findById(productId).orElseThrow(()->new ResourceNotFoundException("Product not find with given Id !!"));
        String fullPath = imagePath + product.getProductImageName();
        try {
            Path path= Paths.get(fullPath);
            Files.delete(path);
        }
        catch (NoSuchFileException e) {
            logger.info("User image not found in folder");
        } catch (IOException e) {
            e.printStackTrace();
        }
        productRepository.delete(product);
    }

    @Override
    public ProductDto get(String productId) {
        Product product=  productRepository.findById(productId).orElseThrow(()->new ResourceNotFoundException("Product not find with given Id !!"));
        return modelMapper.map(product, ProductDto.class);
    }

    @Override
    public PageableResponse<ProductDto> getAll(int pageNumber, int pageSize, String sortBy, String order) {
        Sort sort = (order.equalsIgnoreCase("desc"))?(Sort.by(sortBy).descending()):(Sort.by(sortBy).ascending());
        Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);
        Page<Product> page= productRepository.findAll(pageable);
        return Helper.getPageableResponse(page,ProductDto.class);
    }

    @Override
    public PageableResponse<ProductDto> getAllLive(int pageNumber, int pageSize, String sortBy, String order) {
        Sort sort = (order.equalsIgnoreCase("desc"))?(Sort.by(sortBy).descending()):(Sort.by(sortBy).ascending());
        Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);
        Page<Product> page= productRepository.findByLiveTrue(pageable);
        return Helper.getPageableResponse(page,ProductDto.class);
    }

    @Override
    public PageableResponse<ProductDto> searchByTitle(String title,int  pageNumber,int pageSize,String sortBy,String order) {
        Sort sort = (order.equalsIgnoreCase("desc"))?(Sort.by(sortBy).descending()):(Sort.by(sortBy).ascending());
        Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);
        Page<Product> page= productRepository.findByTitleContainingIgnoreCase(title,pageable);
        return Helper.getPageableResponse(page,ProductDto.class);
    }

    @Override
    public ProductDto createWithCategory(ProductDto productDto, String categoryId) {
        //fetch the category from DTO
      Category category=  categoryRepository.findById(categoryId).orElseThrow(()->new ResourceNotFoundException("Category not find with given Id !!"));
        String productId = UUID.randomUUID().toString();
        Product product = modelMapper.map(productDto, Product.class);
        product.setProductId(productId);
        product.setAddedDate(new Date());
        product.setCategory(category);
        Product savedProduct = productRepository.save(product);
        return modelMapper.map(savedProduct, ProductDto.class);
    }

    @Override
    public ProductDto updateCategory(String productId, String categoryId) {

        //product fetch
     Product product=   productRepository.findById(productId).orElseThrow(()->new ResourceNotFoundException("Product not find with given Id !!"));
     Category category=categoryRepository.findById(categoryId).orElseThrow(()->new ResourceNotFoundException("Category not find with given Id !!"));
     product.setCategory(category);
    Product savedProduct= productRepository.save(product);
    return modelMapper.map(savedProduct,ProductDto.class);
    }

    @Override
    public PageableResponse<ProductDto> getAllCategory(String categoryId,int pageNumber,int pageSize,String sortBy,String order) {

        Category category=categoryRepository.findById(categoryId).orElseThrow(()->new ResourceNotFoundException("Category not find with given Id !!"));
        Sort sort = (order.equalsIgnoreCase("desc"))?(Sort.by(sortBy).descending()):(Sort.by(sortBy).ascending());
        Pageable pageable=PageRequest.of(pageNumber,pageSize,sort);
        Page<Product> page= productRepository.findByCategory(category,pageable);
        return Helper.getPageableResponse(page,ProductDto.class);
    }
}
