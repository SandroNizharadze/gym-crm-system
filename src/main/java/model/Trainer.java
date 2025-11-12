package model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;


@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class Trainer extends User {
    private Long id;
    private String specialization;

    public Trainer() {
        super();
    }

    public Trainer(Long id, String firstName, String lastName, String username,
            String password, Boolean isActive, String specialization) {
        super(firstName, lastName, username, password, isActive);
        this.id = id;
        this.specialization = specialization;
    }
}
