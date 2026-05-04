package com.app.sweetgift.dto;

import com.app.sweetgift.model.Sweet;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для відображення цукерки у таблиці JavaFX UI.
 * Містить усі поля, потрібні для відображення в таблицях та формах.
 */
@Data
@NoArgsConstructor
public class SweetDTO {

    private Long id;
    private String name;
    private String manufacturer;
    private String candyType;
    private Double weight;
    private Double sugarContent;
    private Double calories;
    private Double price;
    private String description;

    /**
     * Конструктор з моделі Sweet.
     * Розраховує ціну через calculatePrice() абстрактного методу.
     *
     * @param sweet модель цукерки
     */
    public SweetDTO(Sweet sweet) {
        this.id = sweet.getId();
        this.name = sweet.getName();
        this.manufacturer = sweet.getManufacturer();
        this.candyType = translateCandyType(sweet.getCandyType());
        this.weight = sweet.getWeight();
        this.sugarContent = sweet.getSugarContent();
        this.calories = sweet.getCalories();
        this.price = sweet.calculatePrice();
        this.description = sweet.getDescription();
    }

    /**
     * Перекласти внутрішній тип цукерки на українську назву для UI.
     *
     * @param candyType внутрішній тип (CHOCOLATE, HARD_CANDY тощо)
     * @return українська назва типу
     */
    private String translateCandyType(String candyType) {
        if (candyType == null) return "Невідомо";
        return switch (candyType) {
            case "CHOCOLATE"       -> "Шоколадна";
            case "HARD_CANDY"      -> "Льодяник";
            case "JELLY_CANDY"     -> "Желейна";
            case "NOUGAT_CANDY"    -> "Нуга";
            case "MARMALADE_CANDY" -> "Мармелад";
            default                -> candyType;
        };
    }
}
