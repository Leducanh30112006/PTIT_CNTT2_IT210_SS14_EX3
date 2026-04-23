package com.ra.ptit_cntt2_it210_ss14_ex3;

import jakarta.persistence.LockModeType;
import org.hibernate.LockMode;
import org.hibernate.Session;
import org.hibernate.Transaction;


import java.time.LocalDateTime;

public class FlashSaleService {

    public void processOrder(Long userId, Long productId, int quantity) {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();


            Product product = session.find(Product.class, productId, LockModeType.PESSIMISTIC_WRITE);

            if (product == null) {
                throw new RuntimeException("Sản phẩm không tồn tại!");
            }


            System.out.println("User " + userId + " đang kiểm tra kho. Hiện có: " + product.getStock());

            if (product.getStock() < quantity) {
                throw new RuntimeException("Hết hàng! Rất tiếc, sản phẩm đã được bán hết.");
            }

            product.setStock(product.getStock() - quantity);
            session.merge(product);

            Order order = new Order();
            order.setProductId(productId);
            order.setUserId(userId);
            order.setOrderTime(LocalDateTime.now());
            order.setStatus("SUCCESS");
            session.merge(order);

            transaction.commit();
            System.out.println("=> User " + userId + ": Chốt đơn thành công!");

        } catch (org.hibernate.PessimisticLockException e) {
            if (transaction != null) transaction.rollback();
            System.err.println("Thông báo: Hệ thống đang quá tải (tranh chấp khóa). Vui lòng thử lại sau!");

        } catch (RuntimeException e) {
            if (transaction != null) transaction.rollback();
            System.err.println("Thông báo: " + e.getMessage());

        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            System.err.println("Lỗi hệ thống: " + e.getMessage());

        } finally {
            session.close();
        }
    }
}