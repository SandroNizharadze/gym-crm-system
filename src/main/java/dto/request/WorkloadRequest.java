package dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkloadRequest {
    private String trainerUsername;
    private String trainerFirstName;
    private String trainerLastName;
    @JsonProperty("isActive")
    private boolean isActive;
    private LocalDate trainingDate;
    private Integer trainingDuration;
    private String actionType; // "ADD" or "DELETE"
}
