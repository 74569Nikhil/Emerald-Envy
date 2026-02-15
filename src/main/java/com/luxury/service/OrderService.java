package com.luxury.service;

import java.util.List;

import com.luxury.model.OrderRequest;
import com.luxury.model.ProductOrder;

public interface OrderService {
	
	public void saveOrder(Integer userId, OrderRequest orderRequest);

	public List<ProductOrder> getOrdersByUser(Integer userId);
	
	public Boolean updateOrderStatus(Integer id, String status);
	
	public List<ProductOrder> getAllOrders();
}
