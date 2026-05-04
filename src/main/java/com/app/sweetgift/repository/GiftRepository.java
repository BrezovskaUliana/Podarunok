package com.app.sweetgift.repository;

import com.app.sweetgift.model.Gift;
import com.app.sweetgift.model.Sweet;
import java.util.List;
import java.util.Optional;

/**
 * Інтерфейс репозиторію для сутностей Gift - CRUD операції
 */
public interface GiftRepository {
    
    /**
     * Знайти всі подарунки
     * @return список всіх подарунків
     */
    List<Gift> findAll();
    
    /**
     * Знайти подарунок за ID разом з усіма цукерками
     * @param id ідентифікатор подарунка
     * @return Optional з подарунком, якщо знайдено
     */
    Optional<Gift> findById(Long id);
    
    /**
     * Знайти подарунок за назвою
     * @param giftName назва подарунка
     * @return Optional з подарунком, якщо знайдено
     */
    Optional<Gift> findByName(String giftName);
    
    /**
     * Знайти подарунок разом з цукерками
     * @param giftId ідентифікатор подарунка
     * @return Optional з подарунком та усіма його цукерками
     */
    Optional<Gift> findGiftWithSweets(Long giftId);
    
    /**
     * Отримати всі цукерки у подарунку
     * @param giftId ідентифікатор подарунка
     * @return список цукерок у подарунку
     */
    List<Sweet> getGiftSweets(Long giftId);
    
    /**
     * Додати цукерку до подарунка
     * @param giftId ідентифікатор подарунка
     * @param sweetId ідентифікатор цукерки
     * @return true якщо додано успішно
     */
    boolean addSweetToGift(Long giftId, Long sweetId);
    
    /**
     * Видалити цукерку з подарунка
     * @param giftId ідентифікатор подарунка
     * @param sweetId ідентифікатор цукерки
     * @return true якщо видалено успішно
     */
    boolean removeSweetFromGift(Long giftId, Long sweetId);
    
    /**
     * Зберегти новий подарунок
     * @param gift подарунок для збереження
     * @return збережений подарунок з згенерованим ID
     */
    Gift save(Gift gift);
    
    /**
     * Оновити існуючий подарунок
     * @param gift подарунок для оновлення
     * @return оновлений подарунок
     */
    Gift update(Gift gift);
    
    /**
     * Видалити подарунок за ID
     * @param id ідентифікатор подарунка
     * @return true якщо видалено успішно
     */
    boolean delete(Long id);
    
    /**
     * Видалити подарунок за об'єктом
     * @param gift подарунок для видалення
     * @return true якщо видалено успішно
     */
    boolean delete(Gift gift);
    
    /**
     * Підрахувати всі подарунки
     * @return загальна кількість подарунків
     */
    long count();
    
    /**
     * Перевірити, чи існує подарунок
     * @param id ідентифікатор подарунка
     * @return true якщо існує
     */
    boolean exists(Long id);
    
    /**
     * Очистити всі цукерки з подарунка
     * @param giftId ідентифікатор подарунка
     * @return true якщо очищено успішно
     */
    boolean clearGiftSweets(Long giftId);
}
