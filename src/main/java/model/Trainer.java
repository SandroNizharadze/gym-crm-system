package model;

import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

@Getter
@Setter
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

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Trainer trainer = (Trainer) o;
        return Objects.equals(id, trainer.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Trainer{" +
                "id=" + id +
                ", specialization='" + specialization + '\'' +
                ", username='" + getUsername() + '\'' +
                ", firstName='" + getFirstName() + '\'' +
                ", lastName='" + getLastName() + '\'' +
                ", isActive=" + isActive() +
                '}';
    }
}
