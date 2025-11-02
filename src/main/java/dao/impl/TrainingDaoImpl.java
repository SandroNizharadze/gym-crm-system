package dao.impl;

import dao.TrainingDao;
import model.Training;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import storage.Storage;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class TrainingDaoImpl implements TrainingDao {

    private static final Logger logger = LoggerFactory.getLogger(TrainingDaoImpl.class);

    private Storage storage;

    @Autowired
    public void setStorage(Storage storage) {
        this.storage = storage;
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
}
