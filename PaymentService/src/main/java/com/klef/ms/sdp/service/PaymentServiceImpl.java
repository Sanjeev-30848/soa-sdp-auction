package com.klef.ms.sdp.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.klef.ms.sdp.dto.CreatePaymentRequest;
// import com.klef.ms.sdp.client.NotificationClient;
// import com.klef.ms.sdp.dto.NotificationRequest;
import com.klef.ms.sdp.dto.OrderResponse;
import com.klef.ms.sdp.dto.PaymentResponse;
import com.klef.ms.sdp.dto.PaymentVerificationRequest;
import com.klef.ms.sdp.entity.Payment;
import com.klef.ms.sdp.repository.PaymentRepository;
import com.razorpay.PaymentLink;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;

    private final RazorpayClient razorpayClient;

    // Notification Service is not available yet
    // private final NotificationClient notificationClient;

    @Value("${razorpay.key.secret}")
    private String razorpaySecret;

    @Value("${razorpay.webhook.secret}")
    private String razorpayWebhookSecret;


    // =========================================================
    // CREATE PAYMENT LINK
    // =========================================================
    @Override
    public OrderResponse createPaymentLink(CreatePaymentRequest request) {

        try {

            // 1. Convert Rupees to Paise
            int amountInPaise = request.getAmount()
                    .multiply(BigDecimal.valueOf(100))
                    .intValueExact();

            // 2. Generate unique reference ID
            String referenceId = "AUC_" +
                    UUID.randomUUID()
                            .toString()
                            .substring(0, 20);

            // 3. Create Razorpay payment options
            JSONObject options = new JSONObject();

            options.put("amount", amountInPaise);
            options.put("currency", "INR");
            options.put("reference_id", referenceId);

            options.put(
                    "description",
                    "Auction Payment - Auction ID: "
                            + request.getAuctionId()
            );

            // 4. Customer details
            JSONObject customer = new JSONObject();

            customer.put("name", request.getCustomerName());
            customer.put("email", request.getCustomerEmail());
            customer.put("contact", request.getCustomerPhone());

            options.put("customer", customer);

            // 5. Create Razorpay Payment Link
            PaymentLink paymentLink =
                    razorpayClient.paymentLink.create(options);                   //It is an inbuilt method provided by the Razorpay Java SDK, not a method you created.

            // 6. Get Payment Link details
            String paymentLinkId =
                    paymentLink.get("id");

            String paymentLinkUrl =
                    paymentLink.get("short_url");

            // 7. Create Payment entity using Builder
            Payment payment = Payment.builder()
                    .userId(request.getUserId())
                    .auctionId(request.getAuctionId())
                    .amount(request.getAmount())
                    .currency("INR")
                    .paymentLinkId(paymentLinkId)               //paymentLinkId is more important to store than paymentLinkUrl, because your webhook uses the payment-link ID to find the payment with the query paymentRepository.findByPaymentLinkId(paymentLinkId);
                    .paymentLinkUrl(paymentLinkUrl)
                    .paymentStatus("CREATED")
                    .customerName(request.getCustomerName())
                    .customerEmail(request.getCustomerEmail())
                    .customerPhone(request.getCustomerPhone())
                    .build();

            // 8. Save payment in PostgreSQL
            paymentRepository.save(payment);

            // 9. Return response
            return OrderResponse.builder()
                    .paymentId(payment.getId())
                    .paymentLinkId(paymentLinkId)
                    .paymentLinkUrl(paymentLinkUrl)
                    .amount(request.getAmount())
                    .currency("INR")
                    .status("CREATED")
                    .message("This Payment is Initiated by:"+" "+request.getCustomerName())
                    .build();

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to create Razorpay payment link: "
                            + e.getMessage(),
                    e
            );
        }
    }


    // =========================================================
    // VERIFY PAYMENT
    // =========================================================

    @Override
    public PaymentResponse verifyPayment(PaymentVerificationRequest request) {

        try {

            // Find payment from database
            Payment payment = paymentRepository

                    .findByPaymentLinkId(
                            request.getPaymentLinkId()
                    )

                    .orElseThrow(() ->
                            new RuntimeException(
                                    "Payment not found for payment link: "
                                            + request.getPaymentLinkId()
                            )
                    );


            // Razorpay verification data
            JSONObject verificationData = new JSONObject();

            verificationData.put(
                    "razorpay_payment_link_id",
                    request.getPaymentLinkId()
            );

            verificationData.put(
                    "razorpay_payment_link_reference_id",
                    request.getPaymentLinkReferenceId()
            );

            verificationData.put(
                    "razorpay_payment_link_status",
                    request.getPaymentLinkStatus()
            );

            verificationData.put(
                    "razorpay_payment_id",
                    request.getRazorpayPaymentId()
            );

            verificationData.put(
                    "razorpay_signature",
                    request.getRazorpaySignature()
            );


            // Verify Razorpay signature
            Utils.verifyPaymentLink(
                    verificationData,
                    razorpaySecret
            );


            // Update payment
            payment.setRazorpayPaymentId(
                    request.getRazorpayPaymentId()
            );

            payment.setPaymentStatus(
                    request.getPaymentLinkStatus()
            );

            payment.setTransactionId(
                    request.getRazorpayPaymentId()
            );

            payment.setUpdatedAt(
                    LocalDateTime.now()
            );


            // Save updated payment
            paymentRepository.save(payment);


            // Notification Service will be added later
            // if ("paid".equalsIgnoreCase(
            //         request.getPaymentLinkStatus())) {
            //
            //     sendSuccessNotification(payment);
            // }


            return convertToResponse(payment);


        } catch (Exception e) {

            throw new RuntimeException(
                    "Payment verification failed: "
                            + e.getMessage(),
                    e
            );
        }
    }


     // =========================================================
    // RAZORPAY WEBHOOK
    // =========================================================

    @Override
    public void handleWebhook(String payload, String razorpaySignature) {

        try {

            // Verify Razorpay webhook signature
            Utils.verifyWebhookSignature(payload, razorpaySignature, razorpayWebhookSecret );            //This is a Razorpay SDK built-in method.It checks whether the webhook really came from Razorpay using your webhook secret.
            
         
            
            
            JSONObject webhook =
                    new JSONObject(payload);                         /*  Razorpay sends JSON as a String.

                                                                                 For example:

                                                                                     {
                                                                                      "event": "payment_link.paid",
                                                                                     "payload": {
                                                                                                     ...
                                                                                                 
                                                                                                  }
                                                                                      }

                                                                   new JSONObject(payload) allows your Java code to read that JSON.*/

          
            String event =
                    webhook.getString("event");                   //This extracts:  payment_link.paid


            // Process only successful payment-link payments
            if (!"payment_link.paid".equals(event)) {
                return;
            }

            // Get payload
            JSONObject payloadObject =
                    webhook.getJSONObject("payload");


            // Payment Link details
            JSONObject paymentLinkEntity =
                    payloadObject
                            .getJSONObject("payment_link")
                            .getJSONObject("entity");


            // Payment details
            JSONObject paymentEntity =
                    payloadObject
                            .getJSONObject("payment")
                            .getJSONObject("entity");


            String paymentLinkId =
                    paymentLinkEntity.getString("id");

            String razorpayPaymentId =
                    paymentEntity.getString("id");


            // Find payment
            Payment payment = paymentRepository

                    .findByPaymentLinkId(paymentLinkId)

                    .orElseThrow(() ->
                            new RuntimeException(
                                    "Payment not found for payment link: "
                                            + paymentLinkId
                            )
                    );


            // =================================================
            // IDEMPOTENCY
            // =================================================

            // Avoid processing the same webhook twice
            if ("SUCCESS".equalsIgnoreCase(
                    payment.getPaymentStatus())) {

                return;
            }


            // Update Razorpay payment ID
            payment.setRazorpayPaymentId(
                    razorpayPaymentId
            );


            // Razorpay payment ID as transaction ID
            payment.setTransactionId(
                    razorpayPaymentId
            );


            // Mark payment successful
            payment.setPaymentStatus(
                    "SUCCESS"
            );


            // Get payment method
            if (paymentEntity.has("method")) {

                payment.setPaymentMethod(
                        paymentEntity.getString("method")
                );
            }


            payment.setUpdatedAt(
                    LocalDateTime.now()
            );


            // Save payment
            paymentRepository.save(payment);


            // Notification Service will be added later
            // sendSuccessNotification(payment);


        } catch (Exception e) {

            throw new RuntimeException(
                    "Webhook processing failed: "
                            + e.getMessage(),
                    e
            );
        }
    }


    // =========================================================
    // GET PAYMENT BY ID
    // =========================================================

    @Override
    public PaymentResponse getPaymentById(Long id) {

        Payment payment = paymentRepository

                .findById(id)

                .orElseThrow(() ->
                        new RuntimeException(
                                "Payment not found with id: " + id
                        )
                );

        return convertToResponse(payment);
    }


    // =========================================================
    // SEND SUCCESS NOTIFICATION
    // =========================================================

    /*
    // Keep this method commented until Notification Service
    // is created.

    private void sendSuccessNotification(
            Payment payment) {

        try {

            NotificationRequest notification =
                    NotificationRequest.builder()

                            .userId(payment.getUserId())

                            .customerName(
                                    payment.getCustomerName()
                            )

                            .email(
                                    payment.getCustomerEmail()
                            )

                            .phone(
                                    payment.getCustomerPhone()
                            )

                            .subject("Payment Successful")

                            .message(
                                    "Your payment of ₹"
                                            + payment.getAmount()
                                            + " for Auction ID "
                                            + payment.getAuctionId()
                                            + " was successful."
                            )

                            .notificationType(
                                    "PAYMENT_SUCCESS"
                            )

                            .build();


            // OpenFeign call to Notification Service

            // notificationClient.sendNotification(
            //         notification
            // );

        } catch (Exception e) {

            System.err.println(
                    "Notification failed: "
                            + e.getMessage()
            );
        }
    }
    */


    // =========================================================
    // ENTITY -> RESPONSE DTO
    // =========================================================

    private PaymentResponse convertToResponse(
            Payment payment) {

        return PaymentResponse.builder()

                .id(payment.getId())

                .userId(payment.getUserId())

                .auctionId(payment.getAuctionId())

                .amount(payment.getAmount())

                .currency(payment.getCurrency())

                .paymentLinkId(
                        payment.getPaymentLinkId()
                )

                .paymentLinkUrl(
                        payment.getPaymentLinkUrl()
                )

                .razorpayPaymentId(
                        payment.getRazorpayPaymentId()
                )

                .transactionId(
                        payment.getTransactionId()
                )

                .paymentStatus(
                        payment.getPaymentStatus()
                )

                .paymentMethod(
                        payment.getPaymentMethod()
                )

                .createdAt(
                        payment.getCreatedAt()
                )

                .updatedAt(
                        payment.getUpdatedAt()
                )

                .build();
    }


    // =========================================================
    // GET PAYMENT BY LINK ID
    // =========================================================

    @Override
    public PaymentResponse getPaymentByLinkId(
            String paymentLinkId) {

        Payment payment = paymentRepository

                .findByPaymentLinkId(paymentLinkId)

                .orElseThrow(() ->
                        new RuntimeException(
                                "Payment not found with payment link id: "
                                        + paymentLinkId
                        )
                );

        return convertToResponse(payment);
    }
}