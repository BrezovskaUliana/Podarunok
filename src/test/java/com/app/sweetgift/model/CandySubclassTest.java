package com.app.sweetgift.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Тести підкласів цукерок та базового класу Sweet.
 */
@DisplayName("Тести підкласів цукерок")
public class CandySubclassTest {

    // ─── ChocolateCandy ──────────────────────────────────────────────────────

    @Test
    @DisplayName("ChocolateCandy: конструктор та гетери")
    void testChocolateCandyConstructor() {
        ChocolateCandy candy = new ChocolateCandy(
                "Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", "caramel"
        );
        assertThat(candy.getName()).isEqualTo("Lindor");
        assertThat(candy.getManufacturer()).isEqualTo("Lindor");
        assertThat(candy.getWeight()).isEqualTo(15.0);
        assertThat(candy.getSugarContent()).isEqualTo(35.0);
        assertThat(candy.getCalories()).isEqualTo(560.0);
        assertThat(candy.getCocoaPercentage()).isEqualTo(70.0);
        assertThat(candy.getChocolateType()).isEqualTo("dark");
        assertThat(candy.getFillingType()).isEqualTo("caramel");
    }

    @Test
    @DisplayName("ChocolateCandy: getDetailedDescription")
    void testChocolateCandyDescription() {
        ChocolateCandy candy = new ChocolateCandy(
                "Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", "caramel"
        );
        String desc = candy.getDetailedDescription();
        assertThat(desc).contains("Lindor").contains("dark").contains("caramel");
    }

    @Test
    @DisplayName("ChocolateCandy: calculatePrice без начинки")
    void testChocolateCandyDescriptionNoFilling() {
        ChocolateCandy candy = new ChocolateCandy(
                "Plain", "Brand", 20.0, 30.0, 540.0, 50.0, "milk", null
        );
        String desc = candy.getDetailedDescription();
        assertThat(desc).contains("без");
    }

    @Test
    @DisplayName("ChocolateCandy: calculatePrice позитивний результат")
    void testChocolateCandyCalculatePrice() {
        ChocolateCandy candy = new ChocolateCandy(
                "Lindor", "Lindor", 100.0, 35.0, 560.0, 70.0, "dark", "caramel"
        );
        Double price = candy.calculatePrice();
        assertThat(price).isGreaterThan(0.0);
        // basePrice(0.5) * 100 + cocoaPremium(70/100*10) = 50 + 7 = 57
        assertThat(price).isEqualTo(57.0);
    }

    @Test
    @DisplayName("ChocolateCandy: calculateTotalCalories")
    void testChocolateCandyTotalCalories() {
        ChocolateCandy candy = new ChocolateCandy(
                "Lindor", "Lindor", 50.0, 35.0, 560.0, 70.0, "dark", "caramel"
        );
        // (560 * 50) / 100 = 280
        assertThat(candy.calculateTotalCalories()).isEqualTo(280.0);
    }

    @Test
    @DisplayName("ChocolateCandy: getFormula")
    void testChocolateCandyFormula() {
        ChocolateCandy candy = new ChocolateCandy(
                "Lindor", "Lindor", 15.0, 35.0, 560.0, 70.0, "dark", "caramel"
        );
        String formula = candy.getFormula();
        assertThat(formula).contains("Lindor").contains("15").contains("35");
    }

    // ─── HardCandy ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("HardCandy: конструктор та гетери")
    void testHardCandyConstructor() {
        HardCandy candy = new HardCandy(
                "Halls", "Halls", 8.0, 90.0, 390.0, "mint", 8, "round"
        );
        assertThat(candy.getName()).isEqualTo("Halls");
        assertThat(candy.getFlavor()).isEqualTo("mint");
        assertThat(candy.getHardnessLevel()).isEqualTo(8);
        assertThat(candy.getShape()).isEqualTo("round");
    }

    @Test
    @DisplayName("HardCandy: getDetailedDescription")
    void testHardCandyDescription() {
        HardCandy candy = new HardCandy(
                "Halls", "Halls", 8.0, 90.0, 390.0, "mint", 8, "round"
        );
        String desc = candy.getDetailedDescription();
        assertThat(desc).contains("Halls").contains("mint").contains("round");
    }

