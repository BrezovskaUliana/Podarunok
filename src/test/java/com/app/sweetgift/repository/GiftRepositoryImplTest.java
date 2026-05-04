package com.app.sweetgift.repository;

import com.app.sweetgift.TestSessionFactory;
import com.app.sweetgift.model.*;
import com.app.sweetgift.repository.impl.GiftRepositoryImpl;
import com.app.sweetgift.repository.impl.SweetRepositoryImpl;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.*;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

/**
 * Інтеграційні тести для GiftRepositoryImpl з H2 базою даних у пам'яті.
 */
@DisplayName("GiftRepositoryImpl – інтеграційні тести H2")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class GiftRepositoryImplTest {

    private static SessionFactory sf;
    private static GiftRepositoryImpl giftRepo;
    private static SweetRepositoryImpl sweetRepo;

    /** Цукерка, що належить подарунку (буде видалена каскадом разом з подарунком). */
    private static Sweet giftSweet;
    /** Спільний тестовий подарунок. */
    private static Gift  gift;

    @BeforeAll
    static void setUpAll() {
        sf        = TestSessionFactory.get();
        giftRepo  = new GiftRepositoryImpl(sf);
        sweetRepo = new SweetRepositoryImpl(sf);

        // Створюємо цукерку, яка буде використана у подарунку
        // JellyCandy(name, manufacturer, weight, sugarContent, calories,
        //            gelatinPercentage, jellType, hasSugarCoating, fruitType)
        giftSweet = sweetRepo.save(new JellyCandy(
                "GiftTestJelly", "JellyBrand",
                12.0, 70.0, 340.0,
                2.0, "pectin", true, "strawberry"));

        // Створюємо подарунок через сетери (немає 2-аргументного конструктора у Gift)
        Gift newGift = new Gift();
        newGift.setGiftName("GiftRepositoryTestGift");
        newGift.setMaxWeight(500.0);
        gift = giftRepo.save(newGift);
    }

    @AfterAll
    static void tearDownAll() {
        // Видалення подарунку каскадно видаляє цукерки з таблиці зв'язків,
        // але сама сутність Sweet залишається (CascadeType.ALL на @OneToMany
        // означає, що вона буде видалена, коли стане orphan – тому спочатку видаляємо подарунок)
        if (gift != null && gift.getId() != null) {
            giftRepo.delete(gift.getId());
        }
        // giftSweet може бути вже видалена каскадом; спроба видалення безпечна
        if (giftSweet != null && giftSweet.getId() != null) {
            sweetRepo.delete(giftSweet.getId());
        }
    }

    // ─── save + findById ─────────────────────────────────────────────────────

    @Test @Order(1)
    @DisplayName("save – присвоює ID; findById – знаходить подарунок")
    void testSaveAndFindById() {
        assertThat(gift.getId()).isNotNull();
        Optional<Gift> found = giftRepo.findById(gift.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getGiftName()).isEqualTo("GiftRepositoryTestGift");
    }

    @Test @Order(2)
    @DisplayName("findById – empty для неіснуючого ID")
    void testFindByIdNotFound() {
        assertThat(giftRepo.findById(999_999L)).isEmpty();
    }

    // ─── findAll ─────────────────────────────────────────────────────────────

    @Test @Order(3)
    @DisplayName("findAll – список містить хоча б один подарунок")
    void testFindAll() {
        assertThat(giftRepo.findAll()).isNotEmpty();
    }

    // ─── findByName ───────────────────────────────────────────────────────────

    @Test @Order(4)
    @DisplayName("findByName – знаходить за точною назвою")
    void testFindByName() {
        Optional<Gift> found = giftRepo.findByName("GiftRepositoryTestGift");
        assertThat(found).isPresent();
    }

    @Test @Order(5)
    @DisplayName("findByName – empty для неіснуючої назви")
    void testFindByNameNotFound() {
        assertThat(giftRepo.findByName("NO_SUCH_GIFT_XYZ")).isEmpty();
    }

    // ─── count + exists ───────────────────────────────────────────────────────

    @Test @Order(6)
    @DisplayName("count – повертає кількість > 0")
    void testCount() {
        assertThat(giftRepo.count()).isGreaterThan(0);
    }

    @Test @Order(7)
    @DisplayName("exists – true для існуючого, false для неіснуючого")
    void testExists() {
        assertThat(giftRepo.exists(gift.getId())).isTrue();
        assertThat(giftRepo.exists(999_999L)).isFalse();
    }

    // ─── addSweetToGift ───────────────────────────────────────────────────────

    @Test @Order(8)
    @DisplayName("addSweetToGift – успішно додає цукерку")
    void testAddSweetToGift() {
        boolean result = giftRepo.addSweetToGift(gift.getId(), giftSweet.getId());
        assertThat(result).isTrue();
    }

    @Test @Order(9)
    @DisplayName("addSweetToGift – false якщо подарунок не існує")
    void testAddSweetToGiftNotFound() {
        assertThat(giftRepo.addSweetToGift(999_999L, giftSweet.getId())).isFalse();
    }

    @Test @Order(10)
    @DisplayName("addSweetToGift – false якщо цукерка не існує")
    void testAddSweetToGiftSweetNotFound() {
        assertThat(giftRepo.addSweetToGift(gift.getId(), 999_999L)).isFalse();
    }

    // ─── getGiftSweets + findGiftWithSweets ───────────────────────────────────

    @Test @Order(11)
    @DisplayName("getGiftSweets – повертає список цукерок подарунка")
    void testGetGiftSweets() {
        List<Sweet> sweets = giftRepo.getGiftSweets(gift.getId());
        assertThat(sweets).isNotEmpty();
    }

    @Test @Order(12)
    @DisplayName("findGiftWithSweets – повертає подарунок з цукерками")
    void testFindGiftWithSweets() {
        Optional<Gift> found = giftRepo.findGiftWithSweets(gift.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getSweets()).isNotEmpty();
    }

    @Test @Order(13)
    @DisplayName("findGiftWithSweets – empty для неіснуючого ID")
    void testFindGiftWithSweetsNotFound() {
        assertThat(giftRepo.findGiftWithSweets(999_999L)).isEmpty();
    }

    // ─── removeSweetFromGift ──────────────────────────────────────────────────

    @Test @Order(14)
    @DisplayName("removeSweetFromGift – успішно видаляє цукерку з подарунка")
    void testRemoveSweetFromGift() {
        boolean result = giftRepo.removeSweetFromGift(gift.getId(), giftSweet.getId());
        assertThat(result).isTrue();
    }

    @Test @Order(15)
    @DisplayName("removeSweetFromGift – false якщо подарунок не існує")
    void testRemoveSweetFromGiftNotFound() {
        assertThat(giftRepo.removeSweetFromGift(999_999L, giftSweet.getId())).isFalse();
    }

    // ─── clearGiftSweets ─────────────────────────────────────────────────────

    @Test @Order(16)
    @DisplayName("clearGiftSweets – очищає вміст подарунка")
    void testClearGiftSweets() {
        // Повторно додаємо цукерку
        giftRepo.addSweetToGift(gift.getId(), giftSweet.getId());

        boolean cleared = giftRepo.clearGiftSweets(gift.getId());
        assertThat(cleared).isTrue();

        List<Sweet> afterClear = giftRepo.getGiftSweets(gift.getId());
        assertThat(afterClear).isEmpty();
    }

    @Test @Order(17)
    @DisplayName("clearGiftSweets – false для неіснуючого ID")
    void testClearGiftSweetsNotFound() {
        assertThat(giftRepo.clearGiftSweets(999_999L)).isFalse();
    }

    // ─── update ───────────────────────────────────────────────────────────────

    @Test @Order(18)
    @DisplayName("update – змінює поля подарунка")
    void testUpdate() {
        gift.setGiftName("GiftRepositoryTestGiftUpdated");
        Gift updated = giftRepo.update(gift);
        assertThat(updated.getGiftName()).isEqualTo("GiftRepositoryTestGiftUpdated");
    }

    // ─── delete ───────────────────────────────────────────────────────────────

    @Test @Order(19)
    @DisplayName("delete(Gift) – false для null подарунка")
    void testDeleteNullGift() {
        assertThat(giftRepo.delete((Gift) null)).isFalse();
    }

    @Test @Order(20)
    @DisplayName("delete(Long) – false для неіснуючого ID")
    void testDeleteNotFound() {
        assertThat(giftRepo.delete(999_999L)).isFalse();
    }

    @Test @Order(21)
    @DisplayName("save + delete(Long) – видаляє подарунок")
    void testSaveAndDelete() {
        Gift toDelete = new Gift();
        toDelete.setGiftName("ToDeleteGift");
        toDelete.setMaxWeight(100.0);
        toDelete = giftRepo.save(toDelete);
        assertThat(giftRepo.delete(toDelete.getId())).isTrue();
        assertThat(giftRepo.findById(toDelete.getId())).isEmpty();
    }
}
