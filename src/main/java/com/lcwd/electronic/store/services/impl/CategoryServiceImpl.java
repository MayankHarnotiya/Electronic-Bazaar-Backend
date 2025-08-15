package com.lcwd.electronic.store.services.impl;

import com.lcwd.electronic.store.dtos.CategoryDto;
import com.lcwd.electronic.store.dtos.PageableResponse;
import com.lcwd.electronic.store.entities.Category;
import com.lcwd.electronic.store.exceptions.ResourceNotFoundException;
import com.lcwd.electronic.store.helper.Helper;
import com.lcwd.electronic.store.repositories.CategoryRepository;
import com.lcwd.electronic.store.services.CategoryService;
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
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Value("${category.image.path}")
    private String imagePath;

    @Autowired
    private ModelMapper modelMapper;

    Logger logger  = LoggerFactory.getLogger(CategoryServiceImpl.class);

    @Override
    public CategoryDto create(CategoryDto categoryDto) {
        //creating random categoryID
        String categoryId = UUID.randomUUID().toString();
        categoryDto.setCategoryId(categoryId);
        Category category = modelMapper.map(categoryDto, Category.class);
        Category savedCategory = categoryRepository.save(category);
        return modelMapper.map(savedCategory, CategoryDto.class);
    }

    @Override
    public CategoryDto update(CategoryDto categoryDto, String categoryId) {
        //get category of given Id
       Category category =categoryRepository.findById(categoryId).orElseThrow(()-> new ResourceNotFoundException("Category not found with given Id"));

       //update details
        category.setTitle(categoryDto.getTitle());
        category.setDescription(categoryDto.getDescription());
        category.setImageName( categoryDto.getImageName());
        Category savedCategory = categoryRepository.save(category);
        return modelMapper.map(savedCategory, CategoryDto.class);
    }

    @Override
    public void delete(String categoryId) {
        Category category =categoryRepository.findById(categoryId).orElseThrow(()-> new ResourceNotFoundException("Category not found with given Id"));
        String fullPath=imagePath + category.getImageName();
        try {
            Path path= Paths.get(fullPath);
            Files.delete(path);
        }
        catch (NoSuchFileException e) {
            logger.info("User image not found in folder");
        } catch (IOException e) {
            e.printStackTrace();
        }
        categoryRepository.delete(category);
    }

    @Override
    public PageableResponse<CategoryDto> getAll(int pageNumber,int pageSize,String sortBy,String sortDir) {
    Sort sort = (sortDir.equalsIgnoreCase("desc"))?(Sort.by(sortBy).descending()) : (Sort.by(sortBy).ascending());
    Pageable pageable = PageRequest.of(pageNumber, pageSize,sort);
    Page<Category> categoryPage = categoryRepository.findAll(pageable);
    PageableResponse<CategoryDto> response= Helper.getPageableResponse(categoryPage,CategoryDto.class);
    return response;
    }

    @Override
    public CategoryDto get(String categoryId) {
        Category category =categoryRepository.findById(categoryId).orElseThrow(()-> new ResourceNotFoundException("Category not found with given Id"));
        return modelMapper.map(category, CategoryDto.class);
    }

    @Override
    public List<CategoryDto> searchCategory(String keyword) {
        List<Category> categories=categoryRepository.findByTitleContainingIgnoreCase(keyword);
        System.out.println("Categories found: " + categories.size());
        categories.forEach(c -> System.out.println(c.getTitle()));

        if (categories.isEmpty()) {
            throw new ResourceNotFoundException("Category not found with given keyword: " + keyword);
        }
        List<CategoryDto> dtoList=categories.stream().map(category -> modelMapper.map(category, CategoryDto.class)).collect(Collectors.toList());
        return dtoList;
    }

}
