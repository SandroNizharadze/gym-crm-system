package dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrainingResponse {

    private String trainingName;
    private LocalDate trainingDate;
    private String trainingType;
    private String trainerName;
    private String traineeName;
    private Integer trainingDuration;
}
