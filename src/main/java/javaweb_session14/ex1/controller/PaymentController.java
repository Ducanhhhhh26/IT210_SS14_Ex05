package javaweb_session14.ex1.controller;

import javaweb_session14.ex1.model.entity.*;
import javaweb_session14.ex1.repository.ProductRepository;
import javaweb_session14.ex1.repository.VendorRepository;
import javaweb_session14.ex1.repository.WalletRepository;
import javaweb_session14.ex1.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Scanner;

@Controller
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private VendorRepository vendorRepository;

    @Autowired
    private WalletRepository walletRepository;

    public void run() {
        initData();

        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("=== Rikkei Flash-Payment ===");
            System.out.println("1. Nap tien vi");
            System.out.println("2. Xem danh sach san pham & kho");
            System.out.println("3. Thanh toan don hang da ben");
            System.out.println("4. Thong ke doanh thu & Thoat");
            System.out.print("Chon chuc nang (hoac nhan enter de tai lai menu): ");
            String choice = scanner.nextLine();

            if (choice.isEmpty()) continue;

            try {
                switch (choice) {
                    case "1":
                        System.out.print("Nhap ID vi: ");
                        Long walletId = Long.parseLong(scanner.nextLine());
                        System.out.print("Nhap so tien nap: ");
                        BigDecimal amount = new BigDecimal(scanner.nextLine());
                        paymentService.deposit(walletId, amount);
                        break;
                    case "2":
                        paymentService.showProducts();
                        break;
                    case "3":
                        System.out.print("Nhap ID vi khach hang (Customer): ");
                        Long customerWalletId = Long.parseLong(scanner.nextLine());
                        paymentService.checkoutMultiVendor(customerWalletId, scanner);
                        break;
                    case "4":
                        paymentService.showRevenue();
                        System.out.println("Thoat chuong trinh.");
                        System.exit(0);
                        return;
                    default:
                        System.out.println("Chon sai, vui long thu lai!");
                }
            } catch (NumberFormatException e) {
                System.out.println("Loi: Vui long nhap so hop le!");
            } catch (Exception e) {
                System.out.println("Loi he thong: " + e.getMessage());
            }
        }
    }

    @Transactional
    public void initData() {
        Long count = productRepository.count();
        if (count == 0) {
            Vendor v1 = new Vendor(); v1.setName("Vendor A");
            Vendor v2 = new Vendor(); v2.setName("Vendor B");
            vendorRepository.save(v1); vendorRepository.save(v2);

            Product p1 = new Product(); p1.setName("Phone"); p1.setPrice(new BigDecimal("1000")); p1.setStock(10); p1.setVendor(v1);
            Product p2 = new Product(); p2.setName("Laptop"); p2.setPrice(new BigDecimal("2000")); p2.setStock(5); p2.setVendor(v2);
            productRepository.save(p1); productRepository.save(p2);

            Wallet customerWallet = new Wallet();
            customerWallet.setOwnerName("Customer_1");
            customerWallet.setBalance(new BigDecimal("5000"));
            walletRepository.save(customerWallet);
            System.out.println("Khoi tao du lieu mau thanh cong. Wallet ID cua khach hang la: " + customerWallet.getId());

            // Add Vendor 999 to test rollback
            Vendor v999 = new Vendor(); v999.setName("Vendor Error");
            vendorRepository.save(v999);
            vendorRepository.executeNativeUpdate("UPDATE vendors SET id = 999 where name = 'Vendor Error'");

            Product p3 = new Product(); p3.setName("Error Product"); p3.setPrice(new BigDecimal("100")); p3.setStock(10); p3.setVendor(v999);
            productRepository.save(p3);
        }
    }
}

