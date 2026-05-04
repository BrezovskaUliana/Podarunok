package com.app.sweetgift.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;

/**
 * Конкретна реалізація Sweet: Нуга
 */
@Entity
@Table(name = "nougat_candy")
@DiscriminatorValue("NOUGAT_CANDY")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class NougatCandy extends Sweet {
    
    @Column(name = "milk_percentage", nullable = false)
    private Double milkPercentage; // відсоток молока (%)
    
    @Column(name = "nut_percentage", nullable = false)
    private Double nutPercentage; // відсоток горіхів (%)
    
    @Column(name = "nut_type", nullable = false, length = 50)
    private String nutType; // мигдаль, фундук, арахіс, волоський горіх тощо
    
    @Column(length = 50)
    private String coating; // шоколад, карамель, без покриття тощо
    
    public NougatCandy(String name, String manufacturer, Double weight, 
                       Double sugarContent, Double calories, Double milkPercentage, 
                       Double nutPercentage, String nutType, String coating) {
        super(null, name, manufacturer, weight, sugarContent, calories, "NOUGAT_CANDY", null);
        this.milkPercentage = milkPercentage;
        this.nutPercentage = nutPercentage;
        this.nutType = nutType;
        this.coating = coating;
    }
    
    @Override
    public String getDetailedDescription() {
        return String.format("%s - нуга з %s%% молока та %s%% %s, покриття: %s",
                getName(), milkPercentage.intValue(), nutPercentage.intValue(),
                nutType, coating != null ? coating : "без покриття");
    }
    
    @Override
    public Double calculatePrice() {
        // Розрахунок ціни: базова ціна за грам + надбавка за молоко/горіхи
        Double basePrice = 0.6; // грн за грам
        double milk = milkPercentage != null ? milkPercentage : 0.0;
        double nut  = nutPercentage  != null ? nutPercentage  : 0.0;
        Double milkPremium    = (milk / 100.0) * 3;
        Double nutPremium     = (nut  / 100.0) * 5;
        Double coatingPremium = (coating != null && !coating.isEmpty()) ? 2.0 : 0.0;
        return (basePrice * getWeight()) + milkPremium + nutPremium + coatingPremium;
    }
}
