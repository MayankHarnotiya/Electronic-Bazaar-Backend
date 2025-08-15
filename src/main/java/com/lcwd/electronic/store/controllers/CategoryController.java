package com.lcwd.electronic.store.controllers;

import com.lcwd.electronic.store.dtos.*;
import com.lcwd.electronic.store.services.CategoryService;
import com.lcwd.electronic.store.services.FileService;
import com.lcwd.electronic.store.services.ProductService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ProductService  productService;

    Logger logger = LoggerFactory.getLogger(CategoryController.class);
    @Autowired
    private FileService fileService;

    @Value("${category.image.path}")
    private String imageUploadPath;


    //create
    @PostMapping()
    public ResponseEntity<CategoryDto> createCategory(@Valid  @RequestBody CategoryDto categoryDto) {
     CategoryDto createdCategory = categoryService.create(categoryDto);
     return new ResponseEntity<>(createdCategory, HttpStatus.CREATED);
    }

    //update
    @PutMapping("/{categoryId}")
    public ResponseEntity<CategoryDto> updateCategory(@RequestBody CategoryDto categoryDto,@PathVariable String categoryId) {
    CategoryDto udpatedCategory=categoryService.update(categoryDto,categoryId);
    return new ResponseEntity<>(udpatedCategory, HttpStatus.CREATED);
    }

    //delete
    @DeleteMapping("/{categoryId}")
    public ResponseEntity<ApiResponseMessage> deleteCategory(@PathVariable String categoryId) {
        categoryService.delete(categoryId);
       ApiResponseMessage response= ApiResponseMessage.builder().message("Category deleted successfully").status(HttpStatus.OK).success(true).build();
       return new ResponseEntity<>(response,HttpStatus.OK);
    }

    //get all
    @GetMapping
    public ResponseEntity<PageableResponse<CategoryDto>> getAll(
            @RequestParam(value ="pageNumber",defaultValue = "0",required = false) int pageNumber,
            @RequestParam(value ="pageSize",defaultValue = "10",required = false) int pageSize,
            @RequestParam(value ="sortBy",defaultValue = "title",required = false) String sortBy,
            @RequestParam(value ="sortDir",defaultValue = "asc",required = false) String sortDir
    )
    {
     PageableResponse<CategoryDto> response= categoryService.getAll(pageNumber,pageSize,sortBy,sortDir);
     return new ResponseEntity<>(response, HttpStatus.OK);
    }


    //get single
    @GetMapping("/{categoryId}")
    public ResponseEntity<CategoryDto> getById(@PathVariable String categoryId) {
        CategoryDto categoryDto=categoryService.get(categoryId);
        return new ResponseEntity<>(categoryDto, HttpStatus.OK);
    }

    //search Keywords
    @GetMapping("/search/{keywords}")
    public ResponseEntity<List<CategoryDto>> searchCategory(@PathVariable String keywords) {
        return new ResponseEntity<>(categoryService.searchCategory(keywords), HttpStatus.OK);
    }

    //upload Image
    @PostMapping("/image/{categoryId}")
    public ResponseEntity<ImageResponse> uploadCategoryImage(@RequestParam("categoryImage") MultipartFile image, @PathVariable String categoryId) throws IOException {
        String imageName=fileService.uploadImage(image,imageUploadPath);
        CategoryDto categoryDto=categoryService.get(categoryId);
        categoryDto.setImageName(imageName);
       categoryService.update(categoryDto,categoryId);
        ImageResponse imageResponse = ImageResponse.builder().imageName(imageName).success(true).status(HttpStatus.OK).build();
        return new ResponseEntity<>(imageResponse, HttpStatus.CREATED);
    }


    //serve Image
    @GetMapping("/image/{catgeoryId}")
    public void serveCategoryImage(@PathVariable String catgeoryId, HttpServletResponse response) throws IOException {
        CategoryDto categoryDto=categoryService.get(catgeoryId);
        logger.info("Category image name:{}",categoryDto.getImageName());
        InputStream resource= fileService.getResource(imageUploadPath,categoryDto.getImageName());
        response.setContentType(MediaType.IMAGE_JPEG_VALUE);
        StreamUtils.copy(resource,response.getOutputStream());
    }

    //create product with category
    @PostMapping("/{categoryId}/products")
    public ResponseEntity<ProductDto> createProductWithCategory(@PathVariable String categoryId, @RequestBody ProductDto productDto)
    {
     ProductDto productWithCategory= productService.createWithCategory(productDto,categoryId);
     return new ResponseEntity<>(productWithCategory, HttpStatus.CREATED);
    }

    //update Category of Product
    @PutMapping("/{categoryId}/products/{productId}")
    public ResponseEntity<ProductDto> updateCategoryOfProduct(@PathVariable String categoryId, @PathVariable String productId) {
    ProductDto productDto=  productService.updateCategory(productId,categoryId);
    return new ResponseEntity<>(productDto, HttpStatus.CREATED);
    }

    //get products of Categories
    @GetMapping("/{categoryId}/products")
    public ResponseEntity<PageableResponse<ProductDto>> getAllProducts(@PathVariable String categoryId,
                                                                       @RequestParam(value ="pageNumber",defaultValue = "0",required = false) int pageNumber,
                                                                       @RequestParam(value ="pageSize",defaultValue = "10",required = false) int pageSize,
                                                                       @RequestParam(value ="sortBy",defaultValue = "title",required = false) String sortBy,
                                                                       @RequestParam(value ="sortDir",defaultValue = "asc",required = false) String sortDir)
    {
       PageableResponse<ProductDto> response= productService.getAllCategory(categoryId,pageNumber,pageSize,sortBy,sortDir);
       return new ResponseEntity<>(response, HttpStatus.OK);
    }

}
