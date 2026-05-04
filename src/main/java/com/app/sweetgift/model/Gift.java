package com.app.sweetgift.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Клас Подарунок - представляє набір солодощів, зібраних у подарунковий пакет.
 */
@Entity
@Table(name = "gift")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Gift implements Serializable {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "gift_name", nullable = false, length = 100)
    private String giftName;
    
    @Column(name = "max_weight", nullable = false)
    private Double maxWeight; // максимально допустима вага у грамах
    
    @OneToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "gift_sweets",
        joinColumns = @JoinColumn(name = "gift_id"),
        inverseJoinColumns = @JoinColumn(name = "sweet_id")
    )
    private List<Sweet> sweets = new ArrayList<>();
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    /**
     * Додати цукерку до подарунку, якщо вона не перевищує максимальну вагу
     * @param sweet цукерка для додавання
     * @return true якщо додано успішно, false якщо перевищує максимальну вагу
     */
    public boolean addSweet(Sweet sweet) {
        if (sweet == null) {
            throw new IllegalArgumentException("Sweet cannot be null");
        }
        
        Double newTotalWeight = calculateTotalWeight() + sweet.getWeight();
        if (newTotalWeight <= maxWeight) {
            sweets.add(sweet);
            updatedAt = LocalDateTime.now();
            return true;
        }
        return false;
    }
    
    /**
     * Видалити цукерку з подарунку
     * @param sweet цукерка для видалення
     * @return true якщо видалено, false якщо не знайдено
     */
    public boolean removeSweet(Sweet sweet) {
        if (sweets.remove(sweet)) {
            updatedAt = LocalDateTime.now();
            return true;
        }
        return false;
    }
    
    /**
     * Видалити цукерку за індексом
     */
    public void removeSweetAt(int index) {
        if (index >= 0 && index < sweets.size()) {
            sweets.remove(index);
            updatedAt = LocalDateTime.now();
        }
    }
    
    /**
     * Розрахувати загальну вагу всіх солодощів у подарунку
     * @return загальна вага у грамах
     */
    public Double calculateTotalWeight() {
        return sweets.stream()
                .mapToDouble(Sweet::getWeight)
                .sum();
    }
    
    /**
     * Розрахувати середню калорійність на 100г для всіх солодощів
     * @return середня калорійність
     */
    public Double calculateAverageCalories() {
        if (sweets.isEmpty()) {
            return 0.0;
        }
        return sweets.stream()
                .mapToDouble(Sweet::getCalories)
                .average()
                .orElse(0.0);
    }
    
    /**
     * Розрахувати середній вміст цукру для всіх солодощів
     * @return середній відсоток цукру
     */
    public Double getAverageSugarContent() {
        if (sweets.isEmpty()) {
            return 0.0;
        }
        return sweets.stream()
                .mapToDouble(Sweet::getSugarContent)
                .average()
                .orElse(0.0);
    }
    
    /**
     * Розрахувати загальну калорійність всіх солодощів у подарунку
     * @return загальна калорійність
     */
    public Double calculateTotalCalories() {
        return sweets.stream()
                .mapToDouble(Sweet::calculateTotalCalories)
                .sum();
    }
    
    /**
     * Сортувати солодощі за заданим параметром
     * @param sortBy критерій сортування
     * @return відсортований список
     */
    public List<Sweet> sortSweetsByParameter(SortBy sortBy) {
        List<Sweet> sorted = new ArrayList<>(sweets);
        
        switch (sortBy) {
            case WEIGHT:
                sorted.sort(Comparator.comparingDouble(Sweet::getWeight));
                break;
            case SUGAR_CONTENT:
                sorted.sort(Comparator.comparingDouble(Sweet::getSugarContent));
                break;
            case CALORIES:
                sorted.sort(Comparator.comparingDouble(Sweet::getCalories));
                break;
            case NAME:
                sorted.sort(Comparator.comparing(Sweet::getName));
                break;
            case TOTAL_CALORIES:
                sorted.sort(Comparator.comparingDouble(Sweet::calculateTotalCalories));
                break;
        }
        
        return sorted;
    }
    
    /**
     * Знайти солодощі за діапазоном вмісту цукру
     * @param minSugar мінімальний відсоток цукру
     * @param maxSugar максимальний відсоток цукру
     * @return список солодощів у межах діапазону
     */
    public List<Sweet> findSweetsBySugarRange(Double minSugar, Double maxSugar) {
        if (minSugar == null || maxSugar == null) {
            throw new IllegalArgumentException("Sugar range values cannot be null");
        }
        if (minSugar > maxSugar) {
            throw new IllegalArgumentException("Min sugar cannot be greater than max sugar");
        }
        
        return sweets.stream()
                .filter(s -> s.getSugarContent() >= minSugar && s.getSugarContent() <= maxSugar)
                .collect(Collectors.toList());
    }
    
    /**
     * Знайти солодощі за діапазоном калорійності
     * @param minCalories мінімальна калорійність на 100г
     * @param maxCalories максимальна калорійність на 100г
     * @return список солодощів у межах діапазону
     */
    public List<Sweet> findSweetsByCalorieRange(Double minCalories, Double maxCalories) {
        if (minCalories == null || maxCalories == null) {
            throw new IllegalArgumentException("Calorie range values cannot be null");
        }
        if (minCalories > maxCalories) {
            throw new IllegalArgumentException("Min calories cannot be greater than max calories");
        }
        
        return sweets.stream()
                .filter(s -> s.getCalories() >= minCalories && s.getCalories() <= maxCalories)
                .collect(Collectors.toList());
    }
    
    /**
     * Знайти цукерки за діапазоном ваги
     * @param minWeight мінімальна вага у грамах
     * @param maxWeight максимальна вага у грамах
     * @return список цукерок у межах діапазону
     */
    public List<Sweet> findSweetsByWeightRange(Double minWeight, Double maxWeight) {
        if (minWeight == null || maxWeight == null) {
            throw new IllegalArgumentException("Weight range values cannot be null");
        }
        if (minWeight > maxWeight) {
            throw new IllegalArgumentException("Min weight cannot be greater than max weight");
        }
        
        return sweets.stream()
                .filter(s -> s.getWeight() >= minWeight && s.getWeight() <= maxWeight)
                .collect(Collectors.toList());
    }
    
    /**
     * Отримати цукерки за типом
     * @param candyType тип цукерки
     * @return список цукерок заданого типу
     */
    public List<Sweet> getSweetsByType(String candyType) {
        if (candyType == null || candyType.isEmpty()) {
            throw new IllegalArgumentException("Candy type cannot be null or empty");
        }
        
        return sweets.stream()
                .filter(s -> s.getCandyType().equalsIgnoreCase(candyType))
                .collect(Collectors.toList());
    }
    
    /**
     * Отримати кількість цукерок у подарунку
     * @return кількість цукерок
     */
    public int getSweetCount() {
        return sweets.size();
    }
    
    /**
     * Перевірити, чи подарунок порожній
     * @return true якщо цукерок немає, false інакше
     */
    public boolean isEmpty() {
        return sweets.isEmpty();
    }
    
    /**
     * Перевірити, чи подарунок може вмістити більше ваги
     * @param additionalWeight вага для перевірки
     * @return true якщо поміщується, false інакше
     */
    public boolean canAccommodate(Double additionalWeight) {
        return calculateTotalWeight() + additionalWeight <= maxWeight;
    }
    
    /**
     * Отримати залишкову ємність
     * @return залишкова ємність у грамах
     */
    public Double getRemainingCapacity() {
        return maxWeight - calculateTotalWeight();
    }
    
    /**
     * Очистити всі цукерки з подарунка
     */
    public void clearSweets() {
        sweets.clear();
        updatedAt = LocalDateTime.now();
    }
    
    @Override
    public String toString() {
        return String.format("Gift{name='%s', weight=%.0f/%.0fg, sweets=%d, avg_sugar=%.1f%%}",
                giftName, calculateTotalWeight(), maxWeight, getSweetCount(), getAverageSugarContent());
    }
    
    /**
     * Енумерація параметрів сортування
     */
    public enum SortBy {
        WEIGHT,
        SUGAR_CONTENT,
        CALORIES,
        NAME,
        TOTAL_CALORIES
    }
}
