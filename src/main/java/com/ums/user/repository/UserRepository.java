package com.ums.user.repository;

import com.ums.user.dto.UserRequest;
import com.ums.user.model.User;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class UserRepository {

    private Map<Long, User> map = new HashMap<>();
    private Long idCounter = 1L;

    Optional<User> findByEmail(String email) {
        return null;
    }

    public User save(User user) {
        user.setId(idCounter++);
        map.put(user.getId(), user);
        return user;
    }
    public User update(Long id, User user) {
        if (map.containsKey(id)) {
            map.put(id, user);
            return user;
        }
        return null;
    }

    public List<User> findAll() {
        return new ArrayList<>(map.values());
    }

    public Optional<User> findById(Long id) {
        return Optional.ofNullable(map.get(id));
    }

    public void delete(Long id) {
        map.remove(id);
    }
}