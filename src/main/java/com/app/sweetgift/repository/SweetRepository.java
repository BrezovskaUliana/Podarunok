package com.app.sweetgift.repository;

import com.app.sweetgift.model.Sweet;
import java.util.List;
import java.util.Optional;

/**
 * Інтерфейс репозиторію для сутностей Sweet - CRUD операції
 */
public interface SweetRepository {
    
    /**
     * Знайти всі цукерки
     * @return список всіх цукерок
     */
    List<Sweet> findAll();
    
    /**
     * Знайти цукерку за ID
     * @param id ідентифікатор цукерки
     * @return Optional з цукеркою, якщо знайдено
     */
    Optional<Sweet> findById(Long id);
    
    /**
     * Знайти цукерки за типом
     * @param candyType тип цукерки
     * @return список цукерок заданого типу
     */
    List<Sweet> findByCandyType(String candyType);
    
    /**
     * Знайти цукерки за діапазоном вмісту цукру
     * @param minSugar мінімальний відсоток цукру
     * @param maxSugar максимальний відсоток цукру
     * @return список цукерок у межах діапазону
     */
    List<Sweet> findBySugarContentRange(Double minSugar, Double maxSugar);
    
    /**
     * Знайти цукерки за діапазоном калорійності
     * @param minCalories мінімальна калорійність
     * @param maxCalories максимальна калорійність
     * @return список цукерок у межах діапазону
     */
    List<Sweet> findByCalorieRange(Double minCalories, Double maxCalories);
    
    /**
     * Знайти цукерки за діапазоном ваги
     * @param minWeight мінімальна вага
     * @param maxWeight максимальна вага
     * @return список цукерок у межах діапазону
     */
    List<Sweet> findByWeightRange(Double minWeight, Double maxWeight);
    
    /**
     * Знайти цукерку за назвою
     * @param name назва цукерки
     * @return Optional з цукеркою, якщо знайдено
     */
    Optional<Sweet> findByName(String name);
    
    /**
     * Знайти цукерки за виробником
     * @param manufacturer назва виробника
     * @return список цукерок даного виробника
     */
    List<Sweet> findByManufacturer(String manufacturer);
    
    /**
     * Зберегти нову цукерку
     * @param sweet цукерка для збереження
     * @return збережена цукерка з згенерованим ID
     */
    Sweet save(Sweet sweet);
    
    /**
     * Оновити існуючу цукерку
     * @param sweet цукерка для оновлення
     * @return оновлена цукерка
     */
    Sweet update(Sweet sweet);
    
    /**
     * Видалити цукерку за ID
     * @param id ідентифікатор цукерки
     * @return true якщо видалено успішно
     */
    boolean delete(Long id);
    
    /**
     * Видалити цукерку за об'єктом
     * @param sweet цукерка для видалення
     * @return true якщо видалено успішно
     */
    boolean delete(Sweet sweet);
    
    /**
     * Підрахувати всі цукерки
     * @return загальна кількість цукерок
     */
    long count();
    
    /**
     * Перевірити, чи існує цукерка
     * @param id ідентифікатор цукерки
     * @return true якщо існує
     */
    boolean exists(Long id);
}
