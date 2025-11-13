package com.example.Payment.Notification.service;

import com.example.Payment.Notification.entity.PaymentOrder;
import com.example.Payment.Notification.repo.PaymentRepo;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentService {
    @Value("${razorpay.api.key}")
    private String keyId;

    @Value(("${razorpay.api.secret}"))
    private String keySectret;

    @Autowired
    private PaymentRepo paymentRepo;

    @Autowired
    private EmailService emailService;

    public String createOrder(PaymentOrder orderDetails) throws RazorpayException {
        System.out.println("inside service.....");
        RazorpayClient client = new RazorpayClient(keyId,keySectret);

        //JSON
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount",(orderDetails.getAmount()*100));
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", "txn_"+ UUID.randomUUID());

        Order razorpayOrder = client.orders.create(orderRequest);
        System.out.println(razorpayOrder.toString());

        orderDetails.setOrderId(razorpayOrder.get("id"));
        orderDetails.setStatus("Created");
        orderDetails.setCreatedAt(LocalDateTime.now());


        paymentRepo.save(orderDetails);
        return razorpayOrder.toString();
    }

    public void updateOrderStatus(String paymentId, String orderId, String status){
        System.out.println("Inside update Order in service....");
        PaymentOrder order = paymentRepo.findByOrderId(orderId);
        order.setPaymentId(paymentId);
        order.setStatus(status);
        paymentRepo.save(order);
        emailService.sendEmail(order.getEmail(),order.getName(),order.getCourseName(),order.getAmount());

    }
}
