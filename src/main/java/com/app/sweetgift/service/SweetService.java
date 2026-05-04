package com.app.sweetgift.service;

import com.app.sweetgift.model.Sweet;
import java.util.List;
import java.util.Optional;

/**
 * Інтерфейс сервісу для бізнес-логіки солодощів
 */
public interface SweetService {
    
    /**
     * Отримати всі солодощі
     * @return список всіх солодощів
     */
    List<Sweet> getAllSweets();
    
    /**
     * Отримати цукерку за ID
     * @param id ідентифікатор цукерки
     * @return Optional з цукеркою, якщо знайдено
     */
    Optional<Sweet> getSweetById(Long id);
    
    /**
     * Створити нову цукерку
     * @param sweet цукерка для створення
     * @return створена цукерка з присвоєним ID
     */
    Sweet createSweet(Sweet sweet);
    
    /**
     * Оновити існуючу цукерку
     * @param sweet цукерка для оновлення
     * @return оновлена цукерка
     */
    Sweet updateSweet(Sweet sweet);
    
    /**
     * Видалити цукерку
     * @param id ідентифікатор цукерки
     * @return true якщо видалено успішно
     */
    boolean deleteSweet(Long id);
    
    /**
     * Знайти солодощі за типом
     * @param candyType тип цукерки
     * @return список солодощів заданого типу
     */
    List<Sweet> findSweetsByType(String candyType);
    
    /**
     * Знайти солодощі за діапазоном вмісту цукру
     * @param minSugar мінімальний відсоток цукру
     * @param maxSugar максимальний відсоток цукру
     * @return список солодощів у межах діапазону
     */
    List<Sweet> findSweetsBySugarRange(Double minSugar, Double maxSugar);
    
    /**
     * Знайти солодощі за діапазоном калорійності
     * @param minCalories мінімальна калорійність
     * @param maxCalories максимальна калорійність
     * @return список солодощів у межах діапазону
     */
    List<Sweet> findSweetsByCalorieRange(Double minCalories, Double maxCalories);
    
    /**
     * Знайти солодощі за діапазоном ваги
     * @param minWeight мінімальна вага
     * @param maxWeight максимальна вага
     * @return список солодощів у межах діапазону
     */
    List<Sweet> findSweetsByWeightRange(Double minWeight, Double maxWeight);
    
    /**
     * Знайти солодощі за виробником
     * @param manufacturer назва виробника
     * @return список солодощів даного виробника
     */
    List<Sweet> findSweetsByManufacturer(String manufacturer);
    
    /**
     * Отримати загальну кількість солодощів
     * @return кількість солодощів
     */
    long getTotalSweets();
    
    /**
     * Валідувати дані цукерки
     * @param sweet цукерка для валідації
     * @throws IllegalArgumentException якщо валідація не пройшла
     */
    void validateSweet(Sweet sweet);
}
