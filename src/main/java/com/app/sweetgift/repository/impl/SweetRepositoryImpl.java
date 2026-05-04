package com.app.sweetgift.repository.impl;

import com.app.sweetgift.config.DatabaseConfig;
import com.app.sweetgift.model.Sweet;
import com.app.sweetgift.repository.SweetRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

/**
 * Реалізація SweetRepository через Hibernate
 */
public class SweetRepositoryImpl implements SweetRepository {
    private static final Logger logger = LoggerFactory.getLogger(SweetRepositoryImpl.class);
    private final SessionFactory sessionFactory;
    
    public SweetRepositoryImpl() {
        this.sessionFactory = DatabaseConfig.getSessionFactory();
    }
    
    public SweetRepositoryImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }
    
    @Override
    public List<Sweet> findAll() {
        try (Session session = sessionFactory.openSession()) {
            Query<Sweet> query = session.createQuery("FROM Sweet", Sweet.class);
            return query.list();
        } catch (Exception e) {
            logger.error("Помилка пошуку всіх цукерок", e);
            return List.of();
        }
    }
    
    @Override
    public Optional<Sweet> findById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            Sweet sweet = session.get(Sweet.class, id);
            return Optional.ofNullable(sweet);
        } catch (Exception e) {
            logger.error("Помилка пошуку цукерки за id: {}", id, e);
            return Optional.empty();
        }
    }
    
    @Override
    public List<Sweet> findByCandyType(String candyType) {
        try (Session session = sessionFactory.openSession()) {
            Query<Sweet> query = session.createQuery(
                    "FROM Sweet WHERE candyType = :type", Sweet.class);
            query.setParameter("type", candyType);
            return query.list();
        } catch (Exception e) {
            logger.error("Помилка пошуку цукерок за типом: {}", candyType, e);
            return List.of();
        }
    }
    
    @Override
    public List<Sweet> findBySugarContentRange(Double minSugar, Double maxSugar) {
        try (Session session = sessionFactory.openSession()) {
            Query<Sweet> query = session.createQuery(
                    "FROM Sweet WHERE sugarContent BETWEEN :min AND :max", Sweet.class);
            query.setParameter("min", minSugar);
            query.setParameter("max", maxSugar);
            return query.list();
        } catch (Exception e) {
            logger.error("Помилка пошуку цукерок за вмістом цукру: {}-{}", minSugar, maxSugar, e);
            return List.of();
        }
    }
    
    @Override
    public List<Sweet> findByCalorieRange(Double minCalories, Double maxCalories) {
        try (Session session = sessionFactory.openSession()) {
            Query<Sweet> query = session.createQuery(
                    "FROM Sweet WHERE calories BETWEEN :min AND :max", Sweet.class);
            query.setParameter("min", minCalories);
            query.setParameter("max", maxCalories);
            return query.list();
        } catch (Exception e) {
            logger.error("Помилка пошуку цукерок за калорійністю: {}-{}", minCalories, maxCalories, e);
            return List.of();
        }
    }
    
    @Override
    public List<Sweet> findByWeightRange(Double minWeight, Double maxWeight) {
        try (Session session = sessionFactory.openSession()) {
            Query<Sweet> query = session.createQuery(
                    "FROM Sweet WHERE weight BETWEEN :min AND :max", Sweet.class);
            query.setParameter("min", minWeight);
            query.setParameter("max", maxWeight);
            return query.list();
        } catch (Exception e) {
            logger.error("Помилка пошуку цукерок за вагою: {}-{}", minWeight, maxWeight, e);
            return List.of();
        }
    }
    
    @Override
    public Optional<Sweet> findByName(String name) {
        try (Session session = sessionFactory.openSession()) {
            Query<Sweet> query = session.createQuery(
                    "FROM Sweet WHERE name = :name", Sweet.class);
            query.setParameter("name", name);
            return query.uniqueResultOptional();
        } catch (Exception e) {
            logger.error("Помилка пошуку цукерки за назвою: {}", name, e);
            return Optional.empty();
        }
    }
    
    @Override
    public List<Sweet> findByManufacturer(String manufacturer) {
        try (Session session = sessionFactory.openSession()) {
            Query<Sweet> query = session.createQuery(
                    "FROM Sweet WHERE manufacturer = :manufacturer", Sweet.class);
            query.setParameter("manufacturer", manufacturer);
            return query.list();
        } catch (Exception e) {
            logger.error("Помилка пошуку цукерок за виробником: {}", manufacturer, e);
            return List.of();
        }
    }
    
    @Override
    public Sweet save(Sweet sweet) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            Long id = (Long) session.save(sweet);
            transaction.commit();
            sweet.setId(id);
            logger.info("Цукерку збережено з ID: {}", id);
            return sweet;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Помилка збереження цукерки: {}", sweet.getName(), e);
            throw new RuntimeException("Failed to save sweet", e);
        }
    }
    
    @Override
    public Sweet update(Sweet sweet) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            session.merge(sweet);
            transaction.commit();
            logger.info("Цукерку оновлено з ID: {}", sweet.getId());
            return sweet;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Помилка оновлення цукерки: {}", sweet.getId(), e);
            throw new RuntimeException("Failed to update sweet", e);
        }
    }
    
    @Override
    public boolean delete(Long id) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            Sweet sweet = session.get(Sweet.class, id);
            if (sweet != null) {
                session.remove(sweet);
                transaction.commit();
                logger.info("Цукерку видалено з ID: {}", id);
                return true;
            }
            return false;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Помилка видалення цукерки з ID: {}", id, e);
            return false;
        }
    }
    
    @Override
    public boolean delete(Sweet sweet) {
        if (sweet == null || sweet.getId() == null) {
            return false;
        }
        return delete(sweet.getId());
    }
    
    @Override
    public long count() {
        try (Session session = sessionFactory.openSession()) {
            Query<Long> query = session.createQuery(
                    "SELECT COUNT(*) FROM Sweet", Long.class);
            return query.uniqueResult();
        } catch (Exception e) {
            logger.error("Помилка підрахунку цукерок", e);
            return 0;
        }
    }
    
    @Override
    public boolean exists(Long id) {
        try (Session session = sessionFactory.openSession()) {
            return session.get(Sweet.class, id) != null;
        } catch (Exception e) {
            logger.error("Помилка перевірки існування цукерки: {}", id, e);
            return false;
        }
    }
}
