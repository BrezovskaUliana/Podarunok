package com.app.sweetgift.dto;

import com.app.sweetgift.model.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.assertj.core.api.Assertions.*;

/**
 * Тести для SweetDTO та GiftDTO.
 */
@DisplayName("Тести DTO класів")
public class DTOTest {

    // ─── SweetDTO ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("SweetDTO: конструктор з ChocolateCandy (тип CHOCOLATE)")
    void testSweetDTOFromChocolate() {
        ChocolateCandy candy = new ChocolateCandy(
                "Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", "caramel"
        );
        candy.setId(1L);

        SweetDTO dto = new SweetDTO(candy);

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getName()).isEqualTo("Lindor");
        assertThat(dto.getManufacturer()).isEqualTo("Lindor");
        assertThat(dto.getCandyType()).isEqualTo("Шоколадна");
        assertThat(dto.getWeight()).isEqualTo(15.0);
        assertThat(dto.getSugarContent()).isEqualTo(35.0);
        assertThat(dto.getCalories()).isEqualTo(560.0);
        assertThat(dto.getPrice()).isGreaterThan(0.0);
    }

    @Test
    @DisplayName("SweetDTO: тип HARD_CANDY → Льодяник")
    void testSweetDTOFromHardCandy() {
        HardCandy candy = new HardCandy("Halls", "Halls", 8.0, 90.0, 390.0, "mint", 8, "round");
        SweetDTO dto = new SweetDTO(candy);
        assertThat(dto.getCandyType()).isEqualTo("Льодяник");
    }

    @Test
    @DisplayName("SweetDTO: тип JELLY_CANDY → Желейна")
    void testSweetDTOFromJellyCandy() {
        JellyCandy candy = new JellyCandy("Haribo", "Haribo", 20.0, 70.0, 310.0, 5.0, "fruit", true, "strawberry");
        SweetDTO dto = new SweetDTO(candy);
        assertThat(dto.getCandyType()).isEqualTo("Желейна");
    }

    @Test
    @DisplayName("SweetDTO: тип NOUGAT_CANDY → Нуга")
    void testSweetDTOFromNougatCandy() {
        NougatCandy candy = new NougatCandy("Raffaello", "Ferrero", 10.0, 60.0, 640.0, 20.0, 30.0, "coconut", "white");
        SweetDTO dto = new SweetDTO(candy);
        assertThat(dto.getCandyType()).isEqualTo("Нуга");
    }

    @Test
    @DisplayName("SweetDTO: тип MARMALADE_CANDY → Мармелад")
    void testSweetDTOFromMarmaladeCandy() {
        MarmaladeCandy candy = new MarmaladeCandy("Мармелад", "Рошен", 30.0, 65.0, 290.0, "apple", 2.5, true, "sugar");
        SweetDTO dto = new SweetDTO(candy);
        assertThat(dto.getCandyType()).isEqualTo("Мармелад");
    }

    @Test
    @DisplayName("SweetDTO: невідомий тип → повернути як є")
    void testSweetDTOUnknownType() {
        // Симулюємо невідомий тип через Lombok-сетер після конструктора
        SweetDTO dto = new SweetDTO();
        dto.setCandyType("UNKNOWN_TYPE");
        assertThat(dto.getCandyType()).isEqualTo("UNKNOWN_TYPE");
    }

    @Test
    @DisplayName("SweetDTO: null candyType → translateCandyType повертає Невідомо (if(null) true branch)")
    void testSweetDTONullCandyType() {
        ChocolateCandy candy = new ChocolateCandy("Test", "Brand", 10.0, 30.0, 400.0, 60.0, "dark", null);
        candy.setCandyType(null);
        SweetDTO dto = new SweetDTO(candy);
        assertThat(dto.getCandyType()).isEqualTo("Невідомо");
    }

    @Test
    @DisplayName("SweetDTO: невідомий тип через конструктор з Sweet → default гілка translateCandyType")
    void testSweetDTOTranslateCandyTypeDefault() {
        // Встановлюємо нерозпізнане значення discriminator через setCandyType на екземплярі Sweet,
        // потім передаємо його до конструктора SweetDTO(Sweet), щоб виконати гілку default.
        ChocolateCandy candy = new ChocolateCandy("Test", "Brand", 10.0, 30.0, 400.0, 60.0, "dark", null);
        candy.setCandyType("CUSTOM_UNKNOWN");
        SweetDTO dto = new SweetDTO(candy);
        assertThat(dto.getCandyType()).isEqualTo("CUSTOM_UNKNOWN");
    }

    @Test
    @DisplayName("SweetDTO: NoArgsConstructor та сетери")
    void testSweetDTOSetters() {
        SweetDTO dto = new SweetDTO();
        dto.setId(5L);
        dto.setName("Test");
        dto.setManufacturer("TestBrand");
        dto.setWeight(50.0);
        dto.setSugarContent(40.0);
        dto.setCalories(450.0);
        dto.setPrice(25.0);
        dto.setDescription("Test desc");

        assertThat(dto.getId()).isEqualTo(5L);
        assertThat(dto.getName()).isEqualTo("Test");
        assertThat(dto.getManufacturer()).isEqualTo("TestBrand");
    }

    // ─── GiftDTO ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GiftDTO: конструктор з порожнім подарунком → статус Доступний")
    void testGiftDTOEmpty() {
        Gift gift = new Gift(1L, "New Year Gift", 5000.0, new ArrayList<>(), null, null);

        GiftDTO dto = new GiftDTO(gift);

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getGiftName()).isEqualTo("New Year Gift");
        assertThat(dto.getMaxWeight()).isEqualTo(5000.0);
        assertThat(dto.getCurrentWeight()).isEqualTo(0.0);
        assertThat(dto.getSweetCount()).isEqualTo(0);
        assertThat(dto.getStatus()).isEqualTo("Доступний");
    }

    @Test
    @DisplayName("GiftDTO: статус Майже повний (≥80%)")
    void testGiftDTOAlmostFull() {
        Gift gift = new Gift(1L, "Gift", 100.0, new ArrayList<>(), null, null);
        ChocolateCandy candy = new ChocolateCandy("Choc", "B", 85.0, 30.0, 500.0, 60.0, "dark", null);
        gift.addSweet(candy);

        GiftDTO dto = new GiftDTO(gift);

        assertThat(dto.getStatus()).isEqualTo("Майже повний");
        assertThat(dto.getSweetCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("GiftDTO: статус Повний (≥100%)")
    void testGiftDTOFull() {
        Gift gift = new Gift(1L, "Gift", 50.0, new ArrayList<>(), null, null);
        // Додаємо напряму через список (щоб обійти перевірку ваги)
        gift.getSweets().add(new ChocolateCandy("Choc", "B", 50.0, 30.0, 500.0, 60.0, "dark", null));

        GiftDTO dto = new GiftDTO(gift);

        assertThat(dto.getStatus()).isEqualTo("Повний");
    }

    @Test
    @DisplayName("GiftDTO: статус Невідомо при maxWeight = 0 (max==0 true branch)")
    void testGiftDTOZeroMaxWeight() {
        Gift gift = new Gift();
        gift.setId(1L);
        gift.setGiftName("Zero Weight Gift");
        gift.setMaxWeight(0.0);
        gift.setSweets(new ArrayList<>());

        GiftDTO dto = new GiftDTO(gift);

        assertThat(dto.getStatus()).isEqualTo("Невідомо");
    }

    @Test
    @DisplayName("GiftDTO: статус Невідомо при null maxWeight")
    void testGiftDTONullMaxWeight() {
        Gift gift = new Gift();
        gift.setId(1L);
        gift.setGiftName("Unknown");
        gift.setMaxWeight(null);
        gift.setSweets(new ArrayList<>());

        GiftDTO dto = new GiftDTO(gift);

        assertThat(dto.getStatus()).isEqualTo("Невідомо");
    }

    @Test
    @DisplayName("GiftDTO: NoArgsConstructor та сетери")
    void testGiftDTOSetters() {
        GiftDTO dto = new GiftDTO();
        dto.setId(10L);
        dto.setGiftName("Christmas Gift");
        dto.setMaxWeight(3000.0);
        dto.setCurrentWeight(1500.0);
        dto.setSweetCount(5);
        dto.setStatus("Доступний");

        assertThat(dto.getId()).isEqualTo(10L);
        assertThat(dto.getGiftName()).isEqualTo("Christmas Gift");
        assertThat(dto.getSweetCount()).isEqualTo(5);
        assertThat(dto.getStatus()).isEqualTo("Доступний");
    }
}
