package com.app.sweetgift.service.impl;

import com.app.sweetgift.model.Sweet;
import com.app.sweetgift.repository.SweetRepository;
import com.app.sweetgift.repository.impl.SweetRepositoryImpl;
import com.app.sweetgift.service.SweetService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

/**
 * Реалізація SweetService
 */
public class SweetServiceImpl implements SweetService {
    private static final Logger logger = LoggerFactory.getLogger(SweetServiceImpl.class);
    private final SweetRepository sweetRepository;
    
    public SweetServiceImpl() {
        this.sweetRepository = new SweetRepositoryImpl();
    }
    
    public SweetServiceImpl(SweetRepository sweetRepository) {
        this.sweetRepository = sweetRepository;
    }
    
    @Override
    public List<Sweet> getAllSweets() {
        logger.debug("Отримання всіх цукерок");
        return sweetRepository.findAll();
    }
    
    @Override
    public Optional<Sweet> getSweetById(Long id) {
        logger.debug("Getting sweet by ID: {}", id);
        if (id == null || id <= 0) {
            logger.warn("Invalid sweet ID: {}", id);
            return Optional.empty();
        }
        return sweetRepository.findById(id);
    }
    
    @Override
    public Sweet createSweet(Sweet sweet) {
        if (sweet == null) {
            throw new IllegalArgumentException("Sweet cannot be null");
        }
        logger.info("Creating new sweet: {}", sweet.getName());
        validateSweet(sweet);
        return sweetRepository.save(sweet);
    }
    
    @Override
    public Sweet updateSweet(Sweet sweet) {
        logger.info("Updating sweet: {}", sweet.getId());
        if (sweet.getId() == null || sweet.getId() <= 0) {
            throw new IllegalArgumentException("Sweet ID cannot be null or zero for update");
        }
        validateSweet(sweet);
        
        if (!sweetRepository.exists(sweet.getId())) {
            throw new IllegalArgumentException("Sweet with ID " + sweet.getId() + " not found");
        }
        
        return sweetRepository.update(sweet);
    }
    
    @Override
    public boolean deleteSweet(Long id) {
        logger.info("Deleting sweet: {}", id);
        if (id == null || id <= 0) {
            logger.warn("Invalid sweet ID for deletion: {}", id);
            return false;
        }
        return sweetRepository.delete(id);
    }
    
    @Override
    public List<Sweet> findSweetsByType(String candyType) {
        logger.debug("Finding sweets by type: {}", candyType);
        if (candyType == null || candyType.isEmpty()) {
            logger.warn("Тип цукерки не може бути порожнім");
            return List.of();
        }
        return sweetRepository.findByCandyType(candyType);
    }
    
    @Override
    public List<Sweet> findSweetsBySugarRange(Double minSugar, Double maxSugar) {
        logger.debug("Finding sweets by sugar range: {}-{}", minSugar, maxSugar);
        if (minSugar == null || maxSugar == null || minSugar > maxSugar) {
            logger.warn("Invalid sugar range: {}-{}", minSugar, maxSugar);
            return List.of();
        }
        return sweetRepository.findBySugarContentRange(minSugar, maxSugar);
    }
    
    @Override
    public List<Sweet> findSweetsByCalorieRange(Double minCalories, Double maxCalories) {
        logger.debug("Finding sweets by calorie range: {}-{}", minCalories, maxCalories);
        if (minCalories == null || maxCalories == null || minCalories > maxCalories) {
            logger.warn("Invalid calorie range: {}-{}", minCalories, maxCalories);
            return List.of();
        }
        return sweetRepository.findByCalorieRange(minCalories, maxCalories);
    }
    
    @Override
    public List<Sweet> findSweetsByWeightRange(Double minWeight, Double maxWeight) {
        logger.debug("Finding sweets by weight range: {}-{}", minWeight, maxWeight);
        if (minWeight == null || maxWeight == null || minWeight > maxWeight) {
            logger.warn("Invalid weight range: {}-{}", minWeight, maxWeight);
            return List.of();
        }
        return sweetRepository.findByWeightRange(minWeight, maxWeight);
    }
    
    @Override
    public List<Sweet> findSweetsByManufacturer(String manufacturer) {
        logger.debug("Finding sweets by manufacturer: {}", manufacturer);
        if (manufacturer == null || manufacturer.isEmpty()) {
            logger.warn("Виробник не може бути порожнім");
            return List.of();
        }
        return sweetRepository.findByManufacturer(manufacturer);
    }
    
    @Override
    public long getTotalSweets() {
        long count = sweetRepository.count();
        logger.debug("Total sweets count: {}", count);
        return count;
    }
    
    @Override
    public void validateSweet(Sweet sweet) {
        if (sweet == null) {
            throw new IllegalArgumentException("Sweet cannot be null");
        }
        
        if (sweet.getName() == null || sweet.getName().isEmpty()) {
            throw new IllegalArgumentException("Sweet name cannot be null or empty");
        }
        
        if (sweet.getName().length() > 100) {
            throw new IllegalArgumentException("Sweet name cannot exceed 100 characters");
        }
        
        if (sweet.getManufacturer() == null || sweet.getManufacturer().isEmpty()) {
            throw new IllegalArgumentException("Виробник не може бути порожнім");
        }
        
        if (sweet.getWeight() == null || sweet.getWeight() <= 0) {
            throw new IllegalArgumentException("Weight must be greater than 0");
        }
        
        if (sweet.getWeight() > 10000) {
            throw new IllegalArgumentException("Weight cannot exceed 10000 grams");
        }
        
        if (sweet.getSugarContent() == null || sweet.getSugarContent() < 0 || sweet.getSugarContent() > 100) {
            throw new IllegalArgumentException("Sugar content must be between 0 and 100 percent");
        }
        
        if (sweet.getCalories() == null || sweet.getCalories() < 0) {
            throw new IllegalArgumentException("Calories cannot be negative");
        }
        
        if (sweet.getCandyType() == null || sweet.getCandyType().isEmpty()) {
            throw new IllegalArgumentException("Тип цукерки не може бути порожнім");
        }
        
        logger.debug("Sweet validation passed: {}", sweet.getName());
    }
}
