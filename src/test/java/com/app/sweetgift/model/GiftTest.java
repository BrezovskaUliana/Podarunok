package com.app.sweetgift.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Одиничні тести класу Gift
 */
@DisplayName("Одиничні тести моделі Gift")
public class GiftTest {
    
    private Gift gift;
    private ChocolateCandy chocolate;
    private HardCandy hardCandy;
    
    @BeforeEach
    void setUp() {
        gift = new Gift(1L, "New Year Gift", 5000.0, new java.util.ArrayList<>(), null, null);
        
        chocolate = new ChocolateCandy(
                "Lindor", "Lindor", 100.0, 35.0, 560.0, 70.0, "dark", "caramel"
        );
        chocolate.setId(1L);
        
        hardCandy = new HardCandy(
                "Halls", "Halls", 50.0, 90.0, 390.0, "mint", 8, "round"
        );
        hardCandy.setId(2L);
    }
    
    @Test
    @DisplayName("Має успішно додати цукерку до подарунка")
    void testAddSweet() {
        // Дія
        boolean result = gift.addSweet(chocolate);
        
        // Перевірка
        assertThat(result).isTrue();
        assertThat(gift.getSweetCount()).isEqualTo(1);
        assertThat(gift.getSweets()).contains(chocolate);
    }
    
    @Test
    @DisplayName("Не має додавати цукерку, якщо перевищується максимальна вага")
    void testAddSweetExceedsWeight() {
        // Підготовка
        gift.setMaxWeight(50.0); // менше ваги шоколадної цукерки
        
        // Дія
        boolean result = gift.addSweet(chocolate);
        
        // Перевірка
        assertThat(result).isFalse();
        assertThat(gift.getSweetCount()).isEqualTo(0);
    }
    
    @Test
    @DisplayName("Має додати кілька цукерок")
    void testAddMultipleSweets() {
        // Дія
        boolean result1 = gift.addSweet(chocolate);
        boolean result2 = gift.addSweet(hardCandy);
        
        // Перевірка
        assertThat(result1).isTrue();
        assertThat(result2).isTrue();
        assertThat(gift.getSweetCount()).isEqualTo(2);
    }
    
    @Test
    @DisplayName("Має успішно видалити цукерку")
    void testRemoveSweet() {
        // Підготовка
        gift.addSweet(chocolate);
        
        // Дія
        boolean result = gift.removeSweet(chocolate);
        
        // Перевірка
        assertThat(result).isTrue();
        assertThat(gift.getSweetCount()).isEqualTo(0);
    }
    
