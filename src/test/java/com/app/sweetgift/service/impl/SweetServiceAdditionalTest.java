package com.app.sweetgift.service.impl;

import com.app.sweetgift.model.*;
import com.app.sweetgift.repository.SweetRepository;
import com.app.sweetgift.service.SweetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Додаткові тести SweetServiceImpl — покривають гілки, не включені в основний набір.
 */
@DisplayName("Додаткові тести SweetService")
public class SweetServiceAdditionalTest {

    private SweetService sweetService;

    @Mock private SweetRepository sweetRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        sweetService = new SweetServiceImpl(sweetRepository);
    }

    // ─── getSweetById (id <= 0) ───────────────────────────────────────────────

    @Test
    @DisplayName("getSweetById: повертає порожнє при id=0")
    void testGetSweetByIdZero() {
        Optional<Sweet> result = sweetService.getSweetById(0L);
        assertThat(result).isEmpty();
        verify(sweetRepository, never()).findById(any());
    }

    // ─── findSweetsByCalorieRange ─────────────────────────────────────────────

    @Test
    @DisplayName("findSweetsByCalorieRange: повертає результат")
    void testFindSweetsByCalorieRange() {
        HardCandy candy = new HardCandy("Halls", "Halls", 8.0, 90.0, 390.0, "mint", 8, "round");
        when(sweetRepository.findByCalorieRange(350.0, 420.0)).thenReturn(List.of(candy));

        List<Sweet> result = sweetService.findSweetsByCalorieRange(350.0, 420.0);
        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("findSweetsByCalorieRange: повертає порожній список при null")
    void testFindSweetsByCalorieRangeNull() {
        List<Sweet> result = sweetService.findSweetsByCalorieRange(null, 500.0);
        assertThat(result).isEmpty();
        verify(sweetRepository, never()).findByCalorieRange(any(), any());
    }

    @Test
    @DisplayName("findSweetsByCalorieRange: повертає порожній список при невірному діапазоні")
    void testFindSweetsByCalorieRangeInvalid() {
        List<Sweet> result = sweetService.findSweetsByCalorieRange(600.0, 200.0);
        assertThat(result).isEmpty();
    }

    // ─── findSweetsByWeightRange ──────────────────────────────────────────────

    @Test
    @DisplayName("findSweetsByWeightRange: повертає результат")
    void testFindSweetsByWeightRange() {
        ChocolateCandy candy = new ChocolateCandy("Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", null);
        when(sweetRepository.findByWeightRange(10.0, 20.0)).thenReturn(List.of(candy));

        List<Sweet> result = sweetService.findSweetsByWeightRange(10.0, 20.0);
        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("findSweetsByWeightRange: порожньо при null")
    void testFindSweetsByWeightRangeNull() {
        List<Sweet> result = sweetService.findSweetsByWeightRange(null, 100.0);
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findSweetsByWeightRange: порожньо при невірному діапазоні")
    void testFindSweetsByWeightRangeInvalid() {
        List<Sweet> result = sweetService.findSweetsByWeightRange(100.0, 50.0);
        assertThat(result).isEmpty();
    }

    // ─── findSweetsByManufacturer ─────────────────────────────────────────────

    @Test
    @DisplayName("findSweetsByManufacturer: повертає результат")
    void testFindSweetsByManufacturer() {
        ChocolateCandy candy = new ChocolateCandy("Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", null);
        when(sweetRepository.findByManufacturer("Lindor")).thenReturn(List.of(candy));

        List<Sweet> result = sweetService.findSweetsByManufacturer("Lindor");
        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("findSweetsByManufacturer: порожньо при null")
    void testFindSweetsByManufacturerNull() {
        List<Sweet> result = sweetService.findSweetsByManufacturer(null);
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findSweetsByManufacturer: порожньо при порожньому рядку")
    void testFindSweetsByManufacturerEmpty() {
        List<Sweet> result = sweetService.findSweetsByManufacturer("");
        assertThat(result).isEmpty();
    }

    // ─── findSweetsByType (invalid) ───────────────────────────────────────────

    @Test
    @DisplayName("findSweetsByType: порожньо при null типі")
    void testFindSweetsByTypeNull() {
        List<Sweet> result = sweetService.findSweetsByType(null);
        assertThat(result).isEmpty();
        verify(sweetRepository, never()).findByCandyType(any());
    }

    @Test
    @DisplayName("findSweetsByType: порожньо при порожньому рядку (candyType.isEmpty() true branch)")
    void testFindSweetsByTypeEmpty() {
        List<Sweet> result = sweetService.findSweetsByType("");
        assertThat(result).isEmpty();
        verify(sweetRepository, never()).findByCandyType(any());
    }

    // ─── findSweetsBySugarRange (invalid) ────────────────────────────────────

    @Test
    @DisplayName("findSweetsBySugarRange: порожньо при null min")
    void testFindSweetsBySugarRangeNullMin() {
        List<Sweet> result = sweetService.findSweetsBySugarRange(null, 80.0);
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findSweetsBySugarRange: порожньо при невірному діапазоні (min > max)")
    void testFindSweetsBySugarRangeInvalid() {
        List<Sweet> result = sweetService.findSweetsBySugarRange(90.0, 30.0);
        assertThat(result).isEmpty();
    }

    // ─── updateSweet (edge cases) ─────────────────────────────────────────────

    @Test
    @DisplayName("updateSweet: кидає виняток при null ID")
    void testUpdateSweetNullId() {
        ChocolateCandy candy = new ChocolateCandy("Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", null);
        candy.setId(null);
        assertThatThrownBy(() -> sweetService.updateSweet(candy))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ID cannot be null");
    }

    @Test
    @DisplayName("updateSweet: кидає виняток якщо цукерка не знайдена")
    void testUpdateSweetNotFound() {
        ChocolateCandy candy = new ChocolateCandy("Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", null);
        candy.setId(999L);
        when(sweetRepository.exists(999L)).thenReturn(false);
        assertThatThrownBy(() -> sweetService.updateSweet(candy))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("not found");
    }

    // ─── deleteSweet (edge cases) ─────────────────────────────────────────────

    @Test
    @DisplayName("deleteSweet: повертає false при null ID")
    void testDeleteSweetNullId() {
        assertThat(sweetService.deleteSweet(null)).isFalse();
        verify(sweetRepository, never()).delete(any(Long.class));
    }

    @Test
    @DisplayName("deleteSweet: повертає false при id=0")
    void testDeleteSweetZeroId() {
        assertThat(sweetService.deleteSweet(0L)).isFalse();
    }

    // ─── validateSweet (remaining branches) ──────────────────────────────────

    @Test
    @DisplayName("validateSweet: виняток при null виробнику")
    void testValidateSweetNullManufacturer() {
        ChocolateCandy candy = new ChocolateCandy("Lindor", null, 15.0, 35.0, 560.0, 70.0, "dark", null);
        assertThatThrownBy(() -> sweetService.validateSweet(candy))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Виробник не може бути порожнім");
    }

    @Test
    @DisplayName("validateSweet: виняток при перевищенні довжини назви")
    void testValidateSweetNameTooLong() {
        String longName = "A".repeat(101);
        ChocolateCandy candy = new ChocolateCandy(longName, "Brand", 15.0, 35.0, 560.0, 70.0, "dark", null);
        assertThatThrownBy(() -> sweetService.validateSweet(candy))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("100 characters");
    }

    @Test
    @DisplayName("validateSweet: виняток при від'ємних калоріях")
    void testValidateSweetNegativeCalories() {
        ChocolateCandy candy = new ChocolateCandy("Lindor", "Lindor", 15.0, 35.0, -1.0, 70.0, "dark", null);
        assertThatThrownBy(() -> sweetService.validateSweet(candy))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Calories cannot be negative");
    }

    @Test
    @DisplayName("validateSweet: виняток при вазі понад 10000")
    void testValidateSweetWeightExceeds() {
        ChocolateCandy candy = new ChocolateCandy("Lindor", "Lindor", 99999.0, 35.0, 560.0, 70.0, "dark", null);
        assertThatThrownBy(() -> sweetService.validateSweet(candy))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Weight cannot exceed 10000 grams");
    }

    @Test
    @DisplayName("validateSweet: виняток при null значенні (sweet == null)")
    void testValidateSweetNull() {
        assertThatThrownBy(() -> sweetService.validateSweet(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Sweet cannot be null");
    }

    @Test
    @DisplayName("validateSweet: виняток при null candyType")
    void testValidateSweetNullCandyType() {
        ChocolateCandy candy = new ChocolateCandy("Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", null);
        candy.setCandyType(null); // clear the discriminator value to trigger null-candyType branch
        assertThatThrownBy(() -> sweetService.validateSweet(candy))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Тип цукерки не може бути порожнім");
    }

    // ─── Додаткові гілки compound-умов ──────────────────────────────────────

    @Test
    @DisplayName("findSweetsBySugarRange: повертає порожній список при null maxSugar")
    void testFindSweetsBySugarRangeNullMax() {
        List<Sweet> result = sweetService.findSweetsBySugarRange(10.0, null);
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findSweetsByCalorieRange: повертає порожній список при null maxCalories")
    void testFindSweetsByCalorieRangeNullMax() {
        List<Sweet> result = sweetService.findSweetsByCalorieRange(10.0, null);
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findSweetsByWeightRange: повертає порожній список при null maxWeight")
    void testFindSweetsByWeightRangeNullMax() {
        List<Sweet> result = sweetService.findSweetsByWeightRange(10.0, null);
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("updateSweet: кидає виняток при id <= 0 (гілка id<=0)")
    void testUpdateSweetIdNegative() {
        ChocolateCandy candy = new ChocolateCandy("Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", null);
        candy.setId(-1L);
        assertThatThrownBy(() -> sweetService.updateSweet(candy))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("validateSweet: виняток при порожньому імені")
    void testValidateSweetEmptyName() {
        ChocolateCandy candy = new ChocolateCandy("", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", null);
        assertThatThrownBy(() -> sweetService.validateSweet(candy))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("validateSweet: виняток при порожньому виробнику")
    void testValidateSweetEmptyManufacturer() {
        ChocolateCandy candy = new ChocolateCandy("Lindor", "", 15.0, 35.0, 560.0, 70.0, "dark", null);
        assertThatThrownBy(() -> sweetService.validateSweet(candy))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("validateSweet: виняток при null вазі")
    void testValidateSweetNullWeight() {
        ChocolateCandy candy = new ChocolateCandy("Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", null);
        candy.setWeight(null);
        assertThatThrownBy(() -> sweetService.validateSweet(candy))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("validateSweet: виняток при вмісті цукру > 100")
    void testValidateSweetSugarOver100() {
        ChocolateCandy candy = new ChocolateCandy("Lindor", "Lindor", 15.0, 110.0, 560.0, 70.0, "dark", null);
        assertThatThrownBy(() -> sweetService.validateSweet(candy))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("validateSweet: виняток при null вмісті цукру")
    void testValidateSweetNullSugar() {
        ChocolateCandy candy = new ChocolateCandy("Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", null);
        candy.setSugarContent(null);
        assertThatThrownBy(() -> sweetService.validateSweet(candy))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("validateSweet: виняток при null калоріях")
    void testValidateSweetNullCalories() {
        ChocolateCandy candy = new ChocolateCandy("Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", null);
        candy.setCalories(null);
        assertThatThrownBy(() -> sweetService.validateSweet(candy))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("validateSweet: виняток при порожньому candyType")
    void testValidateSweetEmptyCandyType() {
        ChocolateCandy candy = new ChocolateCandy("Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", null);
        candy.setCandyType("");
        assertThatThrownBy(() -> sweetService.validateSweet(candy))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("validateSweet: виняток при null імені (getName() == null, коротка оцінка)")
    void testValidateSweetNullName() {
        ChocolateCandy candy = new ChocolateCandy("Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", null);
        candy.setName(null);
        assertThatThrownBy(() -> sweetService.validateSweet(candy))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("validateSweet: виняток при вазі = 0 (не null, але <= 0, друга умова compound)")
    void testValidateSweetZeroWeight() {
        ChocolateCandy candy = new ChocolateCandy("Lindor", "Lindor", 0.0, 35.0, 560.0, 70.0, "dark", null);
        assertThatThrownBy(() -> sweetService.validateSweet(candy))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("validateSweet: виняток при від'ємному вмісті цукру (< 0, не null, друга умова compound)")
    void testValidateSweetNegativeSugarContent() {
        ChocolateCandy candy = new ChocolateCandy("Lindor", "Lindor", 15.0, -5.0, 560.0, 70.0, "dark", null);
        assertThatThrownBy(() -> sweetService.validateSweet(candy))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
