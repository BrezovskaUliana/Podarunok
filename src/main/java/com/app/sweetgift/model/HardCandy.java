package com.app.sweetgift.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;

/**
 * Конкретна реалізація Sweet: Льодяник (тверда цукерка)
 */
@Entity
@Table(name = "hard_candy")
@DiscriminatorValue("HARD_CANDY")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class HardCandy extends Sweet {
    
    @Column(nullable = false, length = 50)
    private String flavor; // лимон, малина, м'ята, апельсин тощо
    
    @Column(name = "hardness_level", nullable = false)
    private Integer hardnessLevel; // шкала 1-10
    
    @Column(length = 50)
    private String shape; // кругла, зірка, серце тощо
    
    public HardCandy(String name, String manufacturer, Double weight, 
                     Double sugarContent, Double calories, String flavor, 
                     Integer hardnessLevel, String shape) {
        super(null, name, manufacturer, weight, sugarContent, calories, "HARD_CANDY", null);
        this.flavor = flavor;
        this.hardnessLevel = hardnessLevel;
        this.shape = shape;
    }
    
    @Override
    public String getDetailedDescription() {
        return String.format("%s - %s льодяник, форма: %s, рівень твердості: %d",
                getName(), flavor, shape != null ? shape : "кругла", hardnessLevel);
    }
    
    @Override
    public Double calculatePrice() {
        // Розрахунок ціни: базова ціна за грам + надбавка за форму
        Double basePrice = 0.3; // грн за грам
        Double shapePremium = (shape != null && shape.length() > 0) ? 2.0 : 0.0;
        return (basePrice * getWeight()) + shapePremium;
    }
}
