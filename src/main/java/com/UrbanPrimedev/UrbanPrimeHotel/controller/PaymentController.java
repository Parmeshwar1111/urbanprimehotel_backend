package com.UrbanPrimedev.UrbanPrimeHotel.controller;

import com.UrbanPrimedev.UrbanPrimeHotel.service.RazorpayService;
import com.razorpay.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
@CrossOrigin(origins = "http://localhost:3000")
public class PaymentController {

    @Autowired
    private RazorpayService razorpayService;

    @GetMapping("/create-order")
    public String createOrder(@RequestParam int amount) throws Exception {

        Order order = razorpayService.createOrder(amount);
        return order.toString();
    }
}