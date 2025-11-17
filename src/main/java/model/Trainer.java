package model;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.HashSet;
import java.util.Set;

/**
 * Trainer entity representing gym instructors/coaches.
 * Extends User entity using JOINED inheritance strategy.
 */

@Entity
@Table(name = "trainer")

@Getter
@Setter
@ToString(callSuper = true, exclude = {"trainings", "trainees"})
@EqualsAndHashCode(callSuper = true, exclude = {"trainings", "trainees"})
public class Trainer extends User {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "specialization_id", nullable = false)
    private TrainingType specialization;

    @OneToMany(mappedBy = "trainer", fetch = FetchType.LAZY)
    private Set<Training> trainings = new HashSet<>();

    @ManyToMany(mappedBy = "trainers", fetch = FetchType.LAZY)
    private Set<Trainee> trainees = new HashSet<>();

    public Trainer() {
        super();
    }

    public Trainer(String firstName, String lastName, String username,
                   String password, Boolean isActive, TrainingType specialization) {
        super(firstName, lastName, username, password, isActive);
        this.specialization = specialization;
    }

    public Trainer(Long id, String firstName, String lastName, String username,
                   String password, Boolean isActive, TrainingType specialization) {
        super(id, firstName, lastName, username, password, isActive);
        this.specialization = specialization;
    }

    // Helper methods for managing bidirectional relationships
    public void addTraining(Training training) {
        trainings.add(training);
        training.setTrainer(this);
    }

    public void removeTraining(Training training) {
        trainings.remove(training);
        training.setTrainer(null);
    }

    // Temporary backward compatibility method (will be removed in Step 4)
    @Transient
    @Deprecated
    public void setSpecialization(String specializationName) {
        if (specializationName != null) {
            TrainingType type = new TrainingType();
            type.setTrainingTypeName(specializationName);
            this.specialization = type;
        }
    }
}
