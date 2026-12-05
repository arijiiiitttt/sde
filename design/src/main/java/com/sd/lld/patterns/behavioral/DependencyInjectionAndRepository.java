package com.sd.lld.patterns.behavioral;

import com.sd.common.T;
import java.util.*;

/** Repository + manual Dependency Injection + Unit-of-Work lite: the layering used by Spring apps, minus the magic. */
public class DependencyInjectionAndRepository {
    record User(String id, String name) {}
    interface UserRepository { void save(User u); Optional<User> find(String id); }
    static class InMemoryUserRepo implements UserRepository {
        private final Map<String, User> m = new HashMap<>();
        public void save(User u) { m.put(u.id(), u); } public Optional<User> find(String id) { return Optional.ofNullable(m.get(id)); }
    }
    interface Clock { long now(); }                                                 // inject time => deterministic tests
    static class UserService {
        private final UserRepository repo; private final Clock clock;
        UserService(UserRepository r, Clock c) { repo = r; clock = c; }
        String register(String id, String name) { repo.save(new User(id, name)); return id + "@" + clock.now(); }
    }
    public static void main(String[] args) {                                        // "composition root": the only place that wires things
        UserRepository repo = new InMemoryUserRepo(); UserService svc = new UserService(repo, () -> 42L);
        T.eq("u1@42", svc.register("u1", "Ann"), "service"); T.eq("Ann", repo.find("u1").orElseThrow().name(), "repo");
    }
}
