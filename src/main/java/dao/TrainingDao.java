package dao;

import model.Training;

import java.util.List;
import java.util.Optional;

public interface TrainingDao {
    /**
     * Create a new training
     * @param training the training to create
     * @return the created training with generated ID
     */
    Training create(Training training);

    /**
     * Find a training by ID
     * @param id the training ID
     * @return Optional containing training if found, null otherwise
     */
    Optional<Training> findById(Long id);

    /**
     * Get all trainings
     * @return list of all trainings
     */
    List<Training> findAll();

    /**
     * Find Trainings by Trainee ID
     * @param traineeId the trainee ID
     * @return list of trainings for the given trainee
     */
    List<Training> findByTraineeId(Long traineeId);

    /**
     * Find Trainings by Trainer ID
     * @param trainerId the trainer ID
     * @return list of trainings for the given trainer
     */
    List<Training> findByTrainerId(Long trainerId);

}