    @Test
    @DisplayName("HardCandy: getDetailedDescription без форми")
    void testHardCandyDescriptionNoShape() {
        HardCandy candy = new HardCandy(
                "Halls", "Halls", 8.0, 90.0, 390.0, "mint", 8, null
        );
        String desc = candy.getDetailedDescription();
        assertThat(desc).contains("кругла");
    }

    @Test
    @DisplayName("HardCandy: calculatePrice з формою")
    void testHardCandyCalculatePriceWithShape() {
        HardCandy candy = new HardCandy(
                "Halls", "Halls", 10.0, 90.0, 390.0, "mint", 8, "star"
        );
        Double price = candy.calculatePrice();
        // basePrice(0.3)*10 + shapePremium(2.0) = 3.0 + 2.0 = 5.0
        assertThat(price).isEqualTo(5.0);
    }

    @Test
    @DisplayName("HardCandy: calculatePrice без форми")
    void testHardCandyCalculatePriceNoShape() {
        HardCandy candy = new HardCandy(
                "Halls", "Halls", 10.0, 90.0, 390.0, "mint", 8, null
        );
        Double price = candy.calculatePrice();
        // basePrice(0.3)*10 + 0 = 3.0
        assertThat(price).isEqualTo(3.0);
    }

    // ─── JellyCandy ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("JellyCandy: конструктор та гетери")
    void testJellyCandyConstructor() {
        JellyCandy candy = new JellyCandy(
                "Haribo", "Haribo", 20.0, 70.0, 310.0, 5.0, "fruit", true, "strawberry"
        );
        assertThat(candy.getName()).isEqualTo("Haribo");
        assertThat(candy.getGelatinPercentage()).isEqualTo(5.0);
        assertThat(candy.getJellType()).isEqualTo("fruit");
        assertThat(candy.getHasSugarCoating()).isTrue();
        assertThat(candy.getFruitType()).isEqualTo("strawberry");
    }

    @Test
    @DisplayName("JellyCandy: getDetailedDescription")
    void testJellyCandyDescription() {
        JellyCandy candy = new JellyCandy(
                "Haribo", "Haribo", 20.0, 70.0, 310.0, 5.0, "fruit", true, "strawberry"
        );
        String desc = candy.getDetailedDescription();
        assertThat(desc).contains("Haribo").contains("є");
    }

    @Test
    @DisplayName("JellyCandy: calculatePrice з цукровою посипкою")
    void testJellyCandyCalculatePrice() {
        JellyCandy candy = new JellyCandy(
                "Haribo", "Haribo", 10.0, 70.0, 310.0, 10.0, "fruit", true, "strawberry"
        );
        Double price = candy.calculatePrice();
        // 0.4*10 + (10/100)*5 + 1.5 = 4.0 + 0.5 + 1.5 = 6.0
        assertThat(price).isEqualTo(6.0);
    }

    @Test
    @DisplayName("JellyCandy: getDetailedDescription з null fruitType показує jellType")
    void testJellyCandyDescriptionNullFruitType() {
        JellyCandy candy = new JellyCandy(
                "Jelly", "Brand", 15.0, 70.0, 310.0, 5.0, "citrus", false, null
        );
        String desc = candy.getDetailedDescription();
        assertThat(desc).contains("citrus").contains("нема");
    }

    @Test
    @DisplayName("JellyCandy: calculatePrice без цукрової посипки")
    void testJellyCandyCalculatePriceNoCoating() {
        JellyCandy candy = new JellyCandy(
                "Haribo", "Haribo", 10.0, 70.0, 310.0, 10.0, "fruit", false, "raspberry"
        );
        Double price = candy.calculatePrice();
        // 0.4*10 + (10/100)*5 + 0 = 4.0 + 0.5 = 4.5
        assertThat(price).isEqualTo(4.5);
    }

