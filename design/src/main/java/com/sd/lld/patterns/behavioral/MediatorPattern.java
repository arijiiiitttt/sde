package com.sd.lld.patterns.behavioral;

import com.sd.common.T;
import java.util.*;

/** Mediator: objects talk via a hub instead of N^2 direct references (chat room, air-traffic control). */
public class MediatorPattern {
    interface Mediator { void send(String from, String msg); void join(User u); }
    static class ChatRoom implements Mediator {
        private final List<User> users = new ArrayList<>();
        public void join(User u) { users.add(u); }
        public void send(String from, String msg) { for (User u : users) if (!u.name.equals(from)) u.receive(from, msg); }
    }
    static class User {
        final String name; final List<String> inbox = new ArrayList<>(); private final Mediator m;
        User(String n, Mediator m) { name = n; this.m = m; m.join(this); }
        void say(String s) { m.send(name, s); } void receive(String from, String s) { inbox.add(from + ":" + s); }
    }
    public static void main(String[] args) {
        ChatRoom room = new ChatRoom(); User a = new User("a", room), b = new User("b", room), c = new User("c", room);
        a.say("hi"); T.eq(List.of("a:hi"), b.inbox, "b got"); T.eq(List.of("a:hi"), c.inbox, "c got"); T.check(a.inbox.isEmpty(), "sender excluded");
    }
}
