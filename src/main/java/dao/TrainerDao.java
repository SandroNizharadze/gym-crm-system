package dao;

import model.Trainer;

import java.util.List;
import java.util.Optional;

public interface TrainerDao {
    /**
     * Create a new trainer
     * @param trainer the trainer to create
     * @return the created trainer with generated ID
     */
    Trainer create(Trainer trainer);

    /**
     * Update an existing trainer
     * @param trainer the trainer to update
     * @return the updated trainer
     */
    Trainer update(Trainer trainer);

    /**
     * Delete a trainer by ID
     * @param id the trainer ID
     * @return true if deleted, false if not found
     */
    boolean delete(Long id);


    /**
     * Find a trainer by ID
     * @param id the trainer ID
     * @return Optional containing the trainer if found
     */
    Optional<Trainer> findById(Long id);

    /**
     * Find a trainer by username
     * @param username the trainer's username
     * @return Optional containing the trainer if found
     */
    Optional<Trainer> findByUsername(String username);

    /**
     * Get all trainers
     * @return list of all trainers
     */
    List<Trainer> findAll();

    /**
     * Lightweight existence check used for health indicators.
     *
     * @return true if at least one trainer record exists, false otherwise
     */
    boolean existsAny();
}
