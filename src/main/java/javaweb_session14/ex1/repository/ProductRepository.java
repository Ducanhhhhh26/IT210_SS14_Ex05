package javaweb_session14.ex1.repository;

import javaweb_session14.ex1.model.entity.Product;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ProductRepository {
    @Autowired
    private SessionFactory sessionFactory;

    public Product findById(Long id) {
        return sessionFactory.getCurrentSession().get(Product.class, id);
    }

    public List<Product> findAll() {
        return sessionFactory.getCurrentSession().createQuery("from Product", Product.class).getResultList();
    }

    public void save(Product product) {
        sessionFactory.getCurrentSession().persist(product);
    }

    public void update(Product product) {
        sessionFactory.getCurrentSession().merge(product);
    }

    public Long count() {
        return (Long) sessionFactory.getCurrentSession().createQuery("select count(p) from Product p").uniqueResult();
    }
}

