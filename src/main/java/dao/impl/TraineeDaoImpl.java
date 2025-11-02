package dao.impl;

import dao.TraineeDao;
import model.Trainee;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import storage.Storage;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


/**
 * Implementation of TraineeDao using in-memory storage
 */
@Repository
public class TraineeDaoImpl implements TraineeDao {

    private static final Logger logger = LoggerFactory.getLogger(TraineeDaoImpl.class);

    private Storage storage;

    @Autowired
    public void setStorage(Storage storage) {
        this.storage = storage;
    }

    @Override
    public Trainee create(Trainee trainee) {
        logger.info("Creating trainee: {}", trainee.getUser().getUsername());
        storage.saveTrainee(trainee);
        logger.debug("Trainee created with ID: {}", trainee.getId());
        return trainee;
    }

    @Override
    public Trainee update(Trainee trainee) {
        logger.info("Updating trainee with ID: {}", trainee.getId());
        if (trainee.getId() == null || ! storage.getTraineeStorage().containsKey(trainee.getId())) {
            logger.error("Trainee with ID: {} not found for update", trainee.getId());
            throw new IllegalArgumentException("Trainee not found with ID: " + trainee.getId());
        }

        storage.saveTrainee(trainee);
        logger.debug("Trainee with ID: {} updated successfully", trainee.getId());

        return trainee;
    }

    @Override
    public boolean delete(Long id) {
        logger.info("Deleting trainee with ID: {}", id);

        if (storage.getTrainee(id) == null) {
            logger.warn("Trainee with ID: {} not found for deletion", id);
            return false;
        }

        storage.deleteTrainee(id);
        logger.debug("Trainee with ID: {} deleted successfully", id);
        return true;
    }

    @Override
    public Optional<Trainee> findById(Long id) {
        logger.debug("Finding trainee with ID: {}", id);
        Trainee trainee = storage.getTrainee(id);
        return Optional.ofNullable(trainee);
    }

    @Override
    public Optional<Trainee> findByUsername(String username) {
        logger.debug("Finding trainee with username: {}", username);

        return storage.getTraineeStorage().values().stream()
                .filter(trainee -> trainee.getUser() != null && username.equals(trainee.getUser().getUsername()))
                .findFirst();
    }

    @Override
    public List<Trainee> findAll() {
        logger.debug("Retrieving all trainees");
        return List.copyOf(storage.getTraineeStorage().values());
    }
}
