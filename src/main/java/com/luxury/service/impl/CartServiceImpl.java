package com.luxury.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.luxury.model.Cart;

import com.luxury.model.Product;
import com.luxury.model.UserDtls;
import com.luxury.repository.CartRepository;
import com.luxury.repository.ProductRepository;
import com.luxury.repository.UserRepository;
import com.luxury.service.CartService;

@Service
public class CartServiceImpl implements CartService {
	@Autowired
	private CartRepository cartRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private ProductRepository productRepository;

	@Override
	public Cart saveCart(Integer productId, Integer userId) {
		UserDtls userDtls = userRepository.findById(userId).get();
		Product product = productRepository.findById(productId).get();
		// for first time add to cart and second time increase the quantity only for
		// same logged in user
		// first check product and user id is not null for cart
		Cart cartStatus = cartRepository.findByProductIdAndUserId(productId, userId);
		Cart cart = null;

		if (ObjectUtils.isEmpty(cartStatus)) {
			cart = new Cart();
			cart.setProduct(product);
			cart.setUser(userDtls);
			cart.setQuantity(1);
			cart.setTotalPrice(1 * product.getDiscountPrice());
		} else {
			cart = cartStatus;
			cart.setQuantity(cart.getQuantity() + 1);
			cart.setTotalPrice(cart.getQuantity() * cart.getProduct().getDiscountPrice());
		}
		Cart saveCart = cartRepository.save(cart);
		return saveCart;
	}

	@Override
	public List<Cart> getCartsByUser(Integer userId) {
		List<Cart> carts = cartRepository.findByUserId(userId);
		// to get the total price by quantity-wise
		Double totalOrderPrice = 0.0;
		List<Cart> updatedCarts = new ArrayList<>();
		for (Cart cart : carts) {
			Double totalPrice = cart.getProduct().getDiscountPrice() * cart.getQuantity();
			cart.setTotalPrice(totalPrice);
			totalOrderPrice += totalPrice;
			cart.setTotalOrderPrice(totalOrderPrice);
			updatedCarts.add(cart);
		}
		return updatedCarts;
	}

	@Override
	public Integer getCountCart(Integer userId) {
		Integer countByUserId = cartRepository.countByUserId(userId);
		return countByUserId;
	}

	@Override
	public void updateQuantity(String sy, Integer cid) {
		Cart cart = cartRepository.findById(cid).get();
		int updateQuantity;
		if (sy.equalsIgnoreCase("de")) {
			updateQuantity = cart.getQuantity() - 1;

			if (updateQuantity <= 0) {
				cartRepository.delete(cart);
			} else {
				cart.setQuantity(updateQuantity);
				cartRepository.save(cart);
			}
		} else {
			updateQuantity = +cart.getQuantity() + 1;
			cart.setQuantity(updateQuantity);
			cartRepository.save(cart);
		}
	}

}
