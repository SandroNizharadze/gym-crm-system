package dao.impl;

import dao.TrainingTypeDao;
import model.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import storage.Storage;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of TrainingTypeDao using in-memory storage
 */
@Repository
public class TrainingTypeDaoImpl implements TrainingTypeDao {
    
    private static final Logger logger = LoggerFactory.getLogger(TrainingTypeDaoImpl.class);
    
    private Storage storage;
    
    @Autowired
    public void setStorage(Storage storage) {
        this.storage = storage;
    }
    
    @Override
    public TrainingType create(TrainingType trainingType) {
        logger.info("Creating training type: {}", trainingType.getTrainingTypeName());
        storage.saveTrainingType(trainingType);
        logger.debug("Training type created with ID: {}", trainingType.getId());
        return trainingType;
    }
    
    @Override
    public Optional<TrainingType> findById(Long id) {
        logger.debug("Finding training type with ID: {}", id);
        TrainingType trainingType = storage.getTrainingType(id);
        return Optional.ofNullable(trainingType);
    }
    
    @Override
    public Optional<TrainingType> findByName(String name) {
        logger.debug("Finding training type with name: {}", name);
        return storage.getTrainingTypeStorage().values().stream()
                .filter(type -> name.equals(type.getTrainingTypeName()))
                .findFirst();
    }
    
    @Override
    public List<TrainingType> findAll() {
        logger.debug("Retrieving all training types");
        return List.copyOf(storage.getTrainingTypeStorage().values());
    }
}

