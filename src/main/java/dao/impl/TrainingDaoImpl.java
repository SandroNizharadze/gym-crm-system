package dao.impl;

import dao.TrainingDao;
import model.Training;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Hibernate implementation of TrainingDao
 */
@Repository
@Transactional
public class TrainingDaoImpl implements TrainingDao {

    private static final Logger logger = LoggerFactory.getLogger(TrainingDaoImpl.class);

    private final SessionFactory sessionFactory;

    @Autowired
    public TrainingDaoImpl(@Lazy SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Training create(Training training) {
        logger.info("Creating training: {} between trainee ID: {} and trainer ID: {}",
                training.getTrainingName(), training.getTraineeId(), training.getTrainerId());
        Session session = sessionFactory.getCurrentSession();
        session.persist(training);
        logger.debug("Training created with ID: {}", training.getId());
        return training;
    }

    @Override
    public Optional<Training> findById(Long id) {
        logger.debug("Finding training with ID: {}", id);
        Session session = sessionFactory.getCurrentSession();
        Training training = session.get(Training.class, id);
        return Optional.ofNullable(training);
    }

    @Override
    public List<Training> findAll() {
        logger.debug("Retrieving all trainings");
        Session session = sessionFactory.getCurrentSession();
        
        Query<Training> query = session.createQuery("FROM Training", Training.class);
        return query.getResultList();
    }

    @Override
    public List<Training> findByTraineeId(Long traineeId) {
        logger.debug("Finding trainings for trainee ID: {}", traineeId);
        Session session = sessionFactory.getCurrentSession();
        
        Query<Training> query = session.createQuery(
                "SELECT t FROM Training t WHERE t.trainee.id = :traineeId", Training.class);
        query.setParameter("traineeId", traineeId);
        
        return query.getResultList();
    }

    @Override
    public List<Training> findByTrainerId(Long trainerId) {
        logger.debug("Finding trainings for trainer ID: {}", trainerId);
        Session session = sessionFactory.getCurrentSession();
        
        Query<Training> query = session.createQuery(
                "SELECT t FROM Training t WHERE t.trainer.id = :trainerId", Training.class);
        query.setParameter("trainerId", trainerId);
        
        return query.getResultList();
    }

    @Override
    public List<Training> findTraineeTrainingsWithCriteria(
            String traineeUsername,
            LocalDate fromDate,
            LocalDate toDate,
            String trainerName,
            String trainingTypeName) {
        
        logger.debug("Finding trainings for trainee: {} with filters", traineeUsername);
        Session session = sessionFactory.getCurrentSession();
        
        StringBuilder hql = new StringBuilder(
                "SELECT t FROM Training t " +
                "JOIN t.trainee trainee " +
                "JOIN t.trainer trainer " +
                "JOIN t.trainingType type " +
                "WHERE trainee.username = :traineeUsername");
        
        if (fromDate != null) {
            hql.append(" AND t.trainingDate >= :fromDate");
        }
        if (toDate != null) {
            hql.append(" AND t.trainingDate <= :toDate");
        }
        if (trainerName != null && !trainerName.isBlank()) {
            hql.append(" AND (trainer.firstName LIKE :trainerName OR trainer.lastName LIKE :trainerName)");
        }
        if (trainingTypeName != null && !trainingTypeName.isBlank()) {
            hql.append(" AND type.trainingTypeName = :trainingTypeName");
        }
        
        Query<Training> query = session.createQuery(hql.toString(), Training.class);
        query.setParameter("traineeUsername", traineeUsername);
        
        if (fromDate != null) {
            query.setParameter("fromDate", fromDate);
        }
        if (toDate != null) {
            query.setParameter("toDate", toDate);
        }
        if (trainerName != null && !trainerName.isBlank()) {
            query.setParameter("trainerName", "%" + trainerName + "%");
        }
        if (trainingTypeName != null && !trainingTypeName.isBlank()) {
            query.setParameter("trainingTypeName", trainingTypeName);
        }
        
        List<Training> result = query.getResultList();
        logger.debug("Found {} trainings matching criteria", result.size());
        return result;
    }

    @Override
    public List<Training> findTrainerTrainingsWithCriteria(
            String trainerUsername,
            LocalDate fromDate,
            LocalDate toDate,
            String traineeName) {
        
        logger.debug("Finding trainings for trainer: {} with filters", trainerUsername);
        Session session = sessionFactory.getCurrentSession();
        
        StringBuilder hql = new StringBuilder(
                "SELECT t FROM Training t " +
                "JOIN t.trainer trainer " +
                "JOIN t.trainee trainee " +
                "WHERE trainer.username = :trainerUsername");
        
        if (fromDate != null) {
            hql.append(" AND t.trainingDate >= :fromDate");
        }
        if (toDate != null) {
            hql.append(" AND t.trainingDate <= :toDate");
        }
        if (traineeName != null && !traineeName.isBlank()) {
            hql.append(" AND (trainee.firstName LIKE :traineeName OR trainee.lastName LIKE :traineeName)");
        }
        
        Query<Training> query = session.createQuery(hql.toString(), Training.class);
        query.setParameter("trainerUsername", trainerUsername);
        
        if (fromDate != null) {
            query.setParameter("fromDate", fromDate);
        }
        if (toDate != null) {
            query.setParameter("toDate", toDate);
        }
        if (traineeName != null && !traineeName.isBlank()) {
            query.setParameter("traineeName", "%" + traineeName + "%");
        }
        
        List<Training> result = query.getResultList();
        logger.debug("Found {} trainings matching criteria", result.size());
        return result;
    }
}