    // ─── NougatCandy ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("NougatCandy: конструктор та гетери")
    void testNougatCandyConstructor() {
        NougatCandy candy = new NougatCandy(
                "Raffaello", "Ferrero", 10.0, 60.0, 640.0, 20.0, 30.0, "coconut", "white"
        );
        assertThat(candy.getName()).isEqualTo("Raffaello");
        assertThat(candy.getMilkPercentage()).isEqualTo(20.0);
        assertThat(candy.getNutPercentage()).isEqualTo(30.0);
        assertThat(candy.getNutType()).isEqualTo("coconut");
        assertThat(candy.getCoating()).isEqualTo("white");
    }

    @Test
    @DisplayName("NougatCandy: getDetailedDescription")
    void testNougatCandyDescription() {
        NougatCandy candy = new NougatCandy(
                "Raffaello", "Ferrero", 10.0, 60.0, 640.0, 20.0, 30.0, "coconut", "white"
        );
        String desc = candy.getDetailedDescription();
        assertThat(desc).contains("Raffaello").contains("coconut");
    }

    @Test
    @DisplayName("NougatCandy: calculatePrice з покриттям")
    void testNougatCandyCalculatePrice() {
        NougatCandy candy = new NougatCandy(
                "Raffaello", "Ferrero", 10.0, 60.0, 640.0, 20.0, 40.0, "coconut", "white"
        );
        Double price = candy.calculatePrice();
        // 0.6*10 + (20/100)*3 + (40/100)*5 + 2.0 = 6.0 + 0.6 + 2.0 + 2.0 = 10.6
        assertThat(price).isEqualTo(10.6);
    }

    @Test
    @DisplayName("NougatCandy: calculatePrice без покриття")
    void testNougatCandyCalculatePriceNoCoating() {
        NougatCandy candy = new NougatCandy(
                "Nougat", "Brand", 10.0, 60.0, 640.0, 20.0, 40.0, "hazelnut", null
        );
        Double price = candy.calculatePrice();
        // 0.6*10 + (20/100)*3 + (40/100)*5 + 0 = 6.0 + 0.6 + 2.0 + 0 = 8.6
        assertThat(price).isEqualTo(8.6);
    }

    @Test
    @DisplayName("NougatCandy: getDetailedDescription без покриття")
    void testNougatCandyDescriptionNoCoating() {
        NougatCandy candy = new NougatCandy(
                "Nougat", "Brand", 10.0, 60.0, 640.0, 20.0, 40.0, "hazelnut", null
        );
        String desc = candy.getDetailedDescription();
        assertThat(desc).contains("без покриття");
    }

    // ─── MarmaladeCandy ──────────────────────────────────────────────────────

    @Test
    @DisplayName("MarmaladeCandy: конструктор та гетери")
    void testMarmaladeCandyConstructor() {
        MarmaladeCandy candy = new MarmaladeCandy(
                "Мармелад", "Рошен", 30.0, 65.0, 290.0, "apple", 2.5, true, "sugar"
        );
        assertThat(candy.getName()).isEqualTo("Мармелад");
        assertThat(candy.getFruitBase()).isEqualTo("apple");
        assertThat(candy.getPectinPercentage()).isEqualTo(2.5);
        assertThat(candy.getIsGelified()).isTrue();
        assertThat(candy.getCoating()).isEqualTo("sugar");
    }

    @Test
    @DisplayName("MarmaladeCandy: getDetailedDescription щільний")
    void testMarmaladeCandyDescriptionGelified() {
        MarmaladeCandy candy = new MarmaladeCandy(
                "Мармелад", "Рошен", 30.0, 65.0, 290.0, "apple", 2.5, true, "sugar"
        );
        String desc = candy.getDetailedDescription();
        assertThat(desc).contains("щільний").contains("apple");
    }

    @Test
    @DisplayName("MarmaladeCandy: getDetailedDescription м'який без покриття")
    void testMarmaladeCandyDescriptionNotGelified() {
        MarmaladeCandy candy = new MarmaladeCandy(
                "Мармелад", "Рошен", 30.0, 65.0, 290.0, "cherry", 2.0, false, null
        );
        String desc = candy.getDetailedDescription();
        assertThat(desc).contains("м'який").contains("без покриття");
    }

