package javaweb_session14.ex1.repository;

import javaweb_session14.ex1.model.entity.Order;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class OrderRepository {
    @Autowired
    private SessionFactory sessionFactory;

    public void save(Order order) {
        sessionFactory.getCurrentSession().persist(order);
    }

    public void update(Order order) {
        sessionFactory.getCurrentSession().merge(order);
    }
}

