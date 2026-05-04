package com.app.sweetgift.service.impl;

import com.app.sweetgift.model.*;
import com.app.sweetgift.repository.GiftRepository;
import com.app.sweetgift.repository.SweetRepository;
import com.app.sweetgift.service.GiftService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Додаткові тести GiftServiceImpl — покривають гілки, не включені в основний набір.
 */
@DisplayName("Додаткові тести GiftService")
public class GiftServiceAdditionalTest {

    private GiftService giftService;

    @Mock private GiftRepository giftRepository;
    @Mock private SweetRepository sweetRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        giftService = new GiftServiceImpl(giftRepository, sweetRepository);
    }

    // ─── updateGift ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("updateGift: кидає виняток при null ID")
    void testUpdateGiftNullId() {
        Gift gift = new Gift(null, "Gift", 5000.0, new ArrayList<>(), null, null);
        assertThatThrownBy(() -> giftService.updateGift(gift))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Gift ID cannot be null or zero for update");
    }

    @Test
    @DisplayName("updateGift: кидає виняток, якщо подарунок не знайдено")
    void testUpdateGiftNotFound() {
        Gift gift = new Gift(99L, "Ghost Gift", 5000.0, new ArrayList<>(), null, null);
        when(giftRepository.exists(99L)).thenReturn(false);
        assertThatThrownBy(() -> giftService.updateGift(gift))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("not found");
    }

    @Test
    @DisplayName("updateGift: успішне оновлення")
    void testUpdateGiftSuccess() {
        Gift gift = new Gift(1L, "Updated Gift", 4000.0, new ArrayList<>(), null, null);
        when(giftRepository.exists(1L)).thenReturn(true);
        when(giftRepository.update(gift)).thenReturn(gift);
        Gift result = giftService.updateGift(gift);
        assertThat(result.getGiftName()).isEqualTo("Updated Gift");
    }

    // ─── deleteGift ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteGift: повертає false при null ID")
    void testDeleteGiftNullId() {
        assertThat(giftService.deleteGift(null)).isFalse();
        verify(giftRepository, never()).delete(any(Long.class));
    }

    @Test
    @DisplayName("deleteGift: повертає false при ID=0")
    void testDeleteGiftZeroId() {
        assertThat(giftService.deleteGift(0L)).isFalse();
    }

    @Test
    @DisplayName("deleteGift: успішне видалення")
    void testDeleteGiftSuccess() {
        when(giftRepository.delete(1L)).thenReturn(true);
        assertThat(giftService.deleteGift(1L)).isTrue();
        verify(giftRepository, times(1)).delete(1L);
    }

    // ─── getGiftSweets ────────────────────────────────────────────────────────

    @Test
    @DisplayName("getGiftSweets: повертає порожній список при null ID")
    void testGetGiftSweetsNullId() {
        List<Sweet> result = giftService.getGiftSweets(null);
        assertThat(result).isEmpty();
        verify(giftRepository, never()).getGiftSweets(any());
    }

    @Test
    @DisplayName("getGiftSweets: повертає список цукерок")
    void testGetGiftSweetsSuccess() {
        ChocolateCandy candy = new ChocolateCandy("Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", null);
        when(giftRepository.getGiftSweets(1L)).thenReturn(List.of(candy));
        List<Sweet> result = giftService.getGiftSweets(1L);
        assertThat(result).hasSize(1);
    }

    // ─── getGiftWithSweets ────────────────────────────────────────────────────

    @Test
    @DisplayName("getGiftWithSweets: повертає порожнє при null ID")
    void testGetGiftWithSweetsNullId() {
        Optional<Gift> result = giftService.getGiftWithSweets(null);
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("getGiftWithSweets: повертає подарунок з цукерками")
    void testGetGiftWithSweetsFound() {
        Gift gift = new Gift(1L, "Gift", 5000.0, new ArrayList<>(), null, null);
        when(giftRepository.findGiftWithSweets(1L)).thenReturn(Optional.of(gift));
        Optional<Gift> result = giftService.getGiftWithSweets(1L);
        assertThat(result).isPresent();
    }

    // ─── calculateGiftWeight (gift not found) ────────────────────────────────

    @Test
    @DisplayName("calculateGiftWeight: повертає 0.0 якщо подарунок не знайдено")
    void testCalculateGiftWeightNotFound() {
        when(giftRepository.findGiftWithSweets(99L)).thenReturn(Optional.empty());
        Double weight = giftService.calculateGiftWeight(99L);
        assertThat(weight).isEqualTo(0.0);
    }

    // ─── sortGiftSweets (gift not found) ─────────────────────────────────────

    @Test
    @DisplayName("sortGiftSweets: повертає порожній список якщо подарунок не знайдено")
    void testSortGiftSweetsNotFound() {
        when(giftRepository.findGiftWithSweets(99L)).thenReturn(Optional.empty());
        List<Sweet> result = giftService.sortGiftSweets(99L, Gift.SortBy.WEIGHT);
        assertThat(result).isEmpty();
    }

    // ─── findSweetsByCalorieRange ─────────────────────────────────────────────

    @Test
    @DisplayName("findSweetsByCalorieRange: повертає порожній список якщо подарунок не знайдено")
    void testFindSweetsByCalorieRangeNotFound() {
        when(giftRepository.findGiftWithSweets(99L)).thenReturn(Optional.empty());
        List<Sweet> result = giftService.findSweetsByCalorieRange(99L, 300.0, 600.0);
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findSweetsByCalorieRange: успішний пошук")
    void testFindSweetsByCalorieRangeFound() {
        ChocolateCandy candy = new ChocolateCandy("Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", null);
        Gift gift = new Gift(1L, "Gift", 5000.0, new ArrayList<>(), null, null);
        gift.addSweet(candy);
        when(giftRepository.findGiftWithSweets(1L)).thenReturn(Optional.of(gift));

        List<Sweet> result = giftService.findSweetsByCalorieRange(1L, 500.0, 600.0);
        assertThat(result).hasSize(1);
    }

    // ─── clearGiftSweets ──────────────────────────────────────────────────────

    @Test
    @DisplayName("clearGiftSweets: повертає false при null ID")
    void testClearGiftSweetsNullId() {
        assertThat(giftService.clearGiftSweets(null)).isFalse();
        verify(giftRepository, never()).clearGiftSweets(any());
    }

    @Test
    @DisplayName("clearGiftSweets: успішно очищає")
    void testClearGiftSweetsSuccess() {
        when(giftRepository.clearGiftSweets(1L)).thenReturn(true);
        assertThat(giftService.clearGiftSweets(1L)).isTrue();
    }

    // ─── addSweetToGift (invalid args) ────────────────────────────────────────

    @Test
    @DisplayName("addSweetToGift: повертає false при null giftId")
    void testAddSweetToGiftNullGiftId() {
        assertThat(giftService.addSweetToGift(null, 1L)).isFalse();
    }

    @Test
    @DisplayName("addSweetToGift: повертає false при null sweetId")
    void testAddSweetToGiftNullSweetId() {
        assertThat(giftService.addSweetToGift(1L, null)).isFalse();
    }

    // ─── removeSweetFromGift (invalid args) ──────────────────────────────────

    @Test
    @DisplayName("removeSweetFromGift: повертає false при null giftId")
    void testRemoveSweetFromGiftNullGiftId() {
        assertThat(giftService.removeSweetFromGift(null, 1L)).isFalse();
    }

    // ─── getGiftById (null) ───────────────────────────────────────────────────

    @Test
    @DisplayName("getGiftById: повертає порожнє при null ID")
    void testGetGiftByIdNull() {
        Optional<Gift> result = giftService.getGiftById(null);
        assertThat(result).isEmpty();
        verify(giftRepository, never()).findById(any());
    }

    // ─── addSweetToGift – canAddSweet returns false (lines 95-96) ─────────────

    @Test
    @DisplayName("addSweetToGift: повертає false якщо canAddSweet повертає false (занадто важка)")
    void testAddSweetToGiftCannotFit() {
        // Gift with maxWeight=10g, sweet with weight=50g → cannotAccommodate
        Gift tinyGift = new Gift(1L, "Tiny", 10.0, new ArrayList<>(), null, null);
        ChocolateCandy heavySweet = new ChocolateCandy("Heavy", "B", 50.0, 30.0, 400.0, 60.0, "dark", null);
        heavySweet.setId(1L);

        when(giftRepository.findGiftWithSweets(1L)).thenReturn(Optional.of(tinyGift));
        when(sweetRepository.findById(1L)).thenReturn(Optional.of(heavySweet));

        assertThat(giftService.addSweetToGift(1L, 1L)).isFalse();
        verify(giftRepository, never()).addSweetToGift(anyLong(), anyLong());
    }

    // ─── canAddSweet – gift or sweet not found (line 193) ────────────────────

    @Test
    @DisplayName("canAddSweet: повертає false якщо подарунок не знайдено")
    void testCanAddSweetGiftNotFound() {
        when(giftRepository.findGiftWithSweets(99L)).thenReturn(Optional.empty());
        when(sweetRepository.findById(1L)).thenReturn(Optional.of(
                new ChocolateCandy("C", "B", 10.0, 30.0, 400.0, 60.0, "dark", null)));

        assertThat(giftService.canAddSweet(99L, 1L)).isFalse();
    }

    @Test
    @DisplayName("canAddSweet: повертає false якщо цукерка не знайдена")
    void testCanAddSweetSweetNotFound() {
        Gift gift = new Gift(1L, "G", 5000.0, new ArrayList<>(), null, null);
        when(giftRepository.findGiftWithSweets(1L)).thenReturn(Optional.of(gift));
        when(sweetRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(giftService.canAddSweet(1L, 99L)).isFalse();
    }

    // ─── validateGift – edge cases ────────────────────────────────────────────

    @Test
    @DisplayName("validateGift: виняток при null назві (getName()==null, короткий шлях || compound)")
    void testValidateGiftNullName() {
        Gift gift = new Gift(null, null, 5000.0, new ArrayList<>(), null, null);
        assertThatThrownBy(() -> giftService.validateGift(gift))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("null or empty");
    }

    @Test
    @DisplayName("validateGift: виняток при null подарунку")
    void testValidateGiftNull() {
        assertThatThrownBy(() -> giftService.validateGift(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Gift cannot be null");
    }

    @Test
    @DisplayName("validateGift: виняток при назві довше 100 символів")
    void testValidateGiftNameTooLong() {
        Gift gift = new Gift(null, "A".repeat(101), 5000.0, new ArrayList<>(), null, null);
        assertThatThrownBy(() -> giftService.validateGift(gift))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("100 characters");
    }

    @Test
    @DisplayName("validateGift: виняток при maxWeight <= 0")
    void testValidateGiftMaxWeightZero() {
        Gift gift = new Gift(null, "Gift", 0.0, new ArrayList<>(), null, null);
        assertThatThrownBy(() -> giftService.validateGift(gift))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Max weight must be greater than 0");
    }

    @Test
    @DisplayName("validateGift: виняток при maxWeight > 100000")
    void testValidateGiftMaxWeightTooLarge() {
        Gift gift = new Gift(null, "Gift", 200000.0, new ArrayList<>(), null, null);
        assertThatThrownBy(() -> giftService.validateGift(gift))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("100000");
    }

    @Test
    @DisplayName("validateGift: виняток коли сумарна вага цукерок перевищує maxWeight")
    void testValidateGiftTotalWeightExceedsMax() {
        Gift gift = new Gift(null, "Gift", 10.0, new ArrayList<>(), null, null);
        // Directly add a heavy candy to bypass addSweet() weight check
        ChocolateCandy heavy = new ChocolateCandy("Heavy", "B", 50.0, 30.0, 400.0, 60.0, "dark", null);
        gift.getSweets().add(heavy);

        assertThatThrownBy(() -> giftService.validateGift(gift))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("exceeds");
    }

    // ─── Додаткові гілки id <= 0 ─────────────────────────────────────────────

    @Test
    @DisplayName("getGiftById: повертає порожнє при id=0 (гілка id<=0)")
    void testGetGiftByIdZero() {
        Optional<Gift> result = giftService.getGiftById(0L);
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("updateGift: кидає виняток при id=-1 (гілка id<=0)")
    void testUpdateGiftNegativeId() {
        Gift gift = new Gift(-1L, "Gift", 5000.0, new ArrayList<>(), null, null);
        assertThatThrownBy(() -> giftService.updateGift(gift))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("addSweetToGift: повертає false при giftId=0 (гілка giftId<=0)")
    void testAddSweetToGiftZeroGiftId() {
        assertThat(giftService.addSweetToGift(0L, 1L)).isFalse();
    }

    @Test
    @DisplayName("addSweetToGift: повертає false при sweetId=0 (гілка sweetId<=0)")
    void testAddSweetToGiftZeroSweetId() {
        assertThat(giftService.addSweetToGift(1L, 0L)).isFalse();
    }

    @Test
    @DisplayName("removeSweetFromGift: повертає false при giftId=0 (гілка giftId<=0)")
    void testRemoveSweetFromGiftZeroGiftId() {
        assertThat(giftService.removeSweetFromGift(0L, 1L)).isFalse();
    }

    @Test
    @DisplayName("removeSweetFromGift: повертає false при null sweetId")
    void testRemoveSweetFromGiftNullSweetId() {
        assertThat(giftService.removeSweetFromGift(1L, null)).isFalse();
    }

    @Test
    @DisplayName("removeSweetFromGift: повертає false при sweetId=0 (гілка sweetId<=0)")
    void testRemoveSweetFromGiftZeroSweetId() {
        assertThat(giftService.removeSweetFromGift(1L, 0L)).isFalse();
    }

    @Test
    @DisplayName("getGiftSweets: повертає порожній список при giftId=0 (гілка giftId<=0)")
    void testGetGiftSweetsZeroId() {
        List<Sweet> result = giftService.getGiftSweets(0L);
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("getGiftWithSweets: повертає порожнє при giftId=0 (гілка giftId<=0)")
    void testGetGiftWithSweetsZeroId() {
        Optional<Gift> result = giftService.getGiftWithSweets(0L);
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("clearGiftSweets: повертає false при giftId=0 (гілка giftId<=0)")
    void testClearGiftSweetsZeroId() {
        assertThat(giftService.clearGiftSweets(0L)).isFalse();
    }

    @Test
    @DisplayName("validateGift: виняток при порожній назві (гілка isEmpty)")
    void testValidateGiftEmptyName() {
        Gift gift = new Gift(null, "", 5000.0, new ArrayList<>(), null, null);
        assertThatThrownBy(() -> giftService.validateGift(gift))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("validateGift: виняток при null maxWeight (гілка maxWeight==null)")
    void testValidateGiftNullMaxWeight() {
        Gift gift = new Gift(null, "Gift", null, new ArrayList<>(), null, null);
        assertThatThrownBy(() -> giftService.validateGift(gift))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("validateGift: null sweets – гілка false для if (gift.getSweets() != null)")
    void testValidateGiftNullSweets() {
        Gift gift = new Gift(null, "Gift", 5000.0, null, null, null);
        // Should not throw – null sweets means skip the weight check
        assertThatCode(() -> giftService.validateGift(gift)).doesNotThrowAnyException();
    }
}
