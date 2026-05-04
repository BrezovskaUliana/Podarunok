package com.app.sweetgift.service;

import com.app.sweetgift.model.Gift;
import com.app.sweetgift.model.Sweet;
import java.util.List;
import java.util.Optional;

/**
 * Інтерфейс сервісу для бізнес-логіки подарунків
 */
public interface GiftService {
    
    /**
     * Отримати всі подарунки
     * @return список усіх подарунків
     */
    List<Gift> getAllGifts();
    
    /**
     * Отримати подарунок за ID разом з цукерками
     * @param id ідентифікатор подарунка
     * @return Optional з подарунком, якщо знайдено
     */
    Optional<Gift> getGiftById(Long id);
    
    /**
     * Створити новий подарунок
     * @param gift подарунок для створення
     * @return створений подарунок з присвоєним ID
     */
    Gift createGift(Gift gift);
    
    /**
     * Оновити існуючий подарунок
     * @param gift подарунок для оновлення
     * @return оновлений подарунок
     */
    Gift updateGift(Gift gift);
    
    /**
     * Видалити подарунок
     * @param id ідентифікатор подарунка
     * @return true якщо видалено успішно
     */
    boolean deleteGift(Long id);
    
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
     * Отримати всі цукерки в подарунку
     * @param giftId ідентифікатор подарунка
     * @return список цукерок у подарунку
     */
    List<Sweet> getGiftSweets(Long giftId);
    
    /**
     * Отримати подарунок разом з цукерками
     * @param giftId ідентифікатор подарунка
     * @return Optional з подарунком та усіма його цукерками
     */
    Optional<Gift> getGiftWithSweets(Long giftId);
    
    /**
     * Розрахувати загальну вагу подарунка
     * @param giftId ідентифікатор подарунка
     * @return загальна вага у грамах
     */
    Double calculateGiftWeight(Long giftId);
    
    /**
     * Сортувати цукерки подарунка за параметром
     * @param giftId ідентифікатор подарунка
     * @param sortBy критерій сортування
     * @return відсортований список цукерок
     */
    List<Sweet> sortGiftSweets(Long giftId, Gift.SortBy sortBy);
    
    /**
     * Знайти цукерки у подарунку за діапазоном вмісту цукру
     * @param giftId ідентифікатор подарунка
     * @param minSugar мінімальний відсоток цукру
     * @param maxSugar максимальний відсоток цукру
     * @return список цукерок у межах діапазону
     */
    List<Sweet> findSweetsByCalorieRange(Long giftId, Double minSugar, Double maxSugar);
    
    /**
     * Очистити всі цукерки з подарунка
     * @param giftId ідентифікатор подарунка
     * @return true якщо очищено успішно
     */
    boolean clearGiftSweets(Long giftId);
    
    /**
     * Отримати загальну кількість подарунків
     * @return кількість подарунків
     */
    long getTotalGifts();
    
    /**
     * Перевірити, чи можна додати цукерку до подарунка
     * @param giftId ідентифікатор подарунка
     * @param sweetId ідентифікатор цукерки
     * @return true якщо цукерка підходить
     */
    boolean canAddSweet(Long giftId, Long sweetId);
    
    /**
     * Валідувати дані подарунка
     * @param gift подарунок для валідації
     * @throws IllegalArgumentException якщо валідація не пройшла
     */
    void validateGift(Gift gift);
}
