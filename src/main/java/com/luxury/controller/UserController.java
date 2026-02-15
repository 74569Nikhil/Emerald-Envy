package com.luxury.controller;

import java.security.Principal;
import java.util.Iterator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.luxury.model.Cart;
import com.luxury.model.Category;
import com.luxury.model.OrderRequest;
import com.luxury.model.ProductOrder;
import com.luxury.model.UserDtls;
import com.luxury.service.CartService;
import com.luxury.service.CategoryService;
import com.luxury.service.OrderService;
import com.luxury.service.UserService;
import com.luxury.util.OrderStatus;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class UserController {
	private static final Logger logger = LoggerFactory.getLogger(UserController.class);

	@Autowired
	private UserService userService;

	@Autowired
	private CategoryService categoryService;

	@Autowired
	private CartService cartService;

	@Autowired
	private OrderService orderService;

	@GetMapping("/")
	public String home() {
		return "user/home";
	}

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

	@GetMapping("/addCart")
	public String addToCart(@RequestParam Integer pid, @RequestParam Integer uid, HttpSession httpSession) {
		Cart saveCart = cartService.saveCart(pid, uid);
		if (ObjectUtils.isEmpty(saveCart)) {
			httpSession.setAttribute("errorMsg", "Product add to cart failed");
		} else {
			httpSession.setAttribute("succMsg", "Product add to cart");
		}
		return "redirect:/product/" + pid;
	}

	@GetMapping("/cart")
	public String loadCartPage(Principal principal, Model m) {
		// first find the logged in user
		UserDtls user = getLoggedInUserDetails(principal);
		List<Cart> cartsByUser = cartService.getCartsByUser(user.getId());
		m.addAttribute("carts", cartsByUser);
		if (cartsByUser.size() > 0) {
			Double totalOrderPrice = cartsByUser.get(cartsByUser.size() - 1).getTotalOrderPrice();
			m.addAttribute("totalOrderPrice", totalOrderPrice);
		}
		return "user/cart";
	}

	@GetMapping("/cartQuantityUpdate")
	public String updateCartQuantity(@RequestParam String sy, @RequestParam Integer cid) {
		cartService.updateQuantity(sy, cid);
		return "redirect:/user/cart";

	}

	private UserDtls getLoggedInUserDetails(Principal principal) {
		String email = principal.getName();
		UserDtls userDtls = userService.getUserByEmail(email);
		return userDtls;
	}

	@GetMapping("/orders")
	public String orderPage(Principal p, Model m) {
		UserDtls user = getLoggedInUserDetails(p);
		List<Cart> carts = cartService.getCartsByUser(user.getId());
		m.addAttribute("carts", carts);
		if (carts.size() > 0) {
			Double orderPrice = carts.get(carts.size() - 1).getTotalOrderPrice();
			Double totalOrderPrice = carts.get(carts.size() - 1).getTotalOrderPrice() + 250 + 100;
			m.addAttribute("orderPrice", orderPrice);
			m.addAttribute("totalOrderPrice", totalOrderPrice);
		}
		return "/user/order";
	}

	@PostMapping("/save-order")
	public String saveOrder(@ModelAttribute OrderRequest request, Principal p) {
		UserDtls getLoggedInUserDetails = getLoggedInUserDetails(p);
		orderService.saveOrder(getLoggedInUserDetails.getId(), request);
		return "redirect:/user/success";
	}

	@GetMapping("/success")
	public String loadSuccess() {
		return "/user/success";
	}

	@GetMapping("/user-orders")
	public String myOrder(Model m, Principal p) {
		UserDtls loggedInUser = getLoggedInUserDetails(p);
		List<ProductOrder> orders = orderService.getOrdersByUser(loggedInUser.getId());
		m.addAttribute("orders", orders);
		return "/user/my_orders";
	}
	
	@GetMapping("/update-status")
	public String updateOrderStatus(@RequestParam Integer id, @RequestParam Integer st, HttpSession httpSession) {
		OrderStatus[] values = OrderStatus.values();
		String status = null;
		for (OrderStatus orderStatus : values) {
			if(orderStatus.getId().equals(st)) {
				status= orderStatus.getName();
			}
		}
		 Boolean updateOrder = orderService.updateOrderStatus(id, status);
		 if (updateOrder) {
			 httpSession.setAttribute("succMsg", "Status Updated");
			}
		 else {
			httpSession.setAttribute("errorMsg", "something went wrong.Status not updated");
		 }
		return "redirect:/user/user-orders";
	}

}
