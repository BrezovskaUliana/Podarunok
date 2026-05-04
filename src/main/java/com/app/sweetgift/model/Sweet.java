package com.app.sweetgift.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.io.Serializable;

/**
 * Абстрактний базовий клас для всіх солодощів (цукерок).
 * Використовує стратегію JPA Inheritance JOINED для конкретних реалізацій.
 */
@Entity
@Table(name = "sweet")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "candy_type", discriminatorType = DiscriminatorType.STRING)
@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class Sweet implements Serializable {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(nullable = false, length = 100)
    private String manufacturer;
    
    @Column(nullable = false)
    private Double weight; // у грамах
    
    @Column(name = "sugar_content", nullable = false)
    private Double sugarContent; // відсоток (%)
    
    @Column(nullable = false)
    private Double calories; // у ккал на 100г
    
    @Column(name = "candy_type", nullable = false, length = 50, insertable = false, updatable = false)
    private String candyType; // шоколад, льодяник, желе, нуга, мармелад
    
    @Column(length = 255)
    private String description;
    
    /**
     * Абстрактний метод для отримання детального опису цукерки
     */
    public abstract String getDetailedDescription();
    
    /**
     * Абстрактний метод для розрахунку ціни на основі ваги та типу
     */
    public abstract Double calculatePrice();
    
    /**
     * Розрахувати загальну калорійність цієї цукерки
     * @return загальна калорійність на основі ваги
     */
    public Double calculateTotalCalories() {
        return (calories * weight) / 100.0;
    }
    
    /**
     * Отримати характеристику цукерки у вигляді рядка
     */
    public String getFormula() {
        return String.format("%s from %s (%.0fg, %.1f%% sugar, %.0f kcal/100g)",
                name, manufacturer, weight, sugarContent, calories);
    }
}
