package dao.impl;

import dao.TrainingTypeDao;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import model.TrainingType;
import org.hibernate.Session;
import org.hibernate.query.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Hibernate implementation of TrainingTypeDao.
 * Uses JPA EntityManager and unwraps Hibernate Session for native Hibernate queries.
 */
@Repository
@Transactional
public class TrainingTypeDaoImpl implements TrainingTypeDao {

    private static final Logger logger = LoggerFactory.getLogger(TrainingTypeDaoImpl.class);

    @PersistenceContext
    private EntityManager entityManager;

    private Session getSession() {
        return entityManager.unwrap(Session.class);
    }

    @Override
    public Optional<TrainingType> findById(Long id) {
        logger.debug("Finding training type with ID: {}", id);
        Session session = getSession();
        TrainingType trainingType = session.get(TrainingType.class, id);
        return Optional.ofNullable(trainingType);
    }

    @Override
    public Optional<TrainingType> findByName(String name) {
        logger.debug("Finding training type with name: {}", name);
        Session session = getSession();
        
        Query<TrainingType> query = session.createQuery(
                "SELECT t FROM TrainingType t WHERE t.trainingTypeName = :name", TrainingType.class);
        query.setParameter("name", name);
        
        return query.uniqueResultOptional();
    }

    @Override
    public List<TrainingType> findAll() {
        logger.debug("Retrieving all training types");
        Session session = getSession();
        
        Query<TrainingType> query = session.createQuery("FROM TrainingType", TrainingType.class);
        return query.getResultList();
    }

    @Override
    public TrainingType create(TrainingType trainingType) {
        logger.info("Creating training type: {}", trainingType.getTrainingTypeName());
        Session session = getSession();
        session.persist(trainingType);
        logger.debug("Training type created with ID: {}", trainingType.getId());
        return trainingType;
    }
}
