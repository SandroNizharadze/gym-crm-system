package service;

import dao.TraineeDao;
import dao.TrainerDao;
import dao.TrainingDao;
import model.Trainee;
import model.Trainer;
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
    private WorkloadClient workloadClient;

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

    @Autowired
    public void setWorkloadClient(WorkloadClient workloadClient) {
        this.workloadClient = workloadClient;
    }

    /**
     * Create training session
     *
     * @param traineeId        Trainee ID
     * @param trainerId        Trainer ID
     * @param trainingName     Training Name
     * @param trainingTypeName Training Type Name
     * @param trainingDate     Training Date
     * @param trainingDuration Training Duration in minutes
     * @return created Training
     */
    public Training createTraining(Long traineeId, Long trainerId, String trainingName,
            String trainingTypeName, LocalDate trainingDate, Integer trainingDuration) {
        logger.info("Creating training session: {} for trainee ID: {} and trainer ID: {}",
                trainingName, traineeId, trainerId);

        validateTrainingInput(traineeId, trainerId, trainingName, trainingTypeName, trainingDate, trainingDuration);

        // Get trainee
        Optional<Trainee> traineeOpt = traineeDao.findById(traineeId);
        if (traineeOpt.isEmpty()) {
            logger.error("Trainee with ID: {} was not found", traineeId);
            throw new IllegalArgumentException("Trainee not found with ID: " + traineeId);
        }

        // Get trainer
        Optional<Trainer> trainerOpt = trainerDao.findById(trainerId);
        if (trainerOpt.isEmpty()) {
            logger.error("Trainer with ID: {} was not found", trainerId);
            throw new IllegalArgumentException("Trainer not found with ID: " + trainerId);
        }

        // Get or create training type
        TrainingType trainingType = trainingTypeService.getTrainingTypeByName(trainingTypeName)
                .orElseGet(() -> trainingTypeService.createTrainingType(trainingTypeName));

        // Create Training object
        Training training = new Training(traineeOpt.get(), trainerOpt.get(), trainingName,
                trainingType, trainingDate, trainingDuration);

        // Save training
        Training savedTraining = trainingDao.create(training);

        logger.info("Training session created successfully with ID: {}", savedTraining.getId());
        return savedTraining;
    }

    /**
     * Get trainee trainings list with criteria
     *
     * @param traineeUsername  trainee's username
     * @param fromDate         start date (optional)
     * @param toDate           end date (optional)
     * @param trainerName      trainer name (optional)
     * @param trainingTypeName training type name (optional)
     * @return filtered list of trainings
     */
    public List<Training> getTraineeTrainings(String traineeUsername, LocalDate fromDate, LocalDate toDate,
            String trainerName, String trainingTypeName) {
        logger.info("Getting trainings for trainee: {} with filters", traineeUsername);

        return trainingDao.findTraineeTrainingsWithCriteria(
                traineeUsername, fromDate, toDate, trainerName, trainingTypeName);
    }

    /**
     * Get trainer trainings list with criteria
     *
     * @param trainerUsername trainer's username
     * @param fromDate        start date (optional)
     * @param toDate          end date (optional)
     * @param traineeName     trainee name (optional)
     * @return filtered list of trainings
     */
    public List<Training> getTrainerTrainings(String trainerUsername, LocalDate fromDate, LocalDate toDate,
            String traineeName) {
        logger.info("Getting trainings for trainer: {} with filters", trainerUsername);

        return trainingDao.findTrainerTrainingsWithCriteria(
                trainerUsername, fromDate, toDate, traineeName);
    }

    /**
     * Get training by ID
     * 
     * @param trainingId training ID
     * @return Optional containing Training if found
     */
    public Optional<Training> getTrainingById(Long trainingId) {
        logger.debug("Retrieving training session with ID: {}", trainingId);
        return trainingDao.findById(trainingId);
    }

    /**
     * Get all training sessions
     * 
     * @return List of all Trainings
     */
    public List<Training> getAllTrainings() {
        logger.debug("Retrieving all training sessions");
        return trainingDao.findAll();
    }

    /**
     * Get training sessions by trainee ID
     * 
     * @param traineeId trainee ID
     * @return List of Trainings for the given trainee ID
     */
    public List<Training> getTrainingsByTraineeId(Long traineeId) {
        logger.debug("Retrieving training sessions for trainee ID: {}", traineeId);
        return trainingDao.findByTraineeId(traineeId);
    }

    /**
     * Get training sessions by trainer ID
     * 
     * @param trainerId trainer ID
     * @return List of Trainings for the given trainer ID
     */
    public List<Training> getTrainingsByTrainerId(Long trainerId) {
        logger.debug("Retrieving training sessions for trainer ID: {}", trainerId);
        return trainingDao.findByTrainerId(trainerId);
    }

    /**
     * Create training by usernames
     *
     * @param traineeUsername  trainee username
     * @param trainerUsername  trainer username
     * @param trainingName     training name
     * @param trainingDate     training date
     * @param trainingDuration training duration in minutes
     * @return created training
     */
    public Training createTrainingByUsernames(String traineeUsername, String trainerUsername,
            String trainingName, LocalDate trainingDate,
            Integer trainingDuration) {
        logger.info("Creating training: {} for trainee: {} with trainer: {}",
                trainingName, traineeUsername, trainerUsername);

        Trainee trainee = traineeDao.findByUsername(traineeUsername)
                .orElseThrow(() -> new IllegalArgumentException("Trainee not found: " + traineeUsername));

        Trainer trainer = trainerDao.findByUsername(trainerUsername)
                .orElseThrow(() -> new IllegalArgumentException("Trainer not found: " + trainerUsername));

        // Use trainer's specialization as training type
        TrainingType trainingType = trainer.getSpecialization();

        Training training = new Training(trainee, trainer, trainingName,
                trainingType, trainingDate, trainingDuration);

        Training savedTraining = trainingDao.create(training);
        logger.info("Training created successfully with ID: {}", savedTraining.getId());

        // Notify workload service about the new training
        try {
            dto.request.WorkloadRequest workloadRequest = new dto.request.WorkloadRequest(
                    trainer.getUsername(),
                    trainer.getFirstName(),
                    trainer.getLastName(),
                    trainer.isActive(),
                    trainingDate,
                    trainingDuration,
                    "ADD"
            );
            workloadClient.sendWorkloadRequest(workloadRequest);
            logger.info("Workload service notified about new training for trainer: {}", trainerUsername);
        } catch (Exception e) {
            logger.error("Failed to notify workload service about new training. " +
                    "Training was saved but workload may be inconsistent.", e);
            // Don't fail the transaction - workload service failure shouldn't break training creation
        }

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
        if (trainingDate == null) {
            logger.error("Training date must not be null");
            throw new IllegalArgumentException("Training date must not be null");
        }
        if (trainingDuration == null || trainingDuration <= 0) {
            logger.error("Training duration must be a positive integer");
            throw new IllegalArgumentException("Training duration must be a positive integer");
        }
    }
}
