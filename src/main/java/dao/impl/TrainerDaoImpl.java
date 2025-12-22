package dao.impl;

import dao.TrainerDao;
import model.Trainer;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Hibernate implementation of TrainerDao
 */
@Repository
@Transactional
public class TrainerDaoImpl implements TrainerDao {

    private static final Logger logger = LoggerFactory.getLogger(TrainerDaoImpl.class);

    private final SessionFactory sessionFactory;

    @Autowired
    public TrainerDaoImpl(@Lazy SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Trainer create(Trainer trainer) {
        logger.info("Creating trainer: {}", trainer.getUsername());
        Session session = sessionFactory.getCurrentSession();
        session.persist(trainer);
        logger.debug("Trainer created with ID: {}", trainer.getId());
        return trainer;
    }

    @Override
    public Trainer update(Trainer trainer) {
        logger.info("Updating trainer with ID: {}", trainer.getId());
        Session session = sessionFactory.getCurrentSession();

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
        Session session = sessionFactory.getCurrentSession();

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
        Session session = sessionFactory.getCurrentSession();
        Trainer trainer = session.get(Trainer.class, id);
        return Optional.ofNullable(trainer);
    }

    @Override
    public Optional<Trainer> findByUsername(String username) {
        logger.debug("Finding trainer with username: {}", username);
        Session session = sessionFactory.getCurrentSession();

        Query<Trainer> query = session.createQuery(
                "SELECT t FROM Trainer t WHERE t.username = :username", Trainer.class);
        query.setParameter("username", username);

        return query.uniqueResultOptional();
    }

    @Override
    public List<Trainer> findAll() {
        logger.debug("Retrieving all trainers");
        Session session = sessionFactory.getCurrentSession();

        Query<Trainer> query = session.createQuery("FROM Trainer", Trainer.class);
        return query.getResultList();
    }

    @Override
    public boolean existsAny() {
        logger.debug("Checking if any trainer records exist (lightweight ping)");
        Session session = sessionFactory.getCurrentSession();
        Integer result = session.createQuery("SELECT 1 FROM Trainer", Integer.class)
                .setMaxResults(1)
                .uniqueResult();
        return result != null;
    }
}
