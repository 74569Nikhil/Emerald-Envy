package com.luxury.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.luxury.model.Category;
import com.luxury.model.Product;
import com.luxury.model.UserDtls;
import com.luxury.service.CartService;
import com.luxury.service.CategoryService;
import com.luxury.service.ProductService;
import com.luxury.service.UserService;
import com.luxury.util.CommonUtil;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
public class HomeController {

	private static final Logger logger = LoggerFactory.getLogger(HomeController.class);

	@Autowired
	private CategoryService categoryService;

	@Autowired
	private ProductService productService;

	@Autowired
	private UserService userService;

	@Autowired
	private CommonUtil commonUtil;

	@Autowired
	private BCryptPasswordEncoder passwordEncoder;

	@Autowired
	private CartService cartService;

	@ModelAttribute
	public void getUserDetails(Principal p, Model m) {
		if (p != null) {
			logger.info("user login");
			String email = p.getName();
			UserDtls userDtls = userService.getUserByEmail(email);
			m.addAttribute("user", userDtls);
			// to get the total count added by the logged in user
			// writing here because after user logged in then pricipal object getting and
			// want count for logged in user otherwise it give NULLPOINTER EXCEPTION
			Integer countCart = cartService.getCountCart(userDtls.getId());
			m.addAttribute("countCart", countCart);
		}
		List<Category> getAllActiveCategory = categoryService.getAllActiveCategory();
		m.addAttribute("categories", getAllActiveCategory);
	}

	@GetMapping("/")
	public String index() {
		logger.info("In index page");
		return "index";
	}

	@GetMapping("/signin")
	public String login() {
		logger.info("In login page");
		return "login";
	}

	@GetMapping("/register")
	public String register() {
		logger.info("In register page");
		return "register";
	}

	// to get the category-wise product use request param
	// default value="" to avoid bad request because in category there is no value
	// present
	// first time show all categories to user
	@GetMapping("/products")
	public String products(Model model, @RequestParam(value = "category", defaultValue = "") String category) {
		logger.info("multiple products");
		logger.info("received categories :" + category);
		List<Category> categories = categoryService.getAllActiveCategory();
		List<Product> products = productService.getAllActiveProducts(category);
		logger.info("product info active and category-wise :" + products);
		model.addAttribute("categories", categories);
		model.addAttribute("products", products);
		model.addAttribute("paramValue", category);
		return "product";
	}

	@GetMapping("/product/{id}")
	public String product(@PathVariable int id, Model model) {
		logger.info("single products");
		Product productById = productService.getProductById(id);
		logger.info("get product with id :" + productById);
		model.addAttribute("product", productById);
		return "view_product";
	}

	@PostMapping("/saveUser")
	public String saveUser(@ModelAttribute UserDtls userDtls, @RequestParam("img") MultipartFile file,
			HttpSession httpSession) throws IOException {
		// if user don't upload image then default image
		String imageName = file.isEmpty() ? "default.jpg" : file.getOriginalFilename();
		userDtls.setProfileImage(imageName);
		UserDtls saveUser = userService.saveUser(userDtls);
		// user is not null and file is not empty
		if (!ObjectUtils.isEmpty(saveUser)) {
			if (!file.isEmpty()) {
				File saveFile = new ClassPathResource("static/img").getFile();

				Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "profile_img" + File.separator
						+ file.getOriginalFilename());
				System.err.println("path :" + path);
				Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
				httpSession.setAttribute("succMsg", "User Register Successfully");
			}
		} else {
			httpSession.setAttribute("errorMsg", "something went wrong");

		}
		return "redirect:/register";
	}

	// forgot password
	@GetMapping("/forgot-password")
	public String showForgotPassword() {

		return "forgot_password.html";
	}

	@PostMapping("/forgot-password")
	public String processForgotPassword(@RequestParam String email, HttpSession httpSession,
			HttpServletRequest httpServletRequest) throws UnsupportedEncodingException, MessagingException {
		UserDtls userByEamil = userService.getUserByEmail(email);
		if (ObjectUtils.isEmpty(userByEamil)) {
			httpSession.setAttribute("errorMsg", "Invalid Email");
		} else {
			String resetToken = UUID.randomUUID().toString();
			userService.updateUserResetToken(email, resetToken);
			// Generate URL
			String url = CommonUtil.generateUrl(httpServletRequest) + "/reset-password?token=" + resetToken;
			Boolean sendEmail = commonUtil.sendMail(url, email);
			if (sendEmail) {
				httpSession.setAttribute("succMsg", "Please check yor for password message.password reset link sent");
			} else {
				httpSession.setAttribute("errorMsg", "Something wrong on server mail not sent");
			}
		}
		return "redirect:/forgot-password";
	}

	@GetMapping("/reset-password")
	public String showResetPassword(@RequestParam String token, HttpSession httpSession, Model model) {
		UserDtls userByToken = userService.getUserByToken(token);
		if (userByToken == null) {
			model.addAttribute("msg", "Your Link is Invalid or expired");
			return "message";
		}
		model.addAttribute("token", token);
		return "reset_password";
	}

	@PostMapping("/reset-password")
	public String resetPassword(@RequestParam String token, @RequestParam String password,
			@RequestParam String confirmPassword, HttpSession httpSession, Model model) {
		UserDtls userByToken = userService.getUserByToken(token);
		if (userByToken == null) {
			model.addAttribute("msg", "Your Link is Invalid or expired");
			return "message";
		}

		if (!password.equals(confirmPassword)) {
			model.addAttribute("msg", "Passwords do not match");
			model.addAttribute("token", token);
			return "reset_password";
		}
		userByToken.setPassword(passwordEncoder.encode(password));
		userByToken.setResetToken(null);
		userService.updateUser(userByToken);
		// httpSession.setAttribute("succMsg", "password change successfully");
		model.addAttribute("msg", "password change successfully");
		return "message";

	}
}
