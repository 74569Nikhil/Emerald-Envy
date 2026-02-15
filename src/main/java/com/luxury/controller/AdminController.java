package com.luxury.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.luxury.model.Category;
import com.luxury.model.Product;
import com.luxury.model.ProductOrder;
import com.luxury.model.UserDtls;
import com.luxury.service.CartService;
import com.luxury.service.CategoryService;
import com.luxury.service.OrderService;
import com.luxury.service.ProductService;
import com.luxury.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {

	private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

	@Autowired
	private CategoryService categoryService;

	@Autowired
	private ProductService productService;

	@Autowired
	private UserService userService;
	
	@Autowired
	private CartService cartService;
	
	@Autowired
	private OrderService orderService;

	@ModelAttribute
	public void getUserDetails(Principal p, Model m) {
		if (p != null) {
			logger.info("user login");
			String email = p.getName();
			UserDtls userDtls = userService.getUserByEmail(email);
			m.addAttribute("user", userDtls);
			Integer countCart = cartService.getCountCart(userDtls.getId());
			m.addAttribute("countCart", countCart);
		}
		List<Category> getAllActiveCategory = categoryService.getAllActiveCategory();
		m.addAttribute("categories", getAllActiveCategory);
	}

	@GetMapping("/")
	public String index() {
		logger.info("In Admin Index page");
		return "admin/index";
	}

	@GetMapping("/category")
	public String category(Model model) {
		model.addAttribute("categories", categoryService.getAllCategory());
		logger.info("In Admin category page");
		return "admin/category";
	}

	@PostMapping("/saveCategory")
	public String saveCategory(@ModelAttribute Category category, @RequestParam("file") MultipartFile file,
			HttpSession session) throws IOException {

		String imageName = file != null ? file.getOriginalFilename() : "default.png";
		category.setImageName(imageName);

		Boolean existCategory = categoryService.existCategory(category.getName());
		if (existCategory) {
			session.setAttribute("errorMsg", "Category Name already exist");
			logger.info("Category Name already exist");
		} else {

			Category saveCategory = categoryService.saveCategory(category);

			// check if save category is empty
			if (ObjectUtils.isEmpty(saveCategory)) {
				session.setAttribute("errorMsg", "Not saved ! Internal Server error");
				logger.info("Not saved ! Internal Server error");

			} else {
				// when category added then while uploading image then give this path to the
				// image in the category folder
				// this will give the path till static/img folder
				File savefile = new ClassPathResource("static/img").getFile();

				// to get the exact absolute path
				// here can't use direct / therefore use the File.separator enum.It works line
				// next path
				Path path = Paths.get(savefile.getAbsolutePath() + File.separator + "Category" + File.separator
						+ file.getOriginalFilename());

				logger.info("Path:" + path);

				// To write/save the file in the folder
				Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
				session.setAttribute("succMsg", "Category saved successfully");
				logger.info("Category saved successfully");
			}
		}
		return "redirect:/admin/category";
	}

	@GetMapping("/deleteCategory/{id}")
	public String deleteCategory(@PathVariable int id, HttpSession session) {
		logger.info("In deleteCategory Method");
		Boolean deleteCategory = categoryService.deleteCategory(id);
		logger.info("Deleted :", deleteCategory);
		if (deleteCategory) {
			session.setAttribute("succMsg", "Category Deleted Successfully");
			logger.info("Deleted :", deleteCategory);
		} else {
			session.setAttribute("errorMsg", "Something wong !!! Category not Deleted");
			logger.info("Category not deleted");
		}
		return "redirect:/admin/category";

	}

	@GetMapping("/loadEditCategory/{id}")
	public String loadEditCategory(@PathVariable int id, Model model) {
		model.addAttribute("category", categoryService.getCategoryById(id));
		return "admin/edit_category";
	}

	@PostMapping("/updateCategory")
	public String updateCategory(@ModelAttribute Category category, @RequestParam("file") MultipartFile file,
			HttpSession session) throws IOException {
		Category oldCategory = categoryService.getCategoryById(category.getId());

		// to check suppose image not upload then show the old image otherwise show the
		// new image
		String imageName = file.isEmpty() ? oldCategory.getImageName() : file.getOriginalFilename();
		if (!ObjectUtils.isEmpty(oldCategory)) {
			oldCategory.setName(category.getName());
			oldCategory.setIsActive(category.getIsActive());
			oldCategory.setImageName(imageName);
		}
		Category updateCategory = categoryService.saveCategory(oldCategory);
		if (!ObjectUtils.isEmpty(updateCategory)) {

			// For if the image upload from outside path like from downloads but it should
			// be store in our img folder
			if (!file.isEmpty()) {
				File saveFile = new ClassPathResource("static/img").getFile();

				Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "Category" + File.separator
						+ file.getOriginalFilename());
				logger.info("Image save in the path :" + path);
				Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

			}
			session.setAttribute("succMsg", "Category Updated Successfully");
		} else {
			session.setAttribute("errorMsg", "Something went wrong !! Error while Updating");
		}
		return "redirect:/admin/loadEditCategory/" + category.getId();

	}

	@GetMapping("/loadAddProduct")
	public String loadAddProduct(Model model) {
		List<Category> categories = categoryService.getAllCategory();
		logger.info("All categories :" + categories);
		model.addAttribute("categories", categories);
		logger.info("In Admin loadAddProduct page");
		return "admin/add_product";
	}

	@PostMapping("/saveProduct")
	public String saveProduct(@ModelAttribute Product product, @RequestParam("file") MultipartFile image,
			HttpSession session) throws IOException {
		String imageName = image.isEmpty() ? "default.png" : image.getOriginalFilename();
		product.setImage(imageName);
		product.setDiscount(0);
		product.setDiscountPrice(product.getPrice());
		Product saveProduct = productService.saveProduct(product);
		if (!ObjectUtils.isEmpty(saveProduct)) {

			File saveFile = new ClassPathResource("static/img").getFile();

			Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "Latest Products" + File.separator
					+ image.getOriginalFilename());
			logger.info("Image save in the path :" + path);
			Files.copy(image.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
			session.setAttribute("succMsg", "product Saved Successfully");
		} else {
			session.setAttribute("errorMsg", "Something went wrong !! Error while save product");

		}
		return "redirect:/admin/loadAddProduct";

	}

	@GetMapping("/products")
	public String loadViewProduct(Model model) {
		List<Product> loadViewProduct = productService.getAllProducts();
		model.addAttribute("products", loadViewProduct);
		return "admin/products";
	}

	@GetMapping("/deleteProduct/{id}")
	public String deleteProduct(@PathVariable int id, HttpSession session) {
		Boolean deleteProduct = productService.deleteProduct(id);
		if (deleteProduct) {
			session.setAttribute("succMsg", "Product Deleted Successfully");
		} else {
			session.setAttribute("errorMsg", "Something Went Wrong !!");

		}
		return "redirect:/admin/products";
	}

	@GetMapping("/editProduct/{id}")
	public String loadEditProduct(@PathVariable int id, Model model) {
		Product product = productService.getProductById(id);
		List<Category> category = categoryService.getAllCategory();
		model.addAttribute("product", product);
		model.addAttribute("categories", category);
		return "admin/edit_product";

	}

	@PostMapping("/updateProduct")
	public String updateProduct(@ModelAttribute Product product, @RequestParam("file") MultipartFile image,
			HttpSession session, Model model) throws IOException {
		// check the disocunted amount should not less and > than 100
		if (product.getDiscount() < 0 || product.getDiscount() > 100) {
			session.setAttribute("errorMsg", "Invalid Discount");
		} else {
			Product updateProduct = productService.updateProduct(product, image);
			if (!ObjectUtils.isEmpty(updateProduct)) {
				session.setAttribute("succMsg", "Product Update Successfully");
			} else {
				session.setAttribute("errorMsg", "something went wrong");
			}
		}
		return "redirect:/admin/editProduct/" + product.getId();

	}

	@GetMapping("/users")
	public String getAllUsers(Model model) {
		logger.info("In get All users");
		List<UserDtls> users = userService.getAllUsers("ROLE_USER");
		model.addAttribute("users", users);
		return "admin/users";
	}
	
	@GetMapping("/updateStatus")
	public String updateUserAccountStatus(@RequestParam Boolean status, @RequestParam  Integer id,Model model,HttpSession session) {
		Boolean f = userService.updateAccountStatus(id,status);
		if(f) {
			session.setAttribute("succMsg", "Account Status Updated");
		}else {
			session.setAttribute("errorMsg", "something went wrong");

		}
		return "redirect:/admin/users";
	}
	
	@GetMapping("/orders")
	public String getAllOrders(Model model) {
		logger.info("In get All Orders");
		List<ProductOrder> allOrders= orderService.getAllOrders();
		model.addAttribute("orders", allOrders);
		return "/admin/orders";
	}
}
