package com.app.sweetgift.service.impl;

import com.app.sweetgift.model.*;
import com.app.sweetgift.repository.GiftRepository;
import com.app.sweetgift.repository.SweetRepository;
import com.app.sweetgift.service.GiftService;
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
 * Одиничні тести GiftServiceImpl
 */
@DisplayName("Одиничні тести GiftService")
public class GiftServiceTest {
    
    private GiftService giftService;
    
    @Mock
    private GiftRepository giftRepository;
    
    @Mock
    private SweetRepository sweetRepository;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        giftService = new GiftServiceImpl(giftRepository, sweetRepository);
    }
    
    @Test
    @DisplayName("Має успішно повернути всі подарунки")
    void testGetAllGifts() {
        // Підготовка
        Gift gift1 = new Gift(1L, "Gift 1", 5000.0, List.of(), null, null);
        Gift gift2 = new Gift(2L, "Gift 2", 3000.0, List.of(), null, null);
        List<Gift> gifts = List.of(gift1, gift2);
        when(giftRepository.findAll()).thenReturn(gifts);
        
        // Дія
        List<Gift> result = giftService.getAllGifts();
        
        // Перевірка
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        verify(giftRepository, times(1)).findAll();
    }
    
    @Test
    @DisplayName("Має успішно повернути подарунок за ID")
    void testGetGiftById() {
        // Підготовка
        Gift gift = new Gift(1L, "Gift 1", 5000.0, List.of(), null, null);
        when(giftRepository.findById(1L)).thenReturn(Optional.of(gift));
        
        // Дія
        Optional<Gift> result = giftService.getGiftById(1L);
        
        // Перевірка
        assertThat(result).isPresent();
        assertThat(result.get().getGiftName()).isEqualTo("Gift 1");
    }
    
    @Test
    @DisplayName("Має успішно створити подарунок")
    void testCreateGift() {
        // Підготовка
        Gift gift = new Gift(null, "New Gift", 5000.0, List.of(), null, null);
        gift.setId(1L);
        when(giftRepository.save(gift)).thenReturn(gift);
        
        // Дія
        Gift result = giftService.createGift(gift);
        
        // Перевірка
        assertThat(result).isNotNull();
        assertThat(result.getGiftName()).isEqualTo("New Gift");
        verify(giftRepository, times(1)).save(gift);
    }
    
    @Test
    @DisplayName("Має кинути виняток при створенні null подарунка")
    void testCreateNullGift() {
        // Дія та перевірка
        assertThatThrownBy(() -> giftService.createGift(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Gift cannot be null");
    }
    
    @Test
    @DisplayName("Має успішно додати цукерку до подарунка")
    void testAddSweetToGift() {
        // Підготовка
        when(giftRepository.addSweetToGift(1L, 1L)).thenReturn(true);
        when(giftRepository.findGiftWithSweets(1L)).thenReturn(
                Optional.of(new Gift(1L, "Gift", 5000.0, List.of(), null, null))
        );
        ChocolateCandy sweet = new ChocolateCandy(
                "Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", "caramel"
        );
        sweet.setId(1L);
        when(sweetRepository.findById(1L)).thenReturn(Optional.of(sweet));
        
        // Дія
        boolean result = giftService.addSweetToGift(1L, 1L);
        
        // Перевірка
        assertThat(result).isTrue();
        verify(giftRepository, times(1)).addSweetToGift(1L, 1L);
    }
    
    @Test
    @DisplayName("Має успішно видалити цукерку з подарунка")
    void testRemoveSweetFromGift() {
        // Підготовка
        when(giftRepository.removeSweetFromGift(1L, 1L)).thenReturn(true);
        
        // Дія
        boolean result = giftService.removeSweetFromGift(1L, 1L);
        
        // Перевірка
        assertThat(result).isTrue();
        verify(giftRepository, times(1)).removeSweetFromGift(1L, 1L);
    }
    
    @Test
    @DisplayName("Має розрахувувати вагу подарунка")
    void testCalculateGiftWeight() {
        // Підготовка
        ChocolateCandy sweet = new ChocolateCandy(
                "Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", "caramel"
        );
        sweet.setId(1L);
        Gift gift = new Gift(1L, "Gift", 5000.0, List.of(sweet), null, null);
        when(giftRepository.findGiftWithSweets(1L)).thenReturn(Optional.of(gift));
        
        // Дія
        Double result = giftService.calculateGiftWeight(1L);
        
        // Перевірка
        assertThat(result).isEqualTo(15.0);
    }
    
    @Test
    @DisplayName("Має сортувати цукерки подарунка за вагою")
    void testSortGiftSweets() {
        // Підготовка
        ChocolateCandy sweet1 = new ChocolateCandy(
                "Chocolate", "Nestlé", 100.0, 45.0, 530.0, 35.0, "milk", "nuts"
        );
        HardCandy sweet2 = new HardCandy(
                "Halls", "Halls", 8.0, 90.0, 390.0, "mint", 8, "round"
        );
        sweet1.setId(1L);
        sweet2.setId(2L);
        Gift gift = new Gift(1L, "Gift", 5000.0, List.of(sweet1, sweet2), null, null);
        when(giftRepository.findGiftWithSweets(1L)).thenReturn(Optional.of(gift));
        
        // Дія
        List<Sweet> result = giftService.sortGiftSweets(1L, Gift.SortBy.WEIGHT);
        
        // Перевірка
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getWeight()).isLessThan(result.get(1).getWeight());
    }
    
    @Test
    @DisplayName("Має успішно валідувати подарунок")
    void testValidateGiftSuccess() {
        // Підготовка
        Gift gift = new Gift(null, "Valid Gift", 5000.0, List.of(), null, null);
        
        // Дія та перевірка
        assertThatCode(() -> giftService.validateGift(gift))
                .doesNotThrowAnyException();
    }
    
    @Test
    @DisplayName("Має кинути виняток, якщо назва подарунка порожньо")
    void testValidateGiftEmptyName() {
        // Підготовка
        Gift gift = new Gift(null, "", 5000.0, List.of(), null, null);
        
        // Дія та перевірка
        assertThatThrownBy(() -> giftService.validateGift(gift))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Gift name cannot be null or empty");
    }
    
    @Test
    @DisplayName("Має кинути виняток, якщо максимальна вага невірна")
    void testValidateGiftInvalidMaxWeight() {
        // Підготовка
        Gift gift = new Gift(null, "Gift", -1.0, List.of(), null, null);
        
        // Дія та перевірка
        assertThatThrownBy(() -> giftService.validateGift(gift))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Max weight must be greater than 0");
    }
    
    @Test
    @DisplayName("Має повернути загальну кількість подарунків")
    void testGetTotalGifts() {
        // Підготовка
        when(giftRepository.count()).thenReturn(3L);
        
        // Дія
        long result = giftService.getTotalGifts();
        
        // Перевірка
        assertThat(result).isEqualTo(3L);
    }
    
    @Test
    @DisplayName("Має перевірити, чи цукерка поміститься в подарунку")
    void testCanAddSweet() {
        // Підготовка
        ChocolateCandy sweet = new ChocolateCandy(
                "Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", "caramel"
        );
        sweet.setId(1L);
        Gift gift = new Gift(1L, "Gift", 5000.0, List.of(), null, null);
        when(giftRepository.findGiftWithSweets(1L)).thenReturn(Optional.of(gift));
        when(sweetRepository.findById(1L)).thenReturn(Optional.of(sweet));
        
        // Дія
        boolean result = giftService.canAddSweet(1L, 1L);
        
        // Перевірка
        assertThat(result).isTrue();
    }
    
    @Test
    @DisplayName("Має очистити всі цукерки з подарунка")
    void testClearGiftSweets() {
        // Підготовка
        when(giftRepository.clearGiftSweets(1L)).thenReturn(true);
        
        // Дія
        boolean result = giftService.clearGiftSweets(1L);
        
        // Перевірка
        assertThat(result).isTrue();
        verify(giftRepository, times(1)).clearGiftSweets(1L);
    }
}
