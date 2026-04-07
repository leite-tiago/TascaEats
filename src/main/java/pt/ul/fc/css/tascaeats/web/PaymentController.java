package pt.ul.fc.css.tascaeats.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pt.ul.fc.css.tascaeats.service.PaymentService;
import pt.ul.fc.css.tascaeats.web_dto.CreatePaymentRequest;
import pt.ul.fc.css.tascaeats.web_dto.PaymentResponse;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/order/{orderId}")
    public PaymentResponse processPayment(@PathVariable Long orderId, @RequestBody CreatePaymentRequest request) {
        return paymentService.processPayment(orderId, request);
    }

    @GetMapping("/order/{orderId}")
    public PaymentResponse getPayment(@PathVariable Long orderId) {
        return paymentService.getPaymentByOrderId(orderId);
    }
}
