package com.app.sweetgift.service.impl;

import com.app.sweetgift.model.*;
import com.app.sweetgift.repository.SweetRepository;
import com.app.sweetgift.service.SweetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Одиничні тести SweetServiceImpl
 */
@DisplayName("Одиничні тести SweetService")
public class SweetServiceTest {
    
    private SweetService sweetService;
    
    @Mock
    private SweetRepository sweetRepository;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        sweetService = new SweetServiceImpl(sweetRepository);
    }
    
    @Test
    @DisplayName("Має успішно повернути всі цукерки")
    void testGetAllSweets() {
        // Підготовка
        ChocolateCandy chocolate = new ChocolateCandy(
                "Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", "caramel"
        );
        HardCandy hardCandy = new HardCandy(
                "Halls", "Halls", 8.0, 90.0, 390.0, "mint", 8, "round"
        );
        List<Sweet> sweets = List.of(chocolate, hardCandy);
        when(sweetRepository.findAll()).thenReturn(sweets);
        
        // Дія
        List<Sweet> result = sweetService.getAllSweets();
        
        // Перевірка
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).contains(chocolate, hardCandy);
        verify(sweetRepository, times(1)).findAll();
    }
    
    @Test
    @DisplayName("Має успішно повернути цукерку за ID")
    void testGetSweetById() {
        // Підготовка
        Long sweetId = 1L;
        ChocolateCandy chocolate = new ChocolateCandy(
                "Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", "caramel"
        );
        chocolate.setId(sweetId);
        when(sweetRepository.findById(sweetId)).thenReturn(Optional.of(chocolate));
        
        // Дія
        Optional<Sweet> result = sweetService.getSweetById(sweetId);
        
        // Перевірка
        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(sweetId);
        verify(sweetRepository, times(1)).findById(sweetId);
    }
    
    @Test
    @DisplayName("Має повернути порожньо, якщо ID цукерки не знайдено")
    void testGetSweetByIdNotFound() {
        // Підготовка
        when(sweetRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Дія
        Optional<Sweet> result = sweetService.getSweetById(999L);
        
        // Перевірка
        assertThat(result).isEmpty();
    }
    
    @Test
    @DisplayName("Має повернути порожньо, якщо ID цукерки дорівнює null")
    void testGetSweetByIdNull() {
        // Дія
        Optional<Sweet> result = sweetService.getSweetById(null);
        
        // Перевірка
        assertThat(result).isEmpty();
        verify(sweetRepository, never()).findById(any());
    }
    
    @Test
    @DisplayName("Має успішно створити цукерку")
    void testCreateSweet() {
        // Підготовка
        ChocolateCandy chocolate = new ChocolateCandy(
                "Alpen Gold", "Nestlé", 100.0, 45.0, 530.0, 35.0, "milk", "nuts"
        );
        chocolate.setId(1L);
        when(sweetRepository.save(chocolate)).thenReturn(chocolate);
        
        // Дія
        Sweet result = sweetService.createSweet(chocolate);
        
        // Перевірка
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Alpen Gold");
        verify(sweetRepository, times(1)).save(chocolate);
    }
    
    @Test
    @DisplayName("Має кинути виняток при створенні null-цукерки")
    void testCreateNullSweet() {
        // Дія та перевірка
        assertThatThrownBy(() -> sweetService.createSweet(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Sweet cannot be null");
    }
    
    @Test
    @DisplayName("Має успішно оновити цукерку")
    void testUpdateSweet() {
        // Підготовка
        ChocolateCandy chocolate = new ChocolateCandy(
                "Updated Chocolate", "Nestlé", 100.0, 45.0, 530.0, 35.0, "milk", "nuts"
        );
        chocolate.setId(1L);
        when(sweetRepository.exists(1L)).thenReturn(true);
        when(sweetRepository.update(chocolate)).thenReturn(chocolate);
        
        // Дія
        Sweet result = sweetService.updateSweet(chocolate);
        
        // Перевірка
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Updated Chocolate");
        verify(sweetRepository, times(1)).exists(1L);
        verify(sweetRepository, times(1)).update(chocolate);
    }
    
    @Test
    @DisplayName("Має успішно видалити цукерку")
    void testDeleteSweet() {
        // Підготовка
        when(sweetRepository.delete(1L)).thenReturn(true);
        
        // Дія
        boolean result = sweetService.deleteSweet(1L);
        
        // Перевірка
        assertThat(result).isTrue();
        verify(sweetRepository, times(1)).delete(1L);
    }
    
    @Test
    @DisplayName("Має знаходити цукерки за типом")
    void testFindSweetsByType() {
        // Підготовка
        ChocolateCandy chocolate = new ChocolateCandy(
                "Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", "caramel"
        );
        List<Sweet> sweets = List.of(chocolate);
        when(sweetRepository.findByCandyType("CHOCOLATE")).thenReturn(sweets);
        
        // Дія
        List<Sweet> result = sweetService.findSweetsByType("CHOCOLATE");
        
        // Перевірка
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCandyType()).isEqualTo("CHOCOLATE");
    }
    
    @Test
    @DisplayName("Має знаходити цукерки за діапазоном цукру")
    void testFindSweetsBySugarRange() {
        // Підготовка
        ChocolateCandy chocolate = new ChocolateCandy(
                "Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", "caramel"
        );
        List<Sweet> sweets = List.of(chocolate);
        when(sweetRepository.findBySugarContentRange(30.0, 40.0)).thenReturn(sweets);
        
        // Дія
        List<Sweet> result = sweetService.findSweetsBySugarRange(30.0, 40.0);
        
        // Перевірка
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getSugarContent()).isBetween(30.0, 40.0);
    }
    
    @Test
    @DisplayName("Має успішно валідувати цукерку")
    void testValidateSweetSuccess() {
        // Підготовка
        ChocolateCandy chocolate = new ChocolateCandy(
                "Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", "caramel"
        );
        
        // Дія та перевірка
        assertThatCode(() -> sweetService.validateSweet(chocolate))
                .doesNotThrowAnyException();
    }
    
    @Test
    @DisplayName("Має кинути виняток, якщо назва цукерки порожньо")
    void testValidateSweetEmptyName() {
        // Підготовка
        ChocolateCandy chocolate = new ChocolateCandy(
                "", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", "caramel"
        );
        
        // Дія та перевірка
        assertThatThrownBy(() -> sweetService.validateSweet(chocolate))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Sweet name cannot be null or empty");
    }
    
    @Test
    @DisplayName("Має кинути виняток, якщо вага невірна")
    void testValidateSweetInvalidWeight() {
        // Підготовка
        ChocolateCandy chocolate = new ChocolateCandy(
                "Lindor", "Lindor", -1.0, 35.0, 560.0, 70.0, "dark", "caramel"
        );
        
        // Дія та перевірка
        assertThatThrownBy(() -> sweetService.validateSweet(chocolate))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Weight must be greater than 0");
    }
    
    @Test
    @DisplayName("Має кинути виняток, якщо вміст цукру невірний")
    void testValidateSweetInvalidSugar() {
        // Підготовка
        ChocolateCandy chocolate = new ChocolateCandy(
                "Lindor", "Lindor", 15.0, 150.0, 560.0, 70.0, "dark", "caramel"
        );
        
        // Дія та перевірка
        assertThatThrownBy(() -> sweetService.validateSweet(chocolate))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Sugar content must be between 0 and 100 percent");
    }
    
    @Test
    @DisplayName("Має повернути загальну кількість цукерок")
    void testGetTotalSweets() {
        // Підготовка
        when(sweetRepository.count()).thenReturn(5L);
        
        // Дія
        long result = sweetService.getTotalSweets();
        
        // Перевірка
        assertThat(result).isEqualTo(5L);
        verify(sweetRepository, times(1)).count();
    }
}
