package com.gateway.controller;




import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FallbackController {


	    @RequestMapping("/fallback/user")
	    public String userFallback() {
	        return "User service is down";
	    }

	    @RequestMapping("/fallback/product")
	    public String productFallback() {
	        return "Product service is down";
	    }

	    @RequestMapping("/fallback/order")
	    public String orderFallback() {
	        return "Order service is down";
	    }

	    @RequestMapping("/fallback/payment")
	    public String paymentFallback() {
	        return "Payment service is down";
	    }

	    @RequestMapping("/fallback/notification")
	    public String notificationFallback() {
	        return "Notification service is down";
	    }
	}
   
