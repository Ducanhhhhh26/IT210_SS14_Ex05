package javaweb_session14.ex1.service;

import javaweb_session14.ex1.model.entity.*;
import javaweb_session14.ex1.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Scanner;
import java.util.List;

@Service
public class PaymentService {

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderDetailRepository orderDetailRepository;

    @Autowired
    private VendorRepository vendorRepository;

    @Autowired
    private VendorPaymentService vendorPaymentService;

    @Transactional
    public void deposit(Long walletId, BigDecimal amount) {
        Wallet wallet = walletRepository.findById(walletId);
        if (wallet == null) {
            System.out.println("Khong tim thay vi!");
            return;
        }
        wallet.setBalance(wallet.getBalance().add(amount));
        walletRepository.update(wallet);
        System.out.println("Nap tien thanh cong. So du hien tai: " + wallet.getBalance());
    }

    @Transactional(readOnly = true)
    public void showProducts() {
        List<Product> products = productRepository.findAll();
        System.out.println("--- Danh sach san pham ---");
        for (Product p : products) {
            System.out.println("ID: " + p.getId() + " | Ten: " + p.getName() + " | Gia: " + p.getPrice() + " | Kho: " + p.getStock() + " | Vendor: " + p.getVendor().getName());
        }
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void checkoutMultiVendor(Long customerWalletId, Scanner scanner) {
        Wallet customerWallet = walletRepository.findById(customerWalletId);
        if (customerWallet == null) {
            System.out.println("Loi: Khong tim thay vi khach hang!");
            return;
        }

        System.out.print("Nhap ID cac san pham muon mua (cach nhau boi dau phay): ");
        String[] productIds = scanner.nextLine().split(",");

        BigDecimal totalCost = BigDecimal.ZERO;

        Order order = new Order();
        order.setCustomerWallet(customerWallet);
        order.setStatus("PENDING");
        orderRepository.save(order);

        for (String pIdStr : productIds) {
            Long pId = Long.parseLong(pIdStr.trim());
            Product product = productRepository.findById(pId);
            if (product == null) {
                throw new RuntimeException("San pham ID " + pId + " khong ton tai!");
            }
            if (product.getStock() <= 0) {
                throw new RuntimeException("San pham " + product.getName() + " da het hang!");
            }

            System.out.print("Nhap so luong cho " + product.getName() + ": ");
            int qty = Integer.parseInt(scanner.nextLine());

            if (product.getStock() < qty) {
                throw new RuntimeException("Khong du ton kho cho san pham " + product.getName());
            }

            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setProduct(product);
            detail.setQuantity(qty);
            orderDetailRepository.save(detail);

            BigDecimal cost = product.getPrice().multiply(new BigDecimal(qty));
            totalCost = totalCost.add(cost);

            // Tru stock tam thoi
            product.setStock(product.getStock() - qty);
            productRepository.update(product);
        }

        if (customerWallet.getBalance().compareTo(totalCost) < 0) {
            throw new RuntimeException("So du khong du (Can: " + totalCost + ", Co: " + customerWallet.getBalance() + ")");
        }

        // Tru tien khach
        customerWallet.setBalance(customerWallet.getBalance().subtract(totalCost));
        walletRepository.update(customerWallet);

        // Thanh toan cho tung vendor
        List<OrderDetail> details = orderDetailRepository.findByOrderId(order.getId());

        for (OrderDetail detail : details) {
            Product p = detail.getProduct();
            Vendor v = p.getVendor();
            BigDecimal amountToVendor = p.getPrice().multiply(new BigDecimal(detail.getQuantity()));

            // Goi service con de chuyen tien
            vendorPaymentService.payToVendor(v.getId(), amountToVendor);
        }

        order.setStatus("SUCCESS");
        orderRepository.update(order);
        System.out.println("Thanh toan don hang da ben THANH CONG! Tong tien: " + totalCost);
    }

    @Transactional(readOnly = true)
    public void showRevenue() {
        System.out.println("--- Thong ke doanh thu Vendor ---");
        List<Vendor> vendors = vendorRepository.findAll();
        for (Vendor v : vendors) {
            List<Wallet> wList = walletRepository.findByOwnerName("Vendor_" + v.getId());
            if (!wList.isEmpty()) {
                System.out.println("Vendor " + v.getName() + " | Doanh thu: " + wList.get(0).getBalance());
            }
        }
    }
}