    @Test
    @DisplayName("Має кинути виняток при додаванні null-цукерки")
    void testAddNullSweet() {
        // Дія та перевірка
        assertThatThrownBy(() -> gift.addSweet(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Sweet cannot be null");
    }
    
    @Test
    @DisplayName("Має правильно розрахувати загальну вагу")
    void testCalculateTotalWeight() {
        // Підготовка
        gift.addSweet(chocolate);
        gift.addSweet(hardCandy);
        
        // Дія
        Double totalWeight = gift.calculateTotalWeight();
        
        // Перевірка
        assertThat(totalWeight).isEqualTo(150.0);
    }
    
    @Test
    @DisplayName("Має розрахувувати середню калорійність")
    void testCalculateAverageCalories() {
        // Підготовка
        gift.addSweet(chocolate);
        gift.addSweet(hardCandy);
        
        // Дія
        Double avgCalories = gift.calculateAverageCalories();
        
        // Перевірка
        assertThat(avgCalories).isEqualTo(475.0); // (560 + 390) / 2
    }
    
    @Test
    @DisplayName("Має розрахувувати загальну калорійність")
    void testCalculateTotalCalories() {
        // Підготовка
        gift.addSweet(chocolate);
        gift.addSweet(hardCandy);
        
        // Дія
        Double totalCalories = gift.calculateTotalCalories();
        
        // Перевірка
        // шоколад: 560 * 100 / 100 = 560
        // льодяник: 390 * 50 / 100 = 195
        assertThat(totalCalories).isEqualTo(755.0);
    }
    
    @Test
    @DisplayName("Має сортувати цукерки за вагою")
    void testSortByWeight() {
        // Підготовка
        gift.addSweet(hardCandy);
        gift.addSweet(chocolate);
        
        // Дія
        List<Sweet> sorted = gift.sortSweetsByParameter(Gift.SortBy.WEIGHT);
        
        // Перевірка
        assertThat(sorted).hasSize(2);
        assertThat(sorted.get(0).getWeight()).isLessThan(sorted.get(1).getWeight());
    }
    
    @Test
    @DisplayName("Має сортувати цукерки за вмістом цукру")
    void testSortBySugar() {
        // Підготовка
        gift.addSweet(chocolate); // 35%
        gift.addSweet(hardCandy); // 90%
        
        // Дія
        List<Sweet> sorted = gift.sortSweetsByParameter(Gift.SortBy.SUGAR_CONTENT);
        
        // Перевірка
        assertThat(sorted).hasSize(2);
        assertThat(sorted.get(0).getSugarContent()).isLessThan(sorted.get(1).getSugarContent());
    }
    
    @Test
    @DisplayName("Має сортувати цукерки за назвою")
    void testSortByName() {
        // Підготовка
        gift.addSweet(chocolate);
        gift.addSweet(hardCandy);
        
        // Дія
        List<Sweet> sorted = gift.sortSweetsByParameter(Gift.SortBy.NAME);
        
        // Перевірка
        assertThat(sorted).hasSize(2);
        assertThat(sorted.get(0).getName()).isLessThan(sorted.get(1).getName());
    }
    
    @Test
    @DisplayName("Має знаходити цукерки за діапазоном цукру")
    void testFindBySugarRange() {
        // Підготовка
        gift.addSweet(chocolate); // 35%
        gift.addSweet(hardCandy); // 90%
        
        // Дія
        List<Sweet> result = gift.findSweetsBySugarRange(30.0, 50.0);
        
        // Перевірка
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(chocolate);
    }
    
    @Test
    @DisplayName("Має кинути виняток при невірному діапазоні цукру")
    void testFindBySugarRangeInvalid() {
        // Дія та перевірка
        assertThatThrownBy(() -> gift.findSweetsBySugarRange(100.0, 50.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Min sugar cannot be greater than max sugar");
    }
    
    @Test
    @DisplayName("Має знаходити цукерки за діапазоном калорійності")
    void testFindByCalorieRange() {
        // Підготовка
        gift.addSweet(chocolate); // 560 ккал
        gift.addSweet(hardCandy); // 390 ккал
        
        // Дія
        List<Sweet> result = gift.findSweetsByCalorieRange(350.0, 400.0);
        
        // Перевірка
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(hardCandy);
    }
    
    @Test
    @DisplayName("Має отримати середній вміст цукру")
    void testGetAverageSugarContent() {
        // Підготовка
        gift.addSweet(chocolate); // 35%
        gift.addSweet(hardCandy); // 90%
        
        // Дія
        Double avg = gift.getAverageSugarContent();
        
        // Перевірка
        assertThat(avg).isEqualTo(62.5); // (35 + 90) / 2
    }
    
    @Test
    @DisplayName("Має повернути залишкову ємність")
    void testGetRemainingCapacity() {
        // Підготовка
        gift.addSweet(chocolate); // 100г
        
        // Дія
        Double remaining = gift.getRemainingCapacity();
        
        // Перевірка
        assertThat(remaining).isEqualTo(4900.0); // 5000 - 100
    }
    
    @Test
    @DisplayName("Має перевірити, чи подарунок може вмістити цукерку")
    void testCanAccommodate() {
        // Підготовка
        gift.addSweet(chocolate); // 100г з 5000г
        
        // Дія
        boolean result = gift.canAccommodate(100.0);
        
        // Перевірка
        assertThat(result).isTrue();
    }
    
    @Test
    @DisplayName("Має повернути false, якщо цукерка перевищує ємність")
    void testCannotAccommodate() {
        // Підготовка
        gift.addSweet(chocolate); // 100г
        gift.setMaxWeight(150.0); // залишається лише 50г
        
        // Дія
        boolean result = gift.canAccommodate(100.0);
        
        // Перевірка
        assertThat(result).isFalse();
    }
    
    @Test
    @DisplayName("Має очистити всі цукерки")
    void testClearSweets() {
        // Підготовка
        gift.addSweet(chocolate);
        gift.addSweet(hardCandy);
        
        // Дія
        gift.clearSweets();
        
        // Перевірка
        assertThat(gift.isEmpty()).isTrue();
        assertThat(gift.getSweetCount()).isEqualTo(0);
    }
    
    @Test
    @DisplayName("Має перевіряти, чи подарунок порожній")
    void testIsEmpty() {
        // Перевірка
        assertThat(gift.isEmpty()).isTrue();
        
        // Додамо цукерку
        gift.addSweet(chocolate);
        
        // Перевірка
        assertThat(gift.isEmpty()).isFalse();
    }
    
    @Test
    @DisplayName("Має отримати цукерки за типом")
    void testGetSweetsByType() {
        // Підготовка
        gift.addSweet(chocolate); // CHOCOLATE
        gift.addSweet(hardCandy); // HARD_CANDY

        // Дія
        List<Sweet> result = gift.getSweetsByType("CHOCOLATE");

        // Перевірка
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(chocolate);
    }

    // ─── findSweetsByCalorieRange – гілка null ───────────────────────────────

    @Test
    @DisplayName("findSweetsByCalorieRange – кидає виняток при null minCalories")
    void testFindByCalorieRangeNullMin() {
        assertThatThrownBy(() -> gift.findSweetsByCalorieRange(null, 600.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("null");
    }

    @Test
    @DisplayName("findSweetsByCalorieRange – кидає виняток при null maxCalories")
    void testFindByCalorieRangeNullMax() {
        assertThatThrownBy(() -> gift.findSweetsByCalorieRange(300.0, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("null");
    }

    @Test
    @DisplayName("findSweetsByCalorieRange – кидає виняток коли min > max")
    void testFindByCalorieRangeMinGtMax() {
        assertThatThrownBy(() -> gift.findSweetsByCalorieRange(600.0, 300.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Min calories");
    }

    // ─── findSweetsByWeightRange – всі гілки ─────────────────────────────────

    @Test
    @DisplayName("findSweetsByWeightRange – кидає виняток при null minWeight")
    void testFindByWeightRangeNullMin() {
        assertThatThrownBy(() -> gift.findSweetsByWeightRange(null, 200.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("null");
    }

    @Test
    @DisplayName("findSweetsByWeightRange – кидає виняток при null maxWeight")
    void testFindByWeightRangeNullMax() {
        assertThatThrownBy(() -> gift.findSweetsByWeightRange(50.0, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("null");
    }

    @Test
    @DisplayName("findSweetsByWeightRange – кидає виняток коли min > max")
    void testFindByWeightRangeMinGtMax() {
        assertThatThrownBy(() -> gift.findSweetsByWeightRange(200.0, 50.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Min weight");
    }

    @Test
    @DisplayName("findSweetsByWeightRange – успішний пошук цукерок в діапазоні ваги")
    void testFindByWeightRangeSuccess() {
        gift.addSweet(chocolate); // 100г
        gift.addSweet(hardCandy); // 50г

        List<Sweet> result = gift.findSweetsByWeightRange(40.0, 60.0);

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(hardCandy);
    }

    // ─── додаткові гілки сортування ──────────────────────────────────────────

    @Test
    @DisplayName("sortSweetsByParameter – CALORIES сортує за калорійністю")
    void testSortByCalories() {
        gift.addSweet(hardCandy);   // 390 ккал
        gift.addSweet(chocolate);   // 560 ккал
        List<Sweet> sorted = gift.sortSweetsByParameter(Gift.SortBy.CALORIES);
        assertThat(sorted.get(0).getCalories()).isLessThan(sorted.get(1).getCalories());
    }

    @Test
    @DisplayName("sortSweetsByParameter – TOTAL_CALORIES сортує за загальними калоріями")
    void testSortByTotalCalories() {
        gift.addSweet(hardCandy);
        gift.addSweet(chocolate);
        List<Sweet> sorted = gift.sortSweetsByParameter(Gift.SortBy.TOTAL_CALORIES);
        assertThat(sorted).hasSize(2);
    }

    // ─── фільтр A=false (значення нижче мінімуму) ────────────────────────────

    @Test
    @DisplayName("findSweetsBySugarRange – цукерка з цукром нижче мінімуму не повертається")
    void testFindBySugarRangeExcludesLow() {
        Sweet lowSugar = new ChocolateCandy("LowS", "B", 10.0, 5.0, 400.0, 60.0, "dark", null);
        gift.addSweet(lowSugar);
        gift.addSweet(chocolate); // 35%
        List<Sweet> result = gift.findSweetsBySugarRange(20.0, 50.0);
        assertThat(result).doesNotContain(lowSugar);
    }

    @Test
    @DisplayName("findSweetsByCalorieRange – цукерка з калоріями нижче мінімуму не повертається")
    void testFindByCalorieRangeExcludesLow() {
        Sweet lowCal = new ChocolateCandy("LowC", "B", 10.0, 30.0, 100.0, 60.0, "dark", null);
        gift.addSweet(lowCal);
        gift.addSweet(hardCandy); // 390 ккал
        List<Sweet> result = gift.findSweetsByCalorieRange(300.0, 450.0);
        assertThat(result).doesNotContain(lowCal);
    }

    @Test
    @DisplayName("findSweetsByWeightRange – цукерка з вагою нижче мінімуму не повертається")
    void testFindByWeightRangeExcludesLow() {
        Sweet light = new ChocolateCandy("Light", "B", 5.0, 30.0, 400.0, 60.0, "dark", null);
        gift.addSweet(light);
        gift.addSweet(hardCandy); // 50г
        List<Sweet> result = gift.findSweetsByWeightRange(40.0, 200.0);
        assertThat(result).doesNotContain(light);
    }

    @Test
    @DisplayName("findSweetsBySugarRange – null maxSugar кидає виняток (гілка B=true)")
    void testFindBySugarRangeNullMax() {
        assertThatThrownBy(() -> gift.findSweetsBySugarRange(10.0, null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
