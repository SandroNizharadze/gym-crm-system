package dao.impl;

import dao.TrainerDao;
import model.Trainer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import storage.Storage;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of TrainerDao using in-memory storage
 */
@Repository
public class TrainerDaoImpl implements TrainerDao {

    private static final Logger logger = LoggerFactory.getLogger(TrainerDaoImpl.class);

    private Storage storage;

    @Autowired
    public void setStorage(Storage storage) {
        this.storage = storage;
    }

    @Override
    public Trainer create(Trainer trainer) {
        logger.info("Creating trainer: {}", trainer.getUsername());
        storage.saveTrainer(trainer);
        logger.debug("Trainer created with ID: {}", trainer.getId());
        return trainer;
    }

    @Override
    public Trainer update(Trainer trainer) {
        logger.info("Updating trainer with ID: {}", trainer.getId());
        if (trainer.getId() == null || !storage.getTrainerStorage().containsKey(trainer.getId())) {
            logger.error("Trainer with ID: {} not found for update", trainer.getId());
            throw new IllegalArgumentException("Trainer not found with ID: " + trainer.getId());
        }

        storage.saveTrainer(trainer);
        logger.debug("Trainer with ID: {} updated successfully", trainer.getId());

        return trainer;
    }

    @Override
    public boolean delete(Long id) {
        logger.info("Deleting trainer with ID: {}", id);

        if (storage.getTrainer(id) == null) {
            logger.warn("Trainer with ID: {} not found for deletion", id);
            return false;
        }

        storage.deleteTrainer(id);
        logger.debug("Trainer with ID: {} deleted successfully", id);
        return true;
    }

    @Override
    public Optional<Trainer> findById(Long id) {
        logger.info("Finding trainer with ID: {}", id);
        Trainer trainer = storage.getTrainer(id);
        return Optional.ofNullable(trainer);
    }

    @Override
    public Optional<Trainer> findByUsername(String username) {
        logger.info("Finding trainer with username: {}", username);
        return storage.getTrainerStorage().values().stream()
                .filter(trainer -> username.equals(trainer.getUsername()))
                .findFirst();
    }

    @Override
    public List<Trainer> findAll() {
        logger.info("Finding all trainers");
        return List.copyOf(storage.getTrainerStorage().values());
    }
}
