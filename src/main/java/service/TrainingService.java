package service;

import dao.TraineeDao;
import dao.TrainerDao;
import dao.TrainingDao;
import model.Training;
import model.TrainingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TrainingService {

    private static final Logger logger = LoggerFactory.getLogger(TrainingService.class);

    private TrainingDao trainingDao;
    private TraineeDao traineeDao;
    private TrainerDao trainerDao;
    private TrainingTypeService trainingTypeService;

    @Autowired
    public void setTrainingDao(TrainingDao trainingDao) {
        this.trainingDao = trainingDao;
    }

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    @Autowired
    public void setTrainingTypeService(TrainingTypeService trainingTypeService) {
        this.trainingTypeService = trainingTypeService;
    }

    /**
     * Validates the input parameters for creating a training session.
     * @param traineeId Trainee ID
     * @param trainerId Trainer ID
     * @param trainingName Training Name
     * @param trainingType Training Type
     * @param trainingDate Training Date
     * @param trainingDuration Training Duration in minutes
     * @return void
     */
    public Training createTraining(Long traineeId, Long trainerId, String trainingName,
                                   String trainingTypeName, LocalDate trainingDate, Integer trainingDuration) {
        logger.info("Creating training session: {} for trainee ID: {} and trainer ID: {}",
                trainingName, traineeId, trainerId);

        validateTrainingInput(traineeId, trainerId, trainingName, trainingTypeName, trainingDate, trainingDuration);

        // Verify trainee exists
        if(traineeDao.findById(traineeId).isEmpty()) {
            logger.error("Trainee with ID: {} was not found", traineeId);
            throw new IllegalArgumentException("Trainee not found with ID: " + traineeId);
        }

        // Verify trainer exists
        if (trainerDao.findById(trainerId).isEmpty()) {
            logger.error("Trainer with ID: {} was not found", trainerId);
            throw new IllegalArgumentException("Trainer not found with ID: " + trainerId);
        }

        // Get or create training type
        TrainingType trainingType = trainingTypeService.getTrainingTypeByName(trainingTypeName)
                .orElseGet(() -> trainingTypeService.createTrainingType(trainingTypeName));

        // Create Training object
        Training training = new Training(null, traineeId, trainerId, trainingName,
                trainingType, trainingDate, trainingDuration);

        // Save training
        Training savedTraining = trainingDao.create(training);

        logger.info("Training session created successfully with ID: {}", savedTraining.getId());
        return savedTraining;
    }

    /**
     * Get training by ID
     * @param trainingId training ID
     * @return Optional containing Training if found
     */
    public Optional<Training> getTrainingById(Long trainingId) {
        logger.info("Retrieving training session with ID: {}", trainingId);
        return trainingDao.findById(trainingId);
    }

    /**
     * Get all training sessions
     * @return List of all Trainings
     */
    public List<Training> getAllTrainings() {
        logger.debug("Retrieving all training sessions");
        return trainingDao.findAll();
    }

    /**
     * Get training sessions by trainee ID
     * @param traineeId trainee ID
     * @return List of Trainings for the given trainee ID
     */
    public List<Training> getTrainingsByTraineeId(Long traineeId) {
        logger.debug("Retrieving training sessions for trainee ID: {}", traineeId);
        return trainingDao.findByTraineeId(traineeId);
    }

    /**
     * Get training sessions by trainer ID
     * @param trainerId trainer ID
     * @return List of Trainings for the given trainer ID
     */
    public List<Training> getTrainingsByTrainerId(Long trainerId) {
        logger.debug("Retrieving training sessions for trainer ID: {}", trainerId);
        return trainingDao.findByTrainerId(trainerId);
    }

    /**
     * Get trainee trainings with optional filters
     *
     * @param traineeUsername trainee username
     * @param periodFrom start date filter (optional)
     * @param periodTo end date filter (optional)
     * @param trainerName trainer name filter (optional)
     * @param trainingType training type filter (optional)
     * @return filtered list of trainings
     */
    public List<Training> getTraineeTrainings(String traineeUsername, LocalDate periodFrom,
                                               LocalDate periodTo, String trainerName, String trainingType) {
        logger.info("Getting trainings for trainee: {} with filters", traineeUsername);
        return trainingDao.findTraineeTrainings(traineeUsername, periodFrom, periodTo, trainerName, trainingType);
    }

    /**
     * Get trainer trainings with optional filters
     *
     * @param trainerUsername trainer username
     * @param periodFrom start date filter (optional)
     * @param periodTo end date filter (optional)
     * @param traineeName trainee name filter (optional)
     * @return filtered list of trainings
     */
    public List<Training> getTrainerTrainings(String trainerUsername, LocalDate periodFrom,
                                               LocalDate periodTo, String traineeName) {
        logger.info("Getting trainings for trainer: {} with filters", trainerUsername);
        return trainingDao.findTrainerTrainings(trainerUsername, periodFrom, periodTo, traineeName);
    }

    /**
     * Create training by usernames
     *
     * @param traineeUsername trainee username
     * @param trainerUsername trainer username
     * @param trainingName training name
     * @param trainingDate training date
     * @param trainingDuration training duration in minutes
     * @return created training
     */
    public Training createTrainingByUsernames(String traineeUsername, String trainerUsername,
                                               String trainingName, LocalDate trainingDate,
                                               Integer trainingDuration) {
        logger.info("Creating training: {} for trainee: {} with trainer: {}",
                trainingName, traineeUsername, trainerUsername);

        var trainee = traineeDao.findByUsername(traineeUsername)
                .orElseThrow(() -> new IllegalArgumentException("Trainee not found: " + traineeUsername));

        var trainer = trainerDao.findByUsername(trainerUsername)
                .orElseThrow(() -> new IllegalArgumentException("Trainer not found: " + trainerUsername));

        // Use trainer's specialization as training type
        String trainingTypeName = trainer.getSpecialization();
        TrainingType trainingType = trainingTypeService.getTrainingTypeByName(trainingTypeName)
                .orElseGet(() -> trainingTypeService.createTrainingType(trainingTypeName));

        Training training = new Training(null, trainee.getId(), trainer.getId(), trainingName,
                trainingType, trainingDate, trainingDuration);

        Training savedTraining = trainingDao.create(training);
        logger.info("Training created successfully with ID: {}", savedTraining.getId());
        return savedTraining;
    }

    /**
     * Validate training input parameters
     */
    private void validateTrainingInput(Long traineeId, Long trainerId, String trainingName,
                                       String trainingTypeName, LocalDate trainingDate, Integer trainingDuration) {
        if (traineeId == null || trainerId == null) {
            logger.error("Trainee ID and Trainer ID must not be null");
            throw new IllegalArgumentException("Trainee ID and Trainer ID must not be null");
        }
        if (trainingName == null || trainingName.isBlank()) {
            logger.error("Training name must not be null or blank");
            throw new IllegalArgumentException("Training name must not be null or blank");
        }
        if (trainingTypeName == null || trainingTypeName.isBlank()) {
            logger.error("Training type name must not be null or blank");
            throw new IllegalArgumentException("Training type name must not be null or blank");
        }
        if (trainingDate == null || trainingDate.isBefore(LocalDate.now())) {
            logger.error("Training date must not be null or in the past");
            throw new IllegalArgumentException("Training date must not be null or in the past");
        }
        if (trainingDuration == null || trainingDuration <= 0) {
            logger.error("Training duration must be a positive integer");
            throw new IllegalArgumentException("Training duration must be a positive integer");
        }
    }
}
