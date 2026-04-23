package javaweb_session14.ex1.repository;

import javaweb_session14.ex1.model.entity.OrderDetail;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OrderDetailRepository {
    @Autowired
    private SessionFactory sessionFactory;

    public void save(OrderDetail detail) {
        sessionFactory.getCurrentSession().persist(detail);
    }

    public List<OrderDetail> findByOrderId(Long orderId) {
        return sessionFactory.getCurrentSession()
                .createQuery("from OrderDetail where order.id = :oid", OrderDetail.class)
                .setParameter("oid", orderId)
                .getResultList();
    }
}

