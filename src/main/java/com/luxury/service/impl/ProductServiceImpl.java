package com.luxury.service.impl;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import com.luxury.controller.AdminController;
import com.luxury.model.Product;
import com.luxury.repository.ProductRepository;
import com.luxury.service.ProductService;

@Service
public class ProductServiceImpl implements ProductService {

	private static final Logger logger = LoggerFactory.getLogger(ProductServiceImpl.class);

	@Autowired
	private ProductRepository productRepository;

	@Override
	public Product saveProduct(Product product) {
		return productRepository.save(product);
	}

	@Override
	public List<Product> getAllProducts() {
		return productRepository.findAll();
	}

	@Override
	public Boolean deleteProduct(Integer id) {
		Product product = productRepository.findById(id).orElse(null);
		if (!ObjectUtils.isEmpty(product)) {
			productRepository.delete(product);
			return true;
		}
		return false;
	}

	@Override
	public Product getProductById(Integer id) {
		Product product = productRepository.findById(id).orElse(null);
		return product;
	}

	@Override
	public Product updateProduct(Product product, MultipartFile image) throws IOException {
		Product dbProduct = getProductById(product.getId());

		String imageName = image.isEmpty() ? dbProduct.getImage() : image.getOriginalFilename();

		dbProduct.setTitle(product.getTitle());
		dbProduct.setDescription(product.getDescription());
		dbProduct.setCategory(product.getCategory());
		dbProduct.setPrice(product.getPrice());
		dbProduct.setDiscount(product.getDiscount());
		// to calculate discount amount
		// eg 5% = 100*(5/100) 100-5 = 95
		Double discount = product.getPrice() * (product.getDiscount() / 100.0);
		logger.info("calculated discount :" + discount);
		Double discountPrice = product.getPrice() - discount;
		logger.info("Discounted price is :" + discountPrice);
		dbProduct.setDiscountPrice(discountPrice);
		product.setIsActive(product.getIsActive());
		dbProduct.setStock(product.getStock());
		dbProduct.setImage(imageName);

		Product updateProduct = productRepository.save(dbProduct);
		if (!ObjectUtils.isEmpty(updateProduct)) {
			if (image.isEmpty()) {
				try {
					File saveFile = new ClassPathResource("/static/img").getFile();

					Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "Latest Products"
							+ File.separator + image.getOriginalFilename());

					logger.info("Path to update the product :" + path);
					Files.copy(image.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

				} catch (Exception e) {
					e.printStackTrace();
				}

			}
			return product;
		}
		return null;
	}

	@Override
	public List<Product> getAllActiveProducts(String category) {
		//to check if category is empty
		List<Product> products = null;
		if(ObjectUtils.isEmpty(category)) {
			products = productRepository.findByIsActiveTrue();
		}else {
			products = productRepository.findByCategory(category);
		}

		return products;
	}

}
