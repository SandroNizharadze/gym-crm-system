package dao.impl;

import dao.TrainingTypeDao;
import model.TrainingType;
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
 * Hibernate implementation of TrainingTypeDao.
 */
@Repository
@Transactional
public class TrainingTypeDaoImpl implements TrainingTypeDao {

    private static final Logger logger = LoggerFactory.getLogger(TrainingTypeDaoImpl.class);

    private final SessionFactory sessionFactory;

    @Autowired
    public TrainingTypeDaoImpl(@Lazy SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Optional<TrainingType> findById(Long id) {
        logger.debug("Finding training type with ID: {}", id);
        Session session = sessionFactory.getCurrentSession();
        TrainingType trainingType = session.get(TrainingType.class, id);
        return Optional.ofNullable(trainingType);
    }

    @Override
    public Optional<TrainingType> findByName(String name) {
        logger.debug("Finding training type with name: {}", name);
        Session session = sessionFactory.getCurrentSession();
        
        Query<TrainingType> query = session.createQuery(
                "SELECT t FROM TrainingType t WHERE t.trainingTypeName = :name", TrainingType.class);
        query.setParameter("name", name);
        
        return query.uniqueResultOptional();
    }

    @Override
    public List<TrainingType> findAll() {
        logger.debug("Retrieving all training types");
        Session session = sessionFactory.getCurrentSession();
        
        Query<TrainingType> query = session.createQuery("FROM TrainingType", TrainingType.class);
        return query.getResultList();
    }

    @Override
    public TrainingType create(TrainingType trainingType) {
        logger.info("Creating training type: {}", trainingType.getTrainingTypeName());
        Session session = sessionFactory.getCurrentSession();
        session.persist(trainingType);
        logger.debug("Training type created with ID: {}", trainingType.getId());
        return trainingType;
    }
}
