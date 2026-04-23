package javaweb_session14.ex1.repository;

import javaweb_session14.ex1.model.entity.Vendor;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class VendorRepository {
    @Autowired
    private SessionFactory sessionFactory;

    public List<Vendor> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("from Vendor", Vendor.class)
                .getResultList();
    }

    public void save(Vendor vendor) {
        sessionFactory.getCurrentSession().persist(vendor);
    }

    public void executeNativeUpdate(String query) {
        sessionFactory.getCurrentSession().createNativeQuery(query).executeUpdate();
    }
}

