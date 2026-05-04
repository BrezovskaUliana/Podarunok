package com.app.sweetgift.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;

/**
 * Конкретна реалізація Sweet: Мармелад
 */
@Entity
@Table(name = "marmalade_candy")
@DiscriminatorValue("MARMALADE_CANDY")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class MarmaladeCandy extends Sweet {
    
    @Column(name = "fruit_base", nullable = false, length = 50)
    private String fruitBase; // яблуко, апельсин, суниця, малина тощо
    
    @Column(name = "pectin_percentage", nullable = false)
    private Double pectinPercentage; // відсоток пектину (%)
    
    @Column(name = "is_gelified", nullable = false)
    private Boolean isGelified; // чи желований або рідко-начинений
    
    @Column(length = 50)
    private String coating; // цукрова пудра, шоколад, без покриття тощо
    
    public MarmaladeCandy(String name, String manufacturer, Double weight, 
                          Double sugarContent, Double calories, String fruitBase, 
                          Double pectinPercentage, Boolean isGelified, String coating) {
        super(null, name, manufacturer, weight, sugarContent, calories, "MARMALADE_CANDY", null);
        this.fruitBase = fruitBase;
        this.pectinPercentage = pectinPercentage;
        this.isGelified = isGelified;
        this.coating = coating;
    }
    
    @Override
    public String getDetailedDescription() {
        return String.format("%s - %s мармелад (%s консистенція), %.1f%% пектин, %s покриття",
                getName(), fruitBase, isGelified ? "щільний" : "м'який",
                pectinPercentage, coating != null ? coating : "без покриття");
    }
    
    @Override
    public Double calculatePrice() {
        // Розрахунок ціни: базова ціна за грам + надбавка за пектин/покриття
        Double basePrice = 0.45; // грн за грам
        double pectin = pectinPercentage != null ? pectinPercentage : 0.0;
        boolean gel   = Boolean.TRUE.equals(isGelified);
        Double pectinPremium       = (pectin / 100.0) * 4;
        Double coatingPremium      = (coating != null && !coating.isEmpty()) ? 1.5 : 0.0;
        Double gelificationPremium = gel ? 1.0 : 0.0;
        return (basePrice * getWeight()) + pectinPremium + coatingPremium + gelificationPremium;
    }
}
