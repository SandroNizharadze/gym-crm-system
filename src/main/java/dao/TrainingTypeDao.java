package dao;

import model.TrainingType;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for TrainingType entity.
 * TrainingType is a lookup table with constant values.
 */
public interface TrainingTypeDao {

    /**
     * Find a training type by ID
     * 
     * @param id the training type ID
     * @return Optional containing the training type if found
     */
    Optional<TrainingType> findById(Long id);

    /**
     * Find a training type by name
     * 
     * @param name the training type name
     * @return Optional containing the training type if found
     */
    Optional<TrainingType> findByName(String name);

    /**
     * Get all training types
     * 
     * @return list of all training types
     */
    List<TrainingType> findAll();

    /**
     * Create a new training type
     * Note: This should rarely be used as training types are constants
     * 
     * @param trainingType the training type to create
     * @return the created training type
     */
    TrainingType create(TrainingType trainingType);
}