    @Test
    @DisplayName("MarmaladeCandy: calculatePrice з покриттям і желюванням")
    void testMarmaladeCandyCalculatePrice() {
        MarmaladeCandy candy = new MarmaladeCandy(
                "Мармелад", "Рошен", 10.0, 65.0, 290.0, "apple", 10.0, true, "sugar"
        );
        Double price = candy.calculatePrice();
        // 0.45*10 + (10/100)*4 + 1.5 + 1.0 = 4.5 + 0.4 + 1.5 + 1.0 = 7.4
        assertThat(price).isEqualTo(7.4);
    }

    @Test
    @DisplayName("MarmaladeCandy: calculatePrice без покриття і без желювання")
    void testMarmaladeCandyCalculatePriceMinimal() {
        MarmaladeCandy candy = new MarmaladeCandy(
                "Мармелад", "Рошен", 10.0, 65.0, 290.0, "apple", 10.0, false, null
        );
        Double price = candy.calculatePrice();
        // 0.45*10 + (10/100)*4 + 0 + 0 = 4.5 + 0.4 = 4.9
        assertThat(price).isEqualTo(4.9);
    }

    // ─── Gift.sortSweetsByParameter (CALORIES та TOTAL_CALORIES) ─────────────

    @Test
    @DisplayName("Gift: сортування за калорійністю")
    void testGiftSortByCalories() {
        Gift gift = new Gift(1L, "Test Gift", 5000.0, new java.util.ArrayList<>(), null, null);
        ChocolateCandy high = new ChocolateCandy("High", "B", 10.0, 30.0, 600.0, 70.0, "dark", null);
        HardCandy low  = new HardCandy("Low", "B", 10.0, 80.0, 350.0, "mint", 5, null);
        gift.addSweet(high);
        gift.addSweet(low);

        var sorted = gift.sortSweetsByParameter(Gift.SortBy.CALORIES);
        assertThat(sorted.get(0).getCalories()).isLessThan(sorted.get(1).getCalories());
    }

    @Test
    @DisplayName("Gift: сортування за загальними калоріями")
    void testGiftSortByTotalCalories() {
        Gift gift = new Gift(1L, "Test Gift", 5000.0, new java.util.ArrayList<>(), null, null);
        ChocolateCandy c1 = new ChocolateCandy("Heavy", "B", 100.0, 30.0, 560.0, 70.0, "dark", null);
        HardCandy c2 = new HardCandy("Light", "B", 5.0, 80.0, 390.0, "mint", 5, null);
        gift.addSweet(c1);
        gift.addSweet(c2);

        var sorted = gift.sortSweetsByParameter(Gift.SortBy.TOTAL_CALORIES);
        assertThat(sorted.get(0).calculateTotalCalories())
                .isLessThan(sorted.get(1).calculateTotalCalories());
    }

    @Test
    @DisplayName("Gift: removeSweetAt видаляє за індексом")
    void testGiftRemoveSweetAt() {
        Gift gift = new Gift(1L, "Test Gift", 5000.0, new java.util.ArrayList<>(), null, null);
        ChocolateCandy c = new ChocolateCandy("Choc", "B", 10.0, 30.0, 500.0, 60.0, "dark", null);
        gift.addSweet(c);
        assertThat(gift.getSweetCount()).isEqualTo(1);
        gift.removeSweetAt(0);
        assertThat(gift.getSweetCount()).isEqualTo(0);
    }

    @Test
    @DisplayName("Gift: removeSweetAt за невірним індексом нічого не робить")
    void testGiftRemoveSweetAtInvalidIndex() {
        Gift gift = new Gift(1L, "Test Gift", 5000.0, new java.util.ArrayList<>(), null, null);
        gift.removeSweetAt(-1);
        gift.removeSweetAt(100);
        assertThat(gift.getSweetCount()).isEqualTo(0);
    }

