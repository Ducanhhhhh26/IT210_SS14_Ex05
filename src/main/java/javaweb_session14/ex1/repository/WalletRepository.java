package javaweb_session14.ex1.repository;

import javaweb_session14.ex1.model.entity.Wallet;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class WalletRepository {
    @Autowired
    private SessionFactory sessionFactory;

    public Wallet findById(Long id) {
        return sessionFactory.getCurrentSession().get(Wallet.class, id);
    }

    public List<Wallet> findByOwnerName(String ownerName) {
        return sessionFactory.getCurrentSession()
                .createQuery("from Wallet where ownerName = :name", Wallet.class)
                .setParameter("name", ownerName)
                .getResultList();
    }

    public void save(Wallet wallet) {
        sessionFactory.getCurrentSession().persist(wallet);
    }

    public void update(Wallet wallet) {
        sessionFactory.getCurrentSession().merge(wallet);
    }
}

