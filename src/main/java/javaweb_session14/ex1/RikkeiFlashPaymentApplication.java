package javaweb_session14.ex1;

import javaweb_session14.ex1.controller.PaymentController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RikkeiFlashPaymentApplication implements CommandLineRunner {

    @Autowired
    private PaymentController paymentController;

    public static void main(String[] args) {
        SpringApplication.run(RikkeiFlashPaymentApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        paymentController.run();
    }
}
