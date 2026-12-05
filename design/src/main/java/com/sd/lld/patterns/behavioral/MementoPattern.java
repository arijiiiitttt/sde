package com.sd.lld.patterns.behavioral;

import com.sd.common.T;
import java.util.*;

/** Memento: capture and restore an object's state without breaking encapsulation (snapshots, undo). */
public class MementoPattern {
    static class Editor {
        private String text = "";
        void type(String s) { text += s; }
        String text() { return text; }
        Snapshot save() { return new Snapshot(text); }                    // opaque to caretaker
        void restore(Snapshot s) { text = s.state; }
        static final class Snapshot { private final String state; private Snapshot(String s) { state = s; } }
    }
    public static void main(String[] args) {
        Editor e = new Editor(); Deque<Editor.Snapshot> history = new ArrayDeque<>();
        e.type("one"); history.push(e.save()); e.type(" two"); history.push(e.save()); e.type(" three");
        e.restore(history.pop()); T.eq("one two", e.text(), "restore latest snapshot");
        e.restore(history.pop()); T.eq("one", e.text(), "restore older");
    }
}
