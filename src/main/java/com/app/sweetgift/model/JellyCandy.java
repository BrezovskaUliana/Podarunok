package com.app.sweetgift.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;

/**
 * Конкретна реалізація Sweet: Желейна цукерка
 */
@Entity
@Table(name = "jelly_candy")
@DiscriminatorValue("JELLY_CANDY")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class JellyCandy extends Sweet {
    
    @Column(name = "gelatin_percentage", nullable = false)
    private Double gelatinPercentage; // відсоток желатину (%)
    
    @Column(name = "jell_type", nullable = false, length = 50)
    private String jellType; // фруктове, винне, кавове тощо
    
    @Column(name = "has_sugar_coating", nullable = false)
    private Boolean hasSugarCoating; // з цукровою посипкою або без
    
    @Column(name = "fruit_type", length = 100)
    private String fruitType; // суниця, малина, апельсин тощо
    
    public JellyCandy(String name, String manufacturer, Double weight, 
                      Double sugarContent, Double calories, Double gelatinPercentage, 
                      String jellType, Boolean hasSugarCoating, String fruitType) {
        super(null, name, manufacturer, weight, sugarContent, calories, "JELLY_CANDY", null);
        this.gelatinPercentage = gelatinPercentage;
        this.jellType = jellType;
        this.hasSugarCoating = hasSugarCoating;
        this.fruitType = fruitType;
    }
    
    @Override
    public String getDetailedDescription() {
        return String.format("%s - %s желе (%s), %.1f%% желатин, цукрова посипка: %s",
                getName(), fruitType != null ? fruitType : jellType, jellType,
                gelatinPercentage, hasSugarCoating ? "є" : "нема");
    }
    
    @Override
    public Double calculatePrice() {
        // Розрахунок ціни: базова ціна за грам + надбавка за желатин
        Double basePrice = 0.4; // грн за грам
        double gelatin = gelatinPercentage != null ? gelatinPercentage : 0.0;
        boolean coating = Boolean.TRUE.equals(hasSugarCoating);
        Double gelatinPremium = (gelatin / 100.0) * 5;
        Double sugarCoatingPremium = coating ? 1.5 : 0.0;
        return (basePrice * getWeight()) + gelatinPremium + sugarCoatingPremium;
    }
}
