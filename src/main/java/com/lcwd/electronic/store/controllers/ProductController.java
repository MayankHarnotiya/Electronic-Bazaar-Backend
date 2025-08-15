package com.lcwd.electronic.store.controllers;

import com.lcwd.electronic.store.dtos.ApiResponseMessage;
import com.lcwd.electronic.store.dtos.ImageResponse;
import com.lcwd.electronic.store.dtos.PageableResponse;
import com.lcwd.electronic.store.dtos.ProductDto;
import com.lcwd.electronic.store.services.FileService;
import com.lcwd.electronic.store.services.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

@RestController
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private FileService fileService;

    @Value("${product.image.path}")
    private String imagePath;

    //create
    @PostMapping
    public ResponseEntity<ProductDto> createProduct(@RequestBody ProductDto productDto)
    {
        ProductDto result = productService.create(productDto);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    //update
    @PutMapping("/{productId}")
    public ResponseEntity<ProductDto> updateProduct(@PathVariable String productId, @RequestBody ProductDto productDto)
    {
     ProductDto result=productService.update(productDto,productId);
     return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    //delete
    @DeleteMapping("/{productId}")
    public ResponseEntity<ApiResponseMessage> deleteProduct(@PathVariable String productId)
    {
      productService.delete(productId);
   ApiResponseMessage response=   ApiResponseMessage.builder().message("Product has been deleted successfulle").status(HttpStatus.OK).success(true).build();
 return new ResponseEntity<>(response, HttpStatus.OK);
    }

    //get single
    @GetMapping("/{productId}")
    public ResponseEntity<ProductDto> getSingleProduct(@PathVariable String productId)
    {
        ProductDto productDto=productService.get(productId);
        return new ResponseEntity<>(productDto, HttpStatus.OK);
    }

    //get all
    @GetMapping
    public ResponseEntity<PageableResponse<ProductDto>> getAll(
            @RequestParam(value="pageNumber",defaultValue = "0",required = false) int pageNumber,
            @RequestParam(value="pageSize",defaultValue = "10",required = false) int pageSize,
            @RequestParam(value="sortBy",defaultValue = "title",required = false) String sortBy,
            @RequestParam(value="order",defaultValue = "asc",required = false) String order
    )
    {
      PageableResponse<ProductDto> response= productService.getAll(pageNumber,pageSize,sortBy,order);
      return new ResponseEntity<>(response, HttpStatus.OK);
    }

    //getAllLive
    @GetMapping("/live")
    public ResponseEntity<PageableResponse<ProductDto>> getAllLive(
            @RequestParam(value="pageNumber",defaultValue = "0",required = false) int pageNumber,
            @RequestParam(value="pageSize",defaultValue = "10",required = false) int pageSize,
            @RequestParam(value="sortBy",defaultValue = "title",required = false) String sortBy,
            @RequestParam(value="order",defaultValue = "asc",required = false) String order
    )
    {
        PageableResponse<ProductDto> response= productService.getAllLive(pageNumber,pageSize,sortBy,order);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    //search

    @GetMapping("/search/{keywords}")
    public ResponseEntity<PageableResponse<ProductDto>> searchProduct(
            @PathVariable String keywords,
            @RequestParam(value="pageNumber",defaultValue = "0",required = false) int pageNumber,
            @RequestParam(value="pageSize",defaultValue = "10",required = false) int pageSize,
            @RequestParam(value="sortBy",defaultValue = "title",required = false) String sortBy,
            @RequestParam(value="order",defaultValue = "asc",required = false) String order
    )
    {
        PageableResponse<ProductDto> response= productService.searchByTitle(keywords,pageNumber,pageSize,sortBy,order);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    //uploadImage
    @PostMapping("/image/{productId}")
    public ResponseEntity<ImageResponse> uploadImage(
         @PathVariable String productId,
         @RequestParam("productImage") MultipartFile image
    ) throws IOException {
        String fileName= fileService.uploadImage(image,imagePath);
        ProductDto productDto=productService.get(productId);
        productDto.setProductImageName(fileName);
        productService.update(productDto,productId);
        ImageResponse response= ImageResponse.builder().imageName(fileName).message("Product image has been uploaded successfully").status(HttpStatus.CREATED).success(true).build();
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    //serveImage
    @GetMapping("/image/{productId}")
    public void serveImage(
            @PathVariable String productId,
            HttpServletResponse servletResponse
    ) throws IOException {
       ProductDto productDto=productService.get(productId);
        InputStream resource=fileService.getResource(imagePath,productDto.getProductImageName());
        servletResponse.setContentType(MediaType.IMAGE_JPEG_VALUE);
        StreamUtils.copy(resource,servletResponse.getOutputStream());
    }

}
