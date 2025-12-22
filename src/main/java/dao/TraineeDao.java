package dao;

import model.Trainee;
import model.Trainer;

import java.util.List;
import java.util.Optional;

public interface TraineeDao {
    /**
     * Create a new trainee
     * @param trainee the trainee to create
     * @return the created trainee with generated ID
     */
    Trainee create(Trainee trainee);

    /**
     * Update an existing trainee
     * @param trainee the trainee to update
     * @return the updated trainee
     */
    Trainee update(Trainee trainee);

    /**
     * Delete a trainee by username (hard delete with cascade) - Requirement 13
     * @param username the trainee username
     * @return true if deleted, false if not found
     */
    boolean deleteByUsername(String username);

    /**
     * Delete a trainee by ID
     * @param id the trainee ID
     * @return true if deleted, false if not found
     */
    boolean delete(Long id);

    /**
     * Find a trainee by ID
     * @param id the trainee ID
     * @return Optional containing the trainee if found
     */
    Optional<Trainee> findById(Long id);

    /**
     * Find a trainee by username
     * @param username the trainee's username
     * @return Optional containing the trainee if found
     */
    Optional<Trainee> findByUsername(String username);

    /**
     * Get all trainees
     * @return list of all trainees
     */
    List<Trainee> findAll();

    /**
     * Get trainers not assigned to a trainee - Requirement 17
     * @param username the trainee's username
     * @return list of unassigned trainers
     */
    List<Trainer> findUnassignedTrainers(String username);

    /**
     * Update trainee's trainer list - Requirement 18
     * @param traineeUsername the trainee's username
     * @param trainerUsernames list of trainer usernames to assign
     */
    void updateTrainersList(String traineeUsername, List<String> trainerUsernames);

    /**
     * Lightweight existence check used for health indicators.
     *
     * @return true if at least one trainee record exists, false otherwise
     */
    boolean existsAny();
}
