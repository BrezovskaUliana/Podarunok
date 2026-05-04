package com.app.sweetgift.repository.impl;

import com.app.sweetgift.config.DatabaseConfig;
import com.app.sweetgift.model.Gift;
import com.app.sweetgift.model.Sweet;
import com.app.sweetgift.repository.GiftRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

/**
 * Реалізація GiftRepository через Hibernate
 */
public class GiftRepositoryImpl implements GiftRepository {
    private static final Logger logger = LoggerFactory.getLogger(GiftRepositoryImpl.class);
    private final SessionFactory sessionFactory;
    
    public GiftRepositoryImpl() {
        this.sessionFactory = DatabaseConfig.getSessionFactory();
    }
    
    public GiftRepositoryImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }
    
    @Override
    public List<Gift> findAll() {
        try (Session session = sessionFactory.openSession()) {
            Query<Gift> query = session.createQuery(
                    "SELECT DISTINCT g FROM Gift g LEFT JOIN FETCH g.sweets", Gift.class);
            return query.list();
        } catch (Exception e) {
            logger.error("Помилка пошуку всіх подарунків", e);
            return List.of();
        }
    }
    
    @Override
    public Optional<Gift> findById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            Query<Gift> query = session.createQuery(
                    "SELECT g FROM Gift g LEFT JOIN FETCH g.sweets WHERE g.id = :id", Gift.class);
            query.setParameter("id", id);
            return query.uniqueResultOptional();
        } catch (Exception e) {
            logger.error("Помилка пошуку подарунку за id: {}", id, e);
            return Optional.empty();
        }
    }
    
    @Override
    public Optional<Gift> findByName(String giftName) {
        try (Session session = sessionFactory.openSession()) {
            Query<Gift> query = session.createQuery(
                    "FROM Gift WHERE giftName = :name", Gift.class);
            query.setParameter("name", giftName);
            return query.uniqueResultOptional();
        } catch (Exception e) {
            logger.error("Помилка пошуку подарунку за назвою: {}", giftName, e);
            return Optional.empty();
        }
    }
    
    @Override
    public Optional<Gift> findGiftWithSweets(Long giftId) {
        try (Session session = sessionFactory.openSession()) {
            Gift gift = session.get(Gift.class, giftId);
            if (gift != null) {
                // Примусове завантаження колекції цукерок
                gift.getSweets().size();
            }
            return Optional.ofNullable(gift);
        } catch (Exception e) {
            logger.error("Помилка завантаження подарунку з цукерками: {}", giftId, e);
            return Optional.empty();
        }
    }
    
    @Override
    public List<Sweet> getGiftSweets(Long giftId) {
        try (Session session = sessionFactory.openSession()) {
            Query<Sweet> query = session.createQuery(
                    "SELECT s FROM Gift g JOIN g.sweets s WHERE g.id = :giftId", Sweet.class);
            query.setParameter("giftId", giftId);
            return query.list();
        } catch (Exception e) {
            logger.error("Помилка отримання цукерок подарунку: {}", giftId, e);
            return List.of();
        }
    }
    
    @Override
    public boolean addSweetToGift(Long giftId, Long sweetId) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            Gift gift = session.get(Gift.class, giftId);
            Sweet sweet = session.get(Sweet.class, sweetId);

            if (gift != null && sweet != null) {
                gift.addSweet(sweet);
                transaction.commit();
                logger.info("Цукерку {} додано до подарунку {}", sweetId, giftId);
                return true;
            }
            return false;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Помилка додавання цукерки {} до подарунку {}", sweetId, giftId, e);
            return false;
        }
    }

    @Override
    public boolean removeSweetFromGift(Long giftId, Long sweetId) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            Gift gift = session.get(Gift.class, giftId);
            Sweet sweet = session.get(Sweet.class, sweetId);

            if (gift != null && sweet != null) {
                gift.removeSweet(sweet);
                transaction.commit();
                logger.info("Цукерку {} видалено з подарунку {}", sweetId, giftId);
                return true;
            }
            return false;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Помилка видалення цукерки {} з подарунку {}", sweetId, giftId, e);
            return false;
        }
    }
    
    @Override
    public Gift save(Gift gift) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            Long id = (Long) session.save(gift);
            transaction.commit();
            gift.setId(id);
            logger.info("Подарунок збережено з ID: {}", id);
            return gift;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Помилка збереження подарунку: {}", gift.getGiftName(), e);
            throw new RuntimeException("Failed to save gift", e);
        }
    }
    
    @Override
    public Gift update(Gift gift) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            Gift managed = session.get(Gift.class, gift.getId());
            if (managed == null) {
                throw new RuntimeException("Gift not found: " + gift.getId());
            }
            managed.setGiftName(gift.getGiftName());
            managed.setMaxWeight(gift.getMaxWeight());
            managed.setUpdatedAt(java.time.LocalDateTime.now());
            transaction.commit();
            logger.info("Подарунок оновлено з ID: {}", gift.getId());
            return managed;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Помилка оновлення подарунку: {}", gift.getId(), e);
            throw new RuntimeException("Failed to update gift", e);
        }
    }
    
    @Override
    public boolean delete(Long id) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            Gift gift = session.get(Gift.class, id);
            if (gift != null) {
                gift.getSweets().clear();
                session.merge(gift);
                session.remove(gift);
                transaction.commit();
                logger.info("Подарунок видалено з ID: {}", id);
                return true;
            }
            return false;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Помилка видалення подарунку з ID: {}", id, e);
            return false;
        }
    }
    
    @Override
    public boolean delete(Gift gift) {
        if (gift == null || gift.getId() == null) {
            return false;
        }
        return delete(gift.getId());
    }
    
    @Override
    public long count() {
        try (Session session = sessionFactory.openSession()) {
            Query<Long> query = session.createQuery(
                    "SELECT COUNT(*) FROM Gift", Long.class);
            return query.uniqueResult();
        } catch (Exception e) {
            logger.error("Помилка підрахунку подарунків", e);
            return 0;
        }
    }
    
    @Override
    public boolean exists(Long id) {
        try (Session session = sessionFactory.openSession()) {
            return session.get(Gift.class, id) != null;
        } catch (Exception e) {
            logger.error("Помилка перевірки існування подарунку: {}", id, e);
            return false;
        }
    }
    
    @Override
    public boolean clearGiftSweets(Long giftId) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            Gift gift = session.get(Gift.class, giftId);
            if (gift != null) {
                gift.clearSweets();
                session.merge(gift);
                transaction.commit();
                logger.info("Цукерки подарунку {} очищено", giftId);
                return true;
            }
            return false;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Помилка очищення цукерок подарунку: {}", giftId, e);
            return false;
        }
    }
}
