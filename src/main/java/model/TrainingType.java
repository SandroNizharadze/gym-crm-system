package model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Objects;

/**
 * TrainingType entity representing different types of training
 */
@Getter
@Setter
@ToString
@EqualsAndHashCode
public class TrainingType {
    private Long id;
    private String trainingTypeName;

    public TrainingType() {
    }

    public TrainingType(Long id, String trainingTypeName) {
        this.id = id;
        this.trainingTypeName = trainingTypeName;
    }
}