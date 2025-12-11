package dao.impl;

import dao.TraineeDao;
import dao.TrainerDao;
import dao.TrainingDao;
import model.Trainee;
import model.Trainer;
import model.Training;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import storage.Storage;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class TrainingDaoImpl implements TrainingDao {

    private static final Logger logger = LoggerFactory.getLogger(TrainingDaoImpl.class);

    private Storage storage;
    private TraineeDao traineeDao;
    private TrainerDao trainerDao;

    @Autowired
    public void setStorage(Storage storage) {
        this.storage = storage;
    }

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    // Helper methods to get Trainee/Trainer from Training
    private Optional<Trainee> getTraineeForTraining(Training t) {
        return t.getTraineeId() != null ? traineeDao.findById(t.getTraineeId()) : Optional.empty();
    }

    private Optional<Trainer> getTrainerForTraining(Training t) {
        return t.getTrainerId() != null ? trainerDao.findById(t.getTrainerId()) : Optional.empty();
    }

    @Override
    public Training create(Training training) {
        logger.info("Creating training between trainee ID: {} and trainer ID: {}",
                training.getTraineeId(), training.getTrainerId());
        storage.saveTraining(training);
        logger.debug("Training created with ID: {}", training.getId());
        return training;
    }

    @Override
    public Optional<Training> findById(Long id) {
        logger.info("Finding training with ID: {}", id);
        Training training = storage.getTraining(id);
        return Optional.ofNullable(training);
    }

    @Override
    public List<Training> findAll() {
        logger.info("Retrieving all trainings");
        return List.copyOf(storage.getTrainingStorage().values());
    }

    @Override
    public List<Training> findByTraineeId(Long traineeId) {
        logger.debug("Finding trainings for trainee ID: {}", traineeId);

        return storage.getTrainingStorage().values().stream()
                .filter(training -> traineeId.equals(training.getTraineeId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Training> findByTrainerId(Long trainerId) {
        logger.debug("Finding trainings for trainer ID: {}", trainerId);

        return storage.getTrainingStorage().values().stream()
                .filter(training -> trainerId.equals(training.getTrainerId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Training> findTraineeTrainings(String traineeUsername, LocalDate periodFrom,
                                                LocalDate periodTo, String trainerName, String trainingType) {
        logger.debug("Finding trainings for trainee: {} with filters", traineeUsername);

        return storage.getTrainingStorage().values().stream()
                .filter(t -> {
                    Optional<Trainee> trainee = getTraineeForTraining(t);
                    return trainee.isPresent() && traineeUsername.equals(trainee.get().getUsername());
                })
                .filter(t -> periodFrom == null || !t.getTrainingDate().isBefore(periodFrom))
                .filter(t -> periodTo == null || !t.getTrainingDate().isAfter(periodTo))
                .filter(t -> {
                    if (trainerName == null || trainerName.isBlank()) return true;
                    Optional<Trainer> trainer = getTrainerForTraining(t);
                    if (trainer.isEmpty()) return false;
                    String fullName = trainer.get().getFirstName() + " " + trainer.get().getLastName();
                    return fullName.toLowerCase().contains(trainerName.toLowerCase());
                })
                .filter(t -> trainingType == null || trainingType.isBlank() ||
                        (t.getTrainingType() != null &&
                                t.getTrainingType().getTrainingTypeName().equalsIgnoreCase(trainingType)))
                .collect(Collectors.toList());
    }

    @Override
    public List<Training> findTrainerTrainings(String trainerUsername, LocalDate periodFrom,
                                                LocalDate periodTo, String traineeName) {
        logger.debug("Finding trainings for trainer: {} with filters", trainerUsername);

        return storage.getTrainingStorage().values().stream()
                .filter(t -> {
                    Optional<Trainer> trainer = getTrainerForTraining(t);
                    return trainer.isPresent() && trainerUsername.equals(trainer.get().getUsername());
                })
                .filter(t -> periodFrom == null || !t.getTrainingDate().isBefore(periodFrom))
                .filter(t -> periodTo == null || !t.getTrainingDate().isAfter(periodTo))
                .filter(t -> {
                    if (traineeName == null || traineeName.isBlank()) return true;
                    Optional<Trainee> trainee = getTraineeForTraining(t);
                    if (trainee.isEmpty()) return false;
                    String fullName = trainee.get().getFirstName() + " " + trainee.get().getLastName();
                    return fullName.toLowerCase().contains(traineeName.toLowerCase());
                })
                .collect(Collectors.toList());
    }
}
