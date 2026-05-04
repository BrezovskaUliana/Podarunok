package com.app.sweetgift.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;

/**
 * Конкретна реалізація Sweet: Шоколадна цукерка
 */
@Entity
@Table(name = "chocolate_candy")
@DiscriminatorValue("CHOCOLATE")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class ChocolateCandy extends Sweet {
    
    @Column(name = "cocoa_percentage", nullable = false)
    private Double cocoaPercentage; // відсоток какао (%)
    
    @Column(name = "chocolate_type", nullable = false, length = 50)
    private String chocolateType; // чорний, молочний, білий
    
    @Column(name = "filling_type", length = 100)
    private String fillingType; // карамель, горіхи, фруктове тощо
    
    public ChocolateCandy(String name, String manufacturer, Double weight, 
                         Double sugarContent, Double calories, Double cocoaPercentage, 
                         String chocolateType, String fillingType) {
        super(null, name, manufacturer, weight, sugarContent, calories, "CHOCOLATE", null);
        this.cocoaPercentage = cocoaPercentage;
        this.chocolateType = chocolateType;
        this.fillingType = fillingType;
    }
    
    @Override
    public String getDetailedDescription() {
        return String.format("%s - %s шоколад з %s%% какао, начинка: %s",
                getName(), chocolateType, cocoaPercentage, fillingType != null ? fillingType : "без");
    }
    
    @Override
    public Double calculatePrice() {
        // Розрахунок ціни: базова ціна за грам + надбавка за какао
        Double basePrice = 0.5; // грн за грам
        double cocoa = cocoaPercentage != null ? cocoaPercentage : 0.0;
        Double cocoaPremium = (cocoa / 100.0) * 10; // надбавка за % какао
        return (basePrice * getWeight()) + cocoaPremium;
    }
}
