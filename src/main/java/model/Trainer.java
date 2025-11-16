package model;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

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
    private List<Training> trainings = new ArrayList<>();

    @ManyToMany(mappedBy = "trainers", fetch = FetchType.LAZY)
    private List<Trainee> trainees = new ArrayList<>();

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
}
