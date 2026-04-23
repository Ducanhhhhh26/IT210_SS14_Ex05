package javaweb_session14.ex1.model.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "wallets")
public class Wallet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Khách hàng hoặc Vendor có thể có chung một bảng Wallet, mình dùng name hoặc role để phân biệt.
    // Ở đây ta đơn giản hoá: Wallet của khách hàng (có id) và Vendor có Wallet riêng
    private String ownerName;

    private BigDecimal balance;

    public Wallet() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
}


