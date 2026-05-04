package com.app.sweetgift.service.impl;

import com.app.sweetgift.model.Gift;
import com.app.sweetgift.model.Sweet;
import com.app.sweetgift.repository.GiftRepository;
import com.app.sweetgift.repository.SweetRepository;
import com.app.sweetgift.repository.impl.GiftRepositoryImpl;
import com.app.sweetgift.repository.impl.SweetRepositoryImpl;
import com.app.sweetgift.service.GiftService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

/**
 * Реалізація GiftService
 */
public class GiftServiceImpl implements GiftService {
    private static final Logger logger = LoggerFactory.getLogger(GiftServiceImpl.class);
    private final GiftRepository giftRepository;
    private final SweetRepository sweetRepository;
    
    public GiftServiceImpl() {
        this.giftRepository = new GiftRepositoryImpl();
        this.sweetRepository = new SweetRepositoryImpl();
    }
    
    public GiftServiceImpl(GiftRepository giftRepository, SweetRepository sweetRepository) {
        this.giftRepository = giftRepository;
        this.sweetRepository = sweetRepository;
    }
    
    @Override
    public List<Gift> getAllGifts() {
        logger.debug("Отримання всіх подарунків");
        return giftRepository.findAll();
    }
    
    @Override
    public Optional<Gift> getGiftById(Long id) {
        logger.debug("Getting gift by ID: {}", id);
        if (id == null || id <= 0) {
            logger.warn("Invalid gift ID: {}", id);
            return Optional.empty();
        }
        return giftRepository.findById(id);
    }
    
    @Override
    public Gift createGift(Gift gift) {
        if (gift == null) {
            throw new IllegalArgumentException("Gift cannot be null");
        }
        logger.info("Creating new gift: {}", gift.getGiftName());
        validateGift(gift);
        return giftRepository.save(gift);
    }
    
    @Override
    public Gift updateGift(Gift gift) {
        logger.info("Updating gift: {}", gift.getId());
        if (gift.getId() == null || gift.getId() <= 0) {
            throw new IllegalArgumentException("Gift ID cannot be null or zero for update");
        }
        validateGift(gift);
        
        if (!giftRepository.exists(gift.getId())) {
            throw new IllegalArgumentException("Gift with ID " + gift.getId() + " not found");
        }
        
        return giftRepository.update(gift);
    }
    
    @Override
    public boolean deleteGift(Long id) {
        logger.info("Deleting gift: {}", id);
        if (id == null || id <= 0) {
            logger.warn("Invalid gift ID for deletion: {}", id);
            return false;
        }
        return giftRepository.delete(id);
    }
    
    @Override
    public boolean addSweetToGift(Long giftId, Long sweetId) {
        logger.info("Adding sweet {} to gift {}", sweetId, giftId);
        
        if (giftId == null || giftId <= 0 || sweetId == null || sweetId <= 0) {
            logger.warn("Invalid gift or sweet ID");
            return false;
        }
        
        if (!canAddSweet(giftId, sweetId)) {
            logger.warn("Sweet {} cannot fit in gift {}", sweetId, giftId);
            return false;
        }
        
        return giftRepository.addSweetToGift(giftId, sweetId);
    }
    
    @Override
    public boolean removeSweetFromGift(Long giftId, Long sweetId) {
        logger.info("Removing sweet {} from gift {}", sweetId, giftId);
        
        if (giftId == null || giftId <= 0 || sweetId == null || sweetId <= 0) {
            logger.warn("Invalid gift or sweet ID");
            return false;
        }
        
        return giftRepository.removeSweetFromGift(giftId, sweetId);
    }
    
    @Override
    public List<Sweet> getGiftSweets(Long giftId) {
        logger.debug("Getting sweets for gift: {}", giftId);
        if (giftId == null || giftId <= 0) {
            logger.warn("Invalid gift ID: {}", giftId);
            return List.of();
        }
        return giftRepository.getGiftSweets(giftId);
    }
    
