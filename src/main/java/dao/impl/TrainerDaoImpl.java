package dao.impl;

import dao.TrainerDao;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import model.Trainer;
import org.hibernate.Session;
import org.hibernate.query.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Hibernate implementation of TrainerDao.
 * Uses JPA EntityManager and unwraps Hibernate Session for native Hibernate queries.
 */
@Repository
@Transactional
public class TrainerDaoImpl implements TrainerDao {

    private static final Logger logger = LoggerFactory.getLogger(TrainerDaoImpl.class);

    @PersistenceContext
    private EntityManager entityManager;

    private Session getSession() {
        return entityManager.unwrap(Session.class);
    }

    @Override
    public Trainer create(Trainer trainer) {
        logger.info("Creating trainer: {}", trainer.getUsername());
        Session session = getSession();
        session.persist(trainer);
        logger.debug("Trainer created with ID: {}", trainer.getId());
        return trainer;
    }

    @Override
    public Trainer update(Trainer trainer) {
        logger.info("Updating trainer with ID: {}", trainer.getId());
        Session session = getSession();

        if (trainer.getId() == null) {
            logger.error("Trainer ID is null for update");
            throw new IllegalArgumentException("Trainer ID cannot be null for update");
        }

        Trainer merged = session.merge(trainer);
        logger.debug("Trainer with ID: {} updated successfully", merged.getId());
        return merged;
    }

    @Override
    public boolean delete(Long id) {
        logger.info("Deleting trainer with ID: {}", id);
        Session session = getSession();

        Trainer trainer = session.get(Trainer.class, id);
        if (trainer == null) {
            logger.warn("Trainer with ID: {} not found for deletion", id);
            return false;
        }

        session.remove(trainer);
        logger.debug("Trainer with ID: {} deleted successfully", id);
        return true;
    }

    @Override
    public Optional<Trainer> findById(Long id) {
        logger.debug("Finding trainer with ID: {}", id);
        Session session = getSession();
        Trainer trainer = session.get(Trainer.class, id);
        return Optional.ofNullable(trainer);
    }

    @Override
    public Optional<Trainer> findByUsername(String username) {
        logger.debug("Finding trainer with username: {}", username);
        Session session = getSession();

        Query<Trainer> query = session.createQuery(
                "SELECT DISTINCT t FROM Trainer t LEFT JOIN FETCH t.trainees WHERE t.username = :username", Trainer.class);
        query.setParameter("username", username);

        return query.uniqueResultOptional();
    }

    @Override
    public List<Trainer> findAll() {
        logger.debug("Retrieving all trainers");
        Session session = getSession();

        Query<Trainer> query = session.createQuery("FROM Trainer", Trainer.class);
        return query.getResultList();
    }

    @Override
    public boolean existsAny() {
        logger.debug("Checking if any trainer records exist (lightweight ping)");
        Session session = getSession();
        Integer result = session.createQuery("SELECT 1 FROM Trainer", Integer.class)
                .setMaxResults(1)
                .uniqueResult();
        return result != null;
    }
}
