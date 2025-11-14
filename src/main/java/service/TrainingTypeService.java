package service;

import dao.TrainingTypeDao;
import model.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service class for managing TrainingType operations
 */
@Service
public class TrainingTypeService {
    
    private static final Logger logger = LoggerFactory.getLogger(TrainingTypeService.class);
    
    private TrainingTypeDao trainingTypeDao;
    
    @Autowired
    public void setTrainingTypeDao(TrainingTypeDao trainingTypeDao) {
        this.trainingTypeDao = trainingTypeDao;
    }
    
    /**
     * Get training type by ID
     * @param id training type ID
     * @return Optional containing TrainingType if found
     */
    public Optional<TrainingType> getTrainingTypeById(Long id) {
        logger.debug("Retrieving training type with ID: {}", id);
        return trainingTypeDao.findById(id);
    }
    
    /**
     * Get training type by name
     * @param name training type name
     * @return Optional containing TrainingType if found
     */
    public Optional<TrainingType> getTrainingTypeByName(String name) {
        logger.debug("Retrieving training type with name: {}", name);
        return trainingTypeDao.findByName(name);
    }
    
    /**
     * Get all training types
     * @return list of all training types
     */
    public List<TrainingType> getAllTrainingTypes() {
        logger.debug("Retrieving all training types");
        return trainingTypeDao.findAll();
    }
    
    /**
     * Create a new training type
     * @param name training type name
     * @return created TrainingType
     */
    public TrainingType createTrainingType(String name) {
        logger.info("Creating training type: {}", name);
        
        // Check if already exists
        Optional<TrainingType> existing = trainingTypeDao.findByName(name);
        if (existing.isPresent()) {
            logger.warn("Training type already exists: {}", name);
            return existing.get();
        }
        
        TrainingType trainingType = new TrainingType();
        trainingType.setTrainingTypeName(name);
        
        TrainingType created = trainingTypeDao.create(trainingType);
        logger.info("Training type created with ID: {}", created.getId());
        
        return created;
    }
}

