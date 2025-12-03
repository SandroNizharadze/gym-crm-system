package dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ActivationRequest {
    @NotBlank(message = "Username is required")
    private String username;

    @NotNull(message = "Activation status is required")
    private Boolean isActive;
}
