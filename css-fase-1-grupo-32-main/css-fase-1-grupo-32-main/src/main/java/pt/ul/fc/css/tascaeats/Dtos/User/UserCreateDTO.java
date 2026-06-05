package pt.ul.fc.css.tascaeats.Dtos.User;

import pt.ul.fc.css.tascaeats.Enums.UserType;

public record UserCreateDTO(
        String name,
        String password,
        UserType type) {
}
