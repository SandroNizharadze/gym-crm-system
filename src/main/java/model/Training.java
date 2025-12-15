package model;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

/**
 * Training entity representing a training session between a trainee and trainer.
 * Acts as the association entity connecting Trainees and Trainers.
 */

@Entity
@Table(name = "training")

@Setter
@Getter
@EqualsAndHashCode(of = "id")
@ToString(exclude = {"trainee", "trainer"})
public class Training {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trainee_id", nullable = false)
    private Trainee trainee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trainer_id", nullable = false)
    private Trainer trainer;

    @Column(name = "training_name", nullable = false, length = 100)
    private String trainingName;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "training_type_id", nullable = false)
    private TrainingType trainingType;

    @Column(name = "training_date", nullable = false)
    private LocalDate trainingDate;

    @Column(name = "training_duration", nullable = false)
    private Integer trainingDuration; // in minutes

    public Training() {
    }

    public Training(Trainee trainee, Trainer trainer, String trainingName,
                    TrainingType trainingType, LocalDate trainingDate, Integer trainingDuration) {
        this.trainee = trainee;
        this.trainer = trainer;
        this.trainingName = trainingName;
        this.trainingType = trainingType;
        this.trainingDate = trainingDate;
        this.trainingDuration = trainingDuration;
    }

    public Training(Long id, Trainee trainee, Trainer trainer, String trainingName,
                    TrainingType trainingType, LocalDate trainingDate, Integer trainingDuration) {
        this.id = id;
        this.trainee = trainee;
        this.trainer = trainer;
        this.trainingName = trainingName;
        this.trainingType = trainingType;
        this.trainingDate = trainingDate;
        this.trainingDuration = trainingDuration;
    }

    // Temporary backward compatibility constructor (will be removed in Step 3)
    @Deprecated
    public Training(Long id, Long traineeId, Long trainerId, String trainingName,
                    TrainingType trainingType, LocalDate trainingDate, Integer trainingDuration) {
        this.id = id;
        if (traineeId != null) {
            Trainee temp = new Trainee();
            temp.setId(traineeId);
            this.trainee = temp;
        }
        if (trainerId != null) {
            Trainer temp = new Trainer();
            temp.setId(trainerId);
            this.trainer = temp;
        }
        this.trainingName = trainingName;
        this.trainingType = trainingType;
        this.trainingDate = trainingDate;
        this.trainingDuration = trainingDuration;
    }

    // Backward compatibility methods for accessing IDs
    @Transient
    public Long getTraineeId() {
        return trainee != null ? trainee.getId() : null;
    }

    @Transient
    public Long getTrainerId() {
        return trainer != null ? trainer.getId() : null;
    }

    // Temporary backward compatibility setters (will be removed in Step 3)
    @Transient
    @Deprecated
    public void setTraineeId(Long traineeId) {
        if (traineeId != null) {
            Trainee temp = new Trainee();
            temp.setId(traineeId);
            this.trainee = temp;
        }
    }

    @Transient
    @Deprecated
    public void setTrainerId(Long trainerId) {
        if (trainerId != null) {
            Trainer temp = new Trainer();
            temp.setId(trainerId);
            this.trainer = temp;
        }
    }
}