    @Override
    public Optional<Gift> getGiftWithSweets(Long giftId) {
        logger.debug("Getting gift with sweets: {}", giftId);
        if (giftId == null || giftId <= 0) {
            logger.warn("Invalid gift ID: {}", giftId);
            return Optional.empty();
        }
        return giftRepository.findGiftWithSweets(giftId);
    }
    
    @Override
    public Double calculateGiftWeight(Long giftId) {
        logger.debug("Calculating weight for gift: {}", giftId);
        Optional<Gift> giftOpt = getGiftWithSweets(giftId);
        if (giftOpt.isEmpty()) {
            logger.warn("Gift not found: {}", giftId);
            return 0.0;
        }
        
        Double weight = giftOpt.get().calculateTotalWeight();
        logger.debug("Загальна вага подарунка {}: {} г", giftId, weight);
        return weight;
    }
    
    @Override
    public List<Sweet> sortGiftSweets(Long giftId, Gift.SortBy sortBy) {
        logger.info("Sorting gift {} sweets by: {}", giftId, sortBy);
        Optional<Gift> giftOpt = getGiftWithSweets(giftId);
        if (giftOpt.isEmpty()) {
            logger.warn("Gift not found: {}", giftId);
            return List.of();
        }
        return giftOpt.get().sortSweetsByParameter(sortBy);
    }
    
    @Override
    public List<Sweet> findSweetsByCalorieRange(Long giftId, Double minCalories, Double maxCalories) {
        logger.info("Finding sweets in gift {} by calorie range: {}-{}", giftId, minCalories, maxCalories);
        Optional<Gift> giftOpt = getGiftWithSweets(giftId);
        if (giftOpt.isEmpty()) {
            logger.warn("Gift not found: {}", giftId);
            return List.of();
        }
        return giftOpt.get().findSweetsByCalorieRange(minCalories, maxCalories);
    }
    
    @Override
    public boolean clearGiftSweets(Long giftId) {
        logger.info("Clearing all sweets from gift: {}", giftId);
        if (giftId == null || giftId <= 0) {
            logger.warn("Invalid gift ID: {}", giftId);
            return false;
        }
        return giftRepository.clearGiftSweets(giftId);
    }
    
    @Override
    public long getTotalGifts() {
        long count = giftRepository.count();
        logger.debug("Total gifts count: {}", count);
        return count;
    }
    
    @Override
    public boolean canAddSweet(Long giftId, Long sweetId) {
        Optional<Gift> giftOpt = getGiftWithSweets(giftId);
        Optional<Sweet> sweetOpt = sweetRepository.findById(sweetId);
        
        if (giftOpt.isEmpty() || sweetOpt.isEmpty()) {
            return false;
        }
        
        Gift gift = giftOpt.get();
        Sweet sweet = sweetOpt.get();
        
        boolean canAdd = gift.canAccommodate(sweet.getWeight());
        logger.debug("Gift {} can add sweet {}: {}", giftId, sweetId, canAdd);
        return canAdd;
    }
    
    @Override
    public void validateGift(Gift gift) {
        if (gift == null) {
            throw new IllegalArgumentException("Gift cannot be null");
        }
        
        if (gift.getGiftName() == null || gift.getGiftName().isEmpty()) {
            throw new IllegalArgumentException("Gift name cannot be null or empty");
        }
        
        if (gift.getGiftName().length() > 100) {
            throw new IllegalArgumentException("Gift name cannot exceed 100 characters");
        }
        
        if (gift.getMaxWeight() == null || gift.getMaxWeight() <= 0) {
            throw new IllegalArgumentException("Max weight must be greater than 0");
        }
        
        if (gift.getMaxWeight() > 100000) {
            throw new IllegalArgumentException("Max weight cannot exceed 100000 grams");
        }
        
        if (gift.getSweets() != null) {
            Double totalWeight = gift.calculateTotalWeight();
            if (totalWeight > gift.getMaxWeight()) {
                throw new IllegalArgumentException("Total sweets weight exceeds gift max weight");
            }
        }
        
        logger.debug("Gift validation passed: {}", gift.getGiftName());
    }
}
