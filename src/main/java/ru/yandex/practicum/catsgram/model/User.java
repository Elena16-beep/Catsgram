package ru.yandex.practicum.catsgram.model;

import lombok.*;
import java.time.Instant;

//@Data
@Getter
@Setter
@ToString
@EqualsAndHashCode(of = { "email" })
@RequiredArgsConstructor
public class User {
    Long id; //— уникальный идентификатор пользователя,
    String username; //— имя пользователя,
    String email; //— электронная почта пользователя,
    String password; //— пароль пользователя,
    Instant registrationDate; //— дата и время регистрации.
}
