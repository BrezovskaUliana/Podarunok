package com.app.sweetgift.dto;

import com.app.sweetgift.model.Gift;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для відображення подарунка у таблиці JavaFX UI.
 * Містить усі поля, потрібні для відображення в таблицях та формах.
 */
@Data
@NoArgsConstructor
public class GiftDTO {

    private Long id;
    private String giftName;
    private Double maxWeight;
    private Double currentWeight;
    private Integer sweetCount;
    private String status;

    /**
     * Конструктор з моделі Gift.
     * Розраховує поточну вагу та визначає статус заповненості.
     *
     * @param gift модель подарунка
     */
    public GiftDTO(Gift gift) {
        this.id = gift.getId();
        this.giftName = gift.getGiftName();
        this.maxWeight = gift.getMaxWeight();
        this.currentWeight = gift.calculateTotalWeight();
        this.sweetCount = gift.getSweetCount();
        this.status = resolveStatus(this.currentWeight, this.maxWeight);
    }

    /**
     * Визначити статус подарунка залежно від заповненості.
     *
     * @param current поточна вага
     * @param max     максимальна вага
     * @return рядок статусу
     */
    private String resolveStatus(Double current, Double max) {
        if (max == null || max == 0) return "Невідомо";
        double ratio = current / max;
        if (ratio >= 1.0) return "Повний";
        if (ratio >= 0.8) return "Майже повний";
        return "Доступний";
    }
}
