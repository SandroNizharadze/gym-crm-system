package facade;

import model.Trainee;
import model.Trainer;
import model.Training;
import service.TraineeService;
import service.TrainerService;
import service.TrainingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Facade providing unified access to all Gym CRM services
 * Uses constructor-based injection as per task requirements
 */
@Component
public class GymFacade {

    private static final Logger logger = LoggerFactory.getLogger(GymFacade.class);

    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    // Constructor-based injection as per task requirements
    public GymFacade(TraineeService traineeService,
                     TrainerService trainerService,
                     TrainingService trainingService) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
        logger.info("GymFacade initialized with all services");
    }

    // ==================== Trainee Operations ====================

    public Trainee createTrainee(String firstName, String lastName, LocalDate dateOfBirth,
                                 String address, Boolean isActive) {
        logger.info("Facade: Creating trainee {} {}", firstName, lastName);
        return traineeService.createTrainee(firstName, lastName, dateOfBirth, address, isActive);
    }

    public Trainee updateTrainee(Long id, String firstName, String lastName, LocalDate dateOfBirth,
                                 String address, Boolean isActive) {
        logger.info("Facade: Updating trainee with ID: {}", id);
        return traineeService.updateTrainee(id, firstName, lastName, dateOfBirth, address, isActive);
    }

    public boolean deleteTrainee(Long id) {
        logger.info("Facade: Deleting trainee with ID: {}", id);
        return traineeService.deleteTrainee(id);
    }

    public Optional<Trainee> getTrainee(Long id) {
        return traineeService.getTraineeById(id);
    }

    public Optional<Trainee> getTraineeByUsername(String username) {
        return traineeService.getTraineeByUsername(username);
    }

    public List<Trainee> getAllTrainees() {
        return traineeService.getAllTrainees();
    }

    // ==================== Trainer Operations ====================

    public Trainer createTrainer(String firstName, String lastName, String specialization, Boolean isActive) {
        logger.info("Facade: Creating trainer {} {}", firstName, lastName);
        return trainerService.createTrainer(firstName, lastName, specialization, isActive);
    }

    public Trainer updateTrainer(Long id, String firstName, String lastName,
                                 String specialization, Boolean isActive) {
        logger.info("Facade: Updating trainer with ID: {}", id);
        return trainerService.updateTrainer(id, firstName, lastName, specialization, isActive);
    }

    public Optional<Trainer> getTrainer(Long id) {
        return trainerService.getTrainerById(id);
    }

    public Optional<Trainer> getTrainerByUsername(String username) {
        return trainerService.getTrainerByUsername(username);
    }

    public List<Trainer> getAllTrainers() {
        return trainerService.getAllTrainers();
    }

    // ==================== Training Operations ====================

    public Training createTraining(Long traineeId, Long trainerId, String trainingName,
                                   String trainingType, LocalDate trainingDate, Integer trainingDuration) {
        logger.info("Facade: Creating training {} for trainee {} and trainer {}",
                trainingName, traineeId, trainerId);
        return trainingService.createTraining(traineeId, trainerId, trainingName,
                trainingType, trainingDate, trainingDuration);
    }

    public Optional<Training> getTraining(Long id) {
        return trainingService.getTrainingById(id);
    }

    public List<Training> getAllTrainings() {
        return trainingService.getAllTrainings();
    }

    public List<Training> getTrainingsByTrainee(Long traineeId) {
        return trainingService.getTrainingsByTraineeId(traineeId);
    }

    public List<Training> getTrainingsByTrainer(Long trainerId) {
        return trainingService.getTrainingsByTrainerId(trainerId);
    }
}