package com.luxury.service;

import java.util.List;

import com.luxury.model.Category;

public interface CategoryService {
	
	public Category saveCategory(Category category);
	
	public Boolean existCategory(String categoryName);
	
	public List<Category> getAllCategory();

	public Boolean deleteCategory(int id);
	
	public Category getCategoryById(int id);
	
	//chek which category is active
	public List<Category> getAllActiveCategory();
}
