package com.luxury.service;

import java.util.List;

import com.luxury.model.Cart;

public interface CartService {

	public Cart saveCart(Integer productId,Integer userId);
	
	public List<Cart> getCartsByUser(Integer userId);
	
	//get track added cart count as per user
	public Integer getCountCart(Integer userId);

	public void updateQuantity(String sy, Integer cid);
}
