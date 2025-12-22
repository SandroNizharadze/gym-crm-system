package dao.impl;

import dao.TraineeDao;
import model.Trainee;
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
 * Hibernate implementation of TraineeDao
 */
@Repository
@Transactional
public class TraineeDaoImpl implements TraineeDao {

    private static final Logger logger = LoggerFactory.getLogger(TraineeDaoImpl.class);

    private final SessionFactory sessionFactory;

    @Autowired
    public TraineeDaoImpl(@Lazy SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Trainee create(Trainee trainee) {
        logger.info("Creating trainee: {}", trainee.getUsername());
        Session session = sessionFactory.getCurrentSession();
        session.persist(trainee);
        logger.debug("Trainee created with ID: {}", trainee.getId());
        return trainee;
    }

    @Override
    public Trainee update(Trainee trainee) {
        logger.info("Updating trainee with ID: {}", trainee.getId());
        Session session = sessionFactory.getCurrentSession();
        
        if (trainee.getId() == null) {
            logger.error("Trainee ID is null for update");
            throw new IllegalArgumentException("Trainee ID cannot be null for update");
        }
        
        Trainee merged = session.merge(trainee);
        logger.debug("Trainee with ID: {} updated successfully", merged.getId());
        return merged;
    }

    @Override
    public boolean delete(Long id) {
        logger.info("Deleting trainee with ID: {}", id);
        Session session = sessionFactory.getCurrentSession();
        
        Trainee trainee = session.get(Trainee.class, id);
        if (trainee == null) {
            logger.warn("Trainee with ID: {} not found for deletion", id);
            return false;
        }
        
        session.remove(trainee);
        logger.debug("Trainee with ID: {} deleted successfully (cascade)", id);
        return true;
    }

    @Override
    public boolean deleteByUsername(String username) {
        logger.info("Deleting trainee with username: {}", username);
        Session session = sessionFactory.getCurrentSession();
        
        Optional<Trainee> traineeOpt = findByUsername(username);
        if (traineeOpt.isEmpty()) {
            logger.warn("Trainee with username: {} not found for deletion", username);
            return false;
        }
        
        Trainee trainee = traineeOpt.get();
        session.remove(trainee);
        logger.debug("Trainee with username: {} deleted successfully (cascade)", username);
        return true;
    }

    @Override
    public Optional<Trainee> findById(Long id) {
        logger.debug("Finding trainee with ID: {}", id);
        Session session = sessionFactory.getCurrentSession();
        Trainee trainee = session.get(Trainee.class, id);
        return Optional.ofNullable(trainee);
    }

    @Override
    public Optional<Trainee> findByUsername(String username) {
        logger.debug("Finding trainee with username: {}", username);
        Session session = sessionFactory.getCurrentSession();
        
        Query<Trainee> query = session.createQuery(
                "SELECT t FROM Trainee t WHERE t.username = :username", Trainee.class);
        query.setParameter("username", username);
        
        return query.uniqueResultOptional();
    }

    @Override
    public List<Trainee> findAll() {
        logger.debug("Retrieving all trainees");
        Session session = sessionFactory.getCurrentSession();
        
        Query<Trainee> query = session.createQuery("FROM Trainee", Trainee.class);
        return query.getResultList();
    }

    @Override
    public List<Trainer> findUnassignedTrainers(String username) {
        logger.debug("Finding unassigned trainers for trainee: {}", username);
        Session session = sessionFactory.getCurrentSession();
        
        String hql = "SELECT tr FROM Trainer tr WHERE tr NOT IN " +
                "(SELECT DISTINCT trainer FROM Trainee t JOIN t.trainers trainer WHERE t.username = :username)";
        
        Query<Trainer> query = session.createQuery(hql, Trainer.class);
        query.setParameter("username", username);
        
        return query.getResultList();
    }

    @Override
    public void updateTrainersList(String traineeUsername, List<String> trainerUsernames) {
        logger.info("Updating trainers list for trainee: {}", traineeUsername);
        Session session = sessionFactory.getCurrentSession();
        
        Optional<Trainee> traineeOpt = findByUsername(traineeUsername);
        if (traineeOpt.isEmpty()) {
            logger.error("Trainee with username: {} not found", traineeUsername);
            throw new IllegalArgumentException("Trainee not found: " + traineeUsername);
        }
        
        Trainee trainee = traineeOpt.get();
        
        // Clear existing trainers
        trainee.getTrainers().clear();
        
        // Add new trainers
        for (String trainerUsername : trainerUsernames) {
            Query<Trainer> query = session.createQuery(
                    "SELECT t FROM Trainer t WHERE t.username = :username", Trainer.class);
            query.setParameter("username", trainerUsername);
            
            Optional<Trainer> trainerOpt = query.uniqueResultOptional();
            if (trainerOpt.isPresent()) {
                trainee.addTrainer(trainerOpt.get());
            } else {
                logger.warn("Trainer with username: {} not found, skipping", trainerUsername);
            }
        }
        
        session.merge(trainee);
        logger.debug("Updated trainers list for trainee: {}", traineeUsername);
    }

    @Override
    public boolean existsAny() {
        logger.debug("Checking if any trainee records exist (lightweight ping)");
        Session session = sessionFactory.getCurrentSession();
        Integer result = session.createQuery("SELECT 1 FROM Trainee", Integer.class)
                .setMaxResults(1)
                .uniqueResult();
        return result != null;
    }
}
