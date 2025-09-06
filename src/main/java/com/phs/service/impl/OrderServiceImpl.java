package com.phs.service.impl;

import com.phs.config.RazorPayConfig;
import com.phs.dto.*;
import com.phs.exception.APIException;
import com.phs.exception.ResourceNotFoundException;
import com.phs.model.*;
import com.phs.model.enums.OrderStatus;
import com.phs.model.enums.PaymentStatus;
import com.phs.model.enums.SettlementStatus;
import com.phs.repository.*;
import com.phs.service.OrderService;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final RazorPayConfig razorPayConfiguration;
    private final ProductRepository productRepository;
    private final AddressRepository addressRepository;
    private final PaymentRepository paymentRepository;
    private static final Logger LOGGER = LoggerFactory.getLogger(OrderServiceImpl.class);

    public OrderServiceImpl(OrderRepository orderRepository, UserRepository userRepository, RazorPayConfig razorPayConfiguration, ProductRepository productRepository, AddressRepository addressRepository, PaymentRepository paymentRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.razorPayConfiguration = razorPayConfiguration;
        this.productRepository = productRepository;
        this.addressRepository = addressRepository;
        this.paymentRepository = paymentRepository;
    }

    @Override
    public List<SellerOrder> getSellerOrder(String sellerId) {
        User seller = userRepository.findById(sellerId).orElseThrow(
                () -> new ResourceNotFoundException("Seller not found"));
        List<Order> orderList = orderRepository.findOrdersBySellerId(seller.getMobile());
        if (orderList.isEmpty()) {
            throw new APIException(HttpStatus.NO_CONTENT, "No orders found");
        }

        return orderList.stream()
                .map(order -> {
                    SellerOrder sellerOrder = new SellerOrder()
                            .setOrderId(order.getOrderNumber())
                            .setOrderStatus(order.getStatus())
                            .setDeliveryAddress(order.getDeliveryAddress())
                            .setTimeOfPurchase(order.getTimeOfPurchase())
                            .setDateOfPurchase(order.getDateOfPurchase())
                            .setTotalPrice(order.getTotalAmount())
                            .setBySelfDelivery(order.isBySelfDelivery());

                    userRepository.findById(order.getCustomerId())
                            .ifPresent(buyer -> sellerOrder.setBuyerName(
                                    String.join(" ", buyer.getFirstName(), buyer.getLastName())
                            ));

                    List<OrderItemDto> orderItemDtoList = order.getItems().stream()
                            .map(orderItem -> {
                                OrderItemDto itemDto = new OrderItemDto()
                                        .setProductId(orderItem.getProductId())
                                        .setSellerId(orderItem.getSellerId())
                                        .setPrice(orderItem.getPrice())
                                        .setQuantity(orderItem.getQuantity());

                                productRepository.findById(orderItem.getProductId())
                                        .ifPresent(product -> {
                                            itemDto.setProductName(product.getName());
                                            itemDto.setImageUrl(
                                                    product.getImageUrls().stream().findFirst().orElse(null)
                                            );
                                        });

                                return itemDto;
                            })
                            .collect(Collectors.toList());
                    return sellerOrder.setOrderItemList(orderItemDtoList);
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<TransactionHistory> getTransactionHistory(String sellerId) {
        User seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("Seller Not Found"));

        List<Order> orderList = orderRepository.findOrdersBySellerId(seller.getMobile());
        if (orderList.isEmpty()) {
            throw new APIException(HttpStatus.NO_CONTENT, "No transactions found");
        }
        Set<String> customerIds = orderList.stream()
                .map(Order::getCustomerId)
                .collect(Collectors.toSet());

        Set<Long> productIds = orderList.stream()
                .flatMap(order -> order.getItems().stream())
                .map(OrderItem::getProductId)
                .collect(Collectors.toSet());

        Map<String, User> customerMap = userRepository.findAllById(customerIds).stream()
                .collect(Collectors.toMap(User::getMobile, Function.identity()));

        Map<Long, Product> productMap = productRepository.findAllById(productIds).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        List<TransactionHistory> transactionHistoryList = new ArrayList<>();

        for (Order order : orderList) {
            for (OrderItem item : order.getItems()) {
                TransactionHistory tx = new TransactionHistory();
                tx.setOrderId(order.getOrderNumber());
                tx.setPrice(item.getPrice());
                tx.setOrderStatus(order.getStatus());
                tx.setDateOfPurchase(order.getDateOfPurchase());
                tx.setSettlementStatus(order.getSettlementStatus());

                User buyer = customerMap.get(order.getCustomerId());
                if (buyer != null) {
                    tx.setCustomerName(buyer.getFirstName() + " " + buyer.getLastName());
                }
                Product product = productMap.get(item.getProductId());
                if (product != null) {
                    tx.setProductName(product.getName());
                }

                transactionHistoryList.add(tx);
            }
        }
        return transactionHistoryList;
    }

    @Override
    public OrderResponse placeOrder(OrderRequest orderRequest) {
        try {
            if (!userRepository.existsById(orderRequest.getCustomerId())) {
                throw new APIException(HttpStatus.BAD_REQUEST, "Customer not found, try again");
            }
            Map<String, List<OrderItem>> groupedBySeller = orderRequest
                    .getItems()
                    .stream()
                    .collect(Collectors.groupingBy(OrderItem::getSellerId));
            List<Order> createdOrders = new ArrayList<>();
            for (Map.Entry<String, List<OrderItem>> entry : groupedBySeller.entrySet()) {
                List<OrderItem> items = entry.getValue();
                Order order = new Order();
                order.setStatus(OrderStatus.CREATED);
                order.setSettlementStatus(SettlementStatus.PENDING);
                order.setTimeOfPurchase(LocalTime.now());
                order.setDateOfPurchase(LocalDate.now());
                order.setPaymentMethod(order.getPaymentMethod());
                order.setCustomerId(order.getCustomerId());
                Address address = addressRepository.findById(orderRequest.getDeliveryAddressId())
                        .orElseThrow(() -> new ResourceNotFoundException("Address not found"));
                order.setDeliveryAddress(address);
                order.setItems(items);

                BigDecimal total = items.stream()
                        .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                order.setTotalAmount(total);
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyyyyHHmmss");
                String timestamp = LocalDateTime.now().format(formatter);
                order.setOrderNumber("ORD-" + timestamp);
                Order createdOrder = orderRepository.save(order);
                createdOrders.add(createdOrder);
            }
            BigDecimal finalAmount = BigDecimal.ZERO;
            for (Order currentOrder : createdOrders) {
                finalAmount = finalAmount.add(currentOrder.getTotalAmount());
            }
            Payment orderPayment = new Payment();
            orderPayment.setAmount(finalAmount);
            orderPayment.setUserId(orderRequest.getCustomerId());
            orderPayment.setOrderList(createdOrders);
            orderPayment.setPaymentStatus(PaymentStatus.CREATED);

            // CONVERTING TOTAL AMOUNT TO PAISE
            int totalAmountInPaise = orderPayment.getAmount().multiply(BigDecimal.valueOf(100)).intValue();
            RazorpayClient razorpayClient = new RazorpayClient(razorPayConfiguration.getRazorpayKey(),
                    razorPayConfiguration.getRazorpaySecret());
            org.json.JSONObject orderRequestJson = new JSONObject();
            orderRequestJson.put("amount", totalAmountInPaise);
            orderRequestJson.put("currency", "INR");
            orderRequestJson.put("receipt", "Receipt #1");

            // RAZORPAY ORDER CREATION
            com.razorpay.Order currentOrder = razorpayClient.orders.create(orderRequestJson);
            System.out.println("Order created: " + currentOrder.toString());
            orderPayment.setRazorpayOrderId(currentOrder.get("id"));
            Payment savedOrderPayment = paymentRepository.save(orderPayment);

            // MAPPING THE ORDER DATA INTO MAP
            Map<String, Object> orderData = new HashMap<>();
            orderData.put("id", currentOrder.get("id"));
            orderData.put("amount", currentOrder.get("amount"));
            orderData.put("currency", currentOrder.get("currency"));
            orderData.put("receipt", currentOrder.get("receipt"));
            orderData.put("status", currentOrder.get("status"));
            orderData.put("notes", currentOrder.get("notes"));
            orderData.put("created_at", currentOrder.get("created_at"));

            // SETTING THE ORDER DATA INTO ORDER RESPONSE
            OrderResponse orderResponse = new OrderResponse();
            orderResponse.setOrderStatus(savedOrderPayment.getPaymentStatus());
            orderResponse.setOrderData(orderData);
            if (currentOrder.get("status").equals("created")) {
                orderResponse.setMessage("Order created, Please make payment to confirm your order...");
            } else {
                orderResponse.setMessage("Booking not created, try again");
            }
            return orderResponse;
        } catch (RazorpayException razorpayException) {
            LOGGER.error("Error creating razorpay order : {}", razorpayException.getMessage(), razorpayException);
            return null;
        } catch (NumberFormatException numberFormatException) {
            LOGGER.error("Invalid number format : {}", numberFormatException.getMessage(), numberFormatException);
            return null;
        } catch (RuntimeException runtimeException) {
            LOGGER.error("Runtime exception occurred while handling request: {}", runtimeException.getMessage(),
                    runtimeException);
            return null;
        }
    }
}