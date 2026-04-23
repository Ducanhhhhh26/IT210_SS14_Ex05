package javaweb_session14.ex1.service;

import javaweb_session14.ex1.model.entity.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javaweb_session14.ex1.repository.WalletRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
public class VendorPaymentService {

    @Autowired
    private WalletRepository walletRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void payToVendor(Long vendorId, BigDecimal amount) {
        String walletName = "Vendor_" + vendorId;
        List<Wallet> wList = walletRepository.findByOwnerName(walletName);

        Wallet vendorWallet;
        if (wList.isEmpty()) {
            vendorWallet = new Wallet();
            vendorWallet.setOwnerName(walletName);
            vendorWallet.setBalance(BigDecimal.ZERO);
            walletRepository.save(vendorWallet);
        } else {
            vendorWallet = wList.get(0);
        }

        vendorWallet.setBalance(vendorWallet.getBalance().add(amount));
        walletRepository.update(vendorWallet);

        // Mo phong ngoai le neu ID nha cung cap la 999 (Vi du test rollback)
        if (vendorId == 999L) {
            throw new RuntimeException("Loi thanh toan Vendor 999 - he thong bi loi/mang rot!");
        }
    }
}