    @Test
    @DisplayName("Gift: findSweetsByCalorieRange кидає виняток при невірному діапазоні")
    void testGiftFindByCalorieRangeInvalid() {
        Gift gift = new Gift(1L, "Test Gift", 5000.0, new java.util.ArrayList<>(), null, null);
        assertThatThrownBy(() -> gift.findSweetsByCalorieRange(500.0, 100.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Min calories cannot be greater than max calories");
    }

    @Test
    @DisplayName("Gift: findSweetsBySugarRange кидає виняток при null значеннях")
    void testGiftFindBySugarRangeNullValues() {
        Gift gift = new Gift(1L, "Test Gift", 5000.0, new java.util.ArrayList<>(), null, null);
        assertThatThrownBy(() -> gift.findSweetsBySugarRange(null, 50.0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ─── Додаткові тести Gift ─────────────────────────────────────────────────

    @Test
    @DisplayName("Gift: isEmpty повертає true коли порожньо")
    void testGiftIsEmpty() {
        Gift gift = new Gift(1L, "Test", 5000.0, new java.util.ArrayList<>(), null, null);
        assertThat(gift.isEmpty()).isTrue();
        gift.addSweet(new ChocolateCandy("C", "B", 10.0, 30.0, 500.0, 60.0, "dark", null));
        assertThat(gift.isEmpty()).isFalse();
    }

    @Test
    @DisplayName("Gift: canAccommodate перевіряє вагу")
    void testGiftCanAccommodate() {
        Gift gift = new Gift(1L, "Test", 100.0, new java.util.ArrayList<>(), null, null);
        assertThat(gift.canAccommodate(100.0)).isTrue();
        assertThat(gift.canAccommodate(101.0)).isFalse();
    }

    @Test
    @DisplayName("Gift: clearSweets очищає список")
    void testGiftClearSweets() {
        Gift gift = new Gift(1L, "Test", 5000.0, new java.util.ArrayList<>(), null, null);
        gift.addSweet(new ChocolateCandy("C", "B", 10.0, 30.0, 500.0, 60.0, "dark", null));
        assertThat(gift.getSweetCount()).isEqualTo(1);
        gift.clearSweets();
        assertThat(gift.getSweetCount()).isEqualTo(0);
        assertThat(gift.isEmpty()).isTrue();
    }

    @Test
    @DisplayName("Gift: getSweetsByType повертає цукерки відповідного типу")
    void testGiftGetSweetsByType() {
        Gift gift = new Gift(1L, "Test", 5000.0, new java.util.ArrayList<>(), null, null);
        ChocolateCandy choc = new ChocolateCandy("C", "B", 10.0, 30.0, 500.0, 60.0, "dark", null);
        HardCandy hard = new HardCandy("H", "B", 8.0, 90.0, 390.0, "mint", 5, null);
        gift.addSweet(choc);
        gift.addSweet(hard);

        var result = gift.getSweetsByType("CHOCOLATE");
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(choc);
    }

    @Test
    @DisplayName("Gift: getSweetsByType кидає виняток при null типі")
    void testGiftGetSweetsByTypeNull() {
        Gift gift = new Gift(1L, "Test", 5000.0, new java.util.ArrayList<>(), null, null);
        assertThatThrownBy(() -> gift.getSweetsByType(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Candy type cannot be null or empty");
    }

    @Test
    @DisplayName("Gift: toString містить назву та вагу")
    void testGiftToString() {
        Gift gift = new Gift(1L, "MyGift", 500.0, new java.util.ArrayList<>(), null, null);
        String str = gift.toString();
        assertThat(str).contains("MyGift").contains("500");
    }

    @Test
    @DisplayName("Gift: calculateAverageCalories повертає 0 для порожнього подарунка")
    void testGiftAverageCaloriesEmpty() {
        Gift gift = new Gift(1L, "Test", 5000.0, new java.util.ArrayList<>(), null, null);
        assertThat(gift.calculateAverageCalories()).isEqualTo(0.0);
    }

    @Test
    @DisplayName("Gift: getSweetsByType кидає виняток при порожньому типі")
    void testGiftGetSweetsByTypeEmpty() {
        Gift gift = new Gift(1L, "Test", 5000.0, new java.util.ArrayList<>(), null, null);
        assertThatThrownBy(() -> gift.getSweetsByType(""))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Gift: removeSweet повертає false якщо цукерка не в списку")
    void testGiftRemoveSweetNotPresent() {
        Gift gift = new Gift(1L, "Test", 5000.0, new java.util.ArrayList<>(), null, null);
        ChocolateCandy c = new ChocolateCandy("C", "B", 10.0, 30.0, 500.0, 60.0, "dark", null);
        boolean result = gift.removeSweet(c);
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Gift: addSweet повертає false при нульовій вазі == maxWeight вже набрані")
    void testGiftAddSweetExactlyFull() {
        Gift gift = new Gift(1L, "Test", 10.0, new java.util.ArrayList<>(), null, null);
        ChocolateCandy c1 = new ChocolateCandy("C1", "B", 10.0, 30.0, 500.0, 60.0, "dark", null);
        ChocolateCandy c2 = new ChocolateCandy("C2", "B", 1.0, 30.0, 500.0, 60.0, "dark", null);
        gift.addSweet(c1); // тепер вага == maxWeight
        boolean result = gift.addSweet(c2);
        assertThat(result).isFalse();
    }

    // ─── NougatCandy – null поля ──────────────────────────────────────────────

    @Test
    @DisplayName("NougatCandy: calculatePrice з null milkPercentage покриває гілку null")
    void testNougatCandyNullMilk() {
        NougatCandy candy = new NougatCandy("N", "B", 10.0, 30.0, 400.0, null, 15.0, "almond", "chocolate");
        Double price = candy.calculatePrice();
        assertThat(price).isGreaterThan(0.0);
    }

    @Test
    @DisplayName("NougatCandy: calculatePrice з null nutPercentage покриває гілку null")
    void testNougatCandyNullNut() {
        NougatCandy candy = new NougatCandy("N", "B", 10.0, 30.0, 400.0, 20.0, null, "almond", "chocolate");
        Double price = candy.calculatePrice();
        assertThat(price).isGreaterThan(0.0);
    }

    @Test
    @DisplayName("NougatCandy: calculatePrice з порожнім coating покриває гілку isEmpty")
    void testNougatCandyEmptyCoating() {
        NougatCandy candy = new NougatCandy("N", "B", 10.0, 30.0, 400.0, 20.0, 15.0, "almond", "");
        Double price = candy.calculatePrice();
        assertThat(price).isGreaterThanOrEqualTo(0.0);
    }

    // ─── MarmaladeCandy – null поля ────────────────────────────────────────���─

    @Test
    @DisplayName("MarmaladeCandy: calculatePrice з null pectinPercentage покриває гілку null")
    void testMarmaladeCandyNullPectin() {
        MarmaladeCandy candy = new MarmaladeCandy("M", "B", 10.0, 30.0, 400.0, "berry", null, false, "sugar");
        Double price = candy.calculatePrice();
        assertThat(price).isGreaterThanOrEqualTo(0.0);
    }

    @Test
    @DisplayName("MarmaladeCandy: calculatePrice з порожнім coating покриває гілку isEmpty")
    void testMarmaladeCandyEmptyCoating() {
        MarmaladeCandy candy = new MarmaladeCandy("M", "B", 10.0, 30.0, 400.0, "berry", 5.0, false, "");
        Double price = candy.calculatePrice();
        assertThat(price).isGreaterThanOrEqualTo(0.0);
    }

    // ─── HardCandy – порожній shape ───────────────────────────────────────────

    @Test
    @DisplayName("HardCandy: calculatePrice з порожнім shape покриває гілку isEmpty")
    void testHardCandyEmptyShape() {
        HardCandy candy = new HardCandy("H", "B", 10.0, 80.0, 390.0, "mint", 5, "");
        Double price = candy.calculatePrice();
        assertThat(price).isEqualTo(3.0); // 0.3 * 10 + 0.0 (empty shape → no premium)
    }
}
