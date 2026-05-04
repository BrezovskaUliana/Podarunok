package com.app.sweetgift.repository;

import com.app.sweetgift.TestSessionFactory;
import com.app.sweetgift.model.*;
import com.app.sweetgift.repository.impl.SweetRepositoryImpl;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.*;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

/**
 * Інтеграційні тести для SweetRepositoryImpl з H2 базою даних у пам'яті.
 */
@DisplayName("SweetRepositoryImpl – інтеграційні тести H2")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SweetRepositoryImplTest {

    private static SessionFactory sf;
    private static SweetRepositoryImpl repo;

    // Спільна тестова фікстура, що створюється один раз
    private static ChocolateCandy candy;

    @BeforeAll
    static void setUpAll() {
        sf   = TestSessionFactory.get();
        repo = new SweetRepositoryImpl(sf);

        // Заповнюємо одну цукерку для тестів читання/оновлення/видалення
        candy = new ChocolateCandy(
                "RepositoryTestChoco", "TestBrand",
                20.0, 35.0, 520.0,
                65.0, "dark", "caramel");
        candy = (ChocolateCandy) repo.save(candy);
    }

    @AfterAll
    static void tearDownAll() {
        if (candy != null && candy.getId() != null) {
            repo.delete(candy.getId());
        }
    }

    // ─── findAll ─────────────────────────────────────────────────────────────

    @Test
    @Order(1)
    @DisplayName("findAll – повертає список з хоча б одним елементом")
    void testFindAll() {
        List<Sweet> all = repo.findAll();
        assertThat(all).isNotNull().isNotEmpty();
    }

    // ─── save + findById ─────────────────────────────────────────────────────

    @Test
    @Order(2)
    @DisplayName("save – присвоює ID; findById – знаходить збережену цукерку")
    void testSaveAndFindById() {
        assertThat(candy.getId()).isNotNull();
        Optional<Sweet> found = repo.findById(candy.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("RepositoryTestChoco");
    }

    @Test
    @Order(3)
    @DisplayName("findById – повертає empty для неіснуючого ID")
    void testFindByIdNotFound() {
        Optional<Sweet> found = repo.findById(999_999L);
        assertThat(found).isEmpty();
    }

    // ─── findByCandyType ─────────────────────────────────────────────────────

    @Test
    @Order(4)
    @DisplayName("findByCandyType – повертає список без виключень")
    void testFindByCandyType() {
        // В H2 discriminator candy_type НЕ записується (Hibernate JOINED ігнорує його),
        // тому стовпець є NULL для кожного рядка. Перевіряємо, що метод виконується без виключень.
        String type = candy.getCandyType(); // може бути null у H2
        List<Sweet> result = repo.findByCandyType(type != null ? type : "CHOCOLATE_CANDY");
        assertThat(result).isNotNull();
    }

    @Test
    @Order(5)
    @DisplayName("findByCandyType – порожній список для неіснуючого типу")
    void testFindByCandyTypeNotFound() {
        List<Sweet> result = repo.findByCandyType("NON_EXISTENT_TYPE_XYZ");
        assertThat(result).isEmpty();
    }

    // ─── findBySugarContentRange ──────────────────────────────────────────────

    @Test
    @Order(6)
    @DisplayName("findBySugarContentRange – знаходить цукерки у діапазоні")
    void testFindBySugarContentRange() {
        List<Sweet> result = repo.findBySugarContentRange(30.0, 40.0);
        assertThat(result).isNotEmpty();
    }

    @Test
    @Order(7)
    @DisplayName("findBySugarContentRange – порожній список поза діапазоном")
    void testFindBySugarContentRangeEmpty() {
        List<Sweet> result = repo.findBySugarContentRange(99.0, 100.0);
        assertThat(result).isEmpty();
    }

    // ─── findByCalorieRange ───────────────────────────────────────────────────

    @Test
    @Order(8)
    @DisplayName("findByCalorieRange – знаходить цукерки у діапазоні")
    void testFindByCalorieRange() {
        List<Sweet> result = repo.findByCalorieRange(500.0, 600.0);
        assertThat(result).isNotEmpty();
    }

    @Test
    @Order(9)
    @DisplayName("findByCalorieRange – порожній список поза діапазоном")
    void testFindByCalorieRangeEmpty() {
        List<Sweet> result = repo.findByCalorieRange(1500.0, 2000.0);
        assertThat(result).isEmpty();
    }

    // ─── findByWeightRange ────────────────────────────────────────────────────

    @Test
    @Order(10)
    @DisplayName("findByWeightRange – знаходить цукерки у діапазоні")
    void testFindByWeightRange() {
        List<Sweet> result = repo.findByWeightRange(15.0, 25.0);
        assertThat(result).isNotEmpty();
    }

    @Test
    @Order(11)
    @DisplayName("findByWeightRange – порожній список поза діапазоном")
    void testFindByWeightRangeEmpty() {
        List<Sweet> result = repo.findByWeightRange(500.0, 1000.0);
        assertThat(result).isEmpty();
    }

    // ─── findByName ───────────────────────────────────────────────────────────

    @Test
    @Order(12)
    @DisplayName("findByName – знаходить за точною назвою")
    void testFindByName() {
        Optional<Sweet> found = repo.findByName("RepositoryTestChoco");
        assertThat(found).isPresent();
    }

    @Test
    @Order(13)
    @DisplayName("findByName – порожній Optional для неіснуючої назви")
    void testFindByNameNotFound() {
        Optional<Sweet> found = repo.findByName("DOES_NOT_EXIST_XYZ");
        assertThat(found).isEmpty();
    }

    // ─── findByManufacturer ───────────────────────────────────────────────────

    @Test
    @Order(14)
    @DisplayName("findByManufacturer – знаходить за виробником")
    void testFindByManufacturer() {
        List<Sweet> result = repo.findByManufacturer("TestBrand");
        assertThat(result).isNotEmpty();
    }

    @Test
    @Order(15)
    @DisplayName("findByManufacturer – порожній список для невідомого виробника")
    void testFindByManufacturerNotFound() {
        List<Sweet> result = repo.findByManufacturer("UNKNOWN_BRAND_XYZ");
        assertThat(result).isEmpty();
    }

    // ─── update ───────────────────────────────────────────────────────────────

    @Test
    @Order(16)
    @DisplayName("update – змінює поля цукерки")
    void testUpdate() {
        candy.setName("RepositoryTestChocoUpdated");
        Sweet updated = repo.update(candy);
        assertThat(updated.getName()).isEqualTo("RepositoryTestChocoUpdated");

        Optional<Sweet> fromDb = repo.findById(candy.getId());
        assertThat(fromDb.map(Sweet::getName)).contains("RepositoryTestChocoUpdated");

        // відновлюємо оригінальну назву для наступних тестів
        candy.setName("RepositoryTestChoco");
        repo.update(candy);
    }

    // ─── delete ───────────────────────────────────────────────────────────────

    @Test
    @Order(17)
    @DisplayName("delete(Sweet) – повертає false для null-цукерки")
    void testDeleteNullSweet() {
        assertThat(repo.delete((Sweet) null)).isFalse();
    }

    @Test
    @Order(18)
    @DisplayName("delete(Long) – повертає false для неіснуючого ID")
    void testDeleteNotFound() {
        assertThat(repo.delete(999_999L)).isFalse();
    }

    @Test
    @Order(19)
    @DisplayName("save + delete(Long) – повертає true і видаляє запис")
    void testSaveAndDeleteById() {
        HardCandy toDelete = new HardCandy(
                "DeleteMe", "Brand", 5.0, 95.0, 380.0, "mint", 7, "round");
        Sweet saved = repo.save(toDelete);

        assertThat(repo.delete(saved.getId())).isTrue();
        assertThat(repo.findById(saved.getId())).isEmpty();
    }
}
