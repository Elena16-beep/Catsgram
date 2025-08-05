package ru.yandex.practicum.catsgram.controller;

import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.catsgram.exception.ConditionsNotMetException;
import ru.yandex.practicum.catsgram.exception.DuplicateDataException;
import ru.yandex.practicum.catsgram.exception.NotFoundException;
import ru.yandex.practicum.catsgram.model.User;

import java.time.Instant;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {

    private final Map<Long, User> users = new HashMap<>();

    @GetMapping
    public Collection<User> findAll() {
        return users.values();
    }

    @PostMapping
    public User create(@RequestBody User user) {
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new ConditionsNotMetException("Емайл не может быть пустым");
        }

        for (User oldUser : users.values()) {
            if (user.getEmail().equals(oldUser.getEmail())) {
                throw new DuplicateDataException("Емайл уже используется");
            }
        }

        user.setId(getNextId());
        user.setRegistrationDate(Instant.now());

        users.put(user.getId(), user);

        return user;
    }

    @PutMapping
    public User update(@RequestBody User newUser) {
        // проверяем необходимые условия
        if (newUser.getId() == null) {
            throw new ConditionsNotMetException("Id должен быть указан");
        }

        if (newUser.getEmail() == null || newUser.getEmail().isBlank() ||
                newUser.getPassword() == null || newUser.getPassword().isBlank() ||
                newUser.getUsername() == null || newUser.getUsername().isBlank()) {
            return newUser;
        }

        if (users.containsKey(newUser.getId())) {
            User oldUser = users.get(newUser.getId());

            for (User user : users.values()) {
                if (newUser.getEmail() != null && !newUser.getEmail().isBlank() &&
                        !oldUser.getEmail().equals(newUser.getEmail()) &&
                        newUser.getEmail().equals(user.getEmail())) {
                    throw new DuplicateDataException("Емайл уже используется");
                }
            }

            oldUser.setEmail(newUser.getEmail());
            oldUser.setPassword(newUser.getPassword());
            oldUser.setUsername(newUser.getUsername());

            return oldUser;
        }

        throw new NotFoundException("Пользователь с id = " + newUser.getId() + " не найден");
    }

    // вспомогательный метод для генерации идентификатора нового поста
    private long getNextId() {
        long currentMaxId = users.keySet()
                .stream()
                .mapToLong(id -> id)
                .max()
                .orElse(0);

        return ++currentMaxId;
    }
}