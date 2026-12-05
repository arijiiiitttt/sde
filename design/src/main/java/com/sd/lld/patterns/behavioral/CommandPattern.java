package com.sd.lld.patterns.behavioral;

import com.sd.common.T;
import java.util.*;

/** Command: encapsulate a request as an object -> queue, log, undo/redo (editors, job queues). */
public class CommandPattern {
    static class Editor { StringBuilder text = new StringBuilder(); }
    interface Command { void execute(); void undo(); }
    static class Append implements Command {
        final Editor e; final String s; Append(Editor e, String s) { this.e = e; this.s = s; }
        public void execute() { e.text.append(s); }
        public void undo() { e.text.setLength(e.text.length() - s.length()); }
    }
    static class History {
        private final Deque<Command> undo = new ArrayDeque<>(), redo = new ArrayDeque<>();
        void run(Command c) { c.execute(); undo.push(c); redo.clear(); }
        void undo() { if (!undo.isEmpty()) { Command c = undo.pop(); c.undo(); redo.push(c); } }
        void redo() { if (!redo.isEmpty()) { Command c = redo.pop(); c.execute(); undo.push(c); } }
    }
    public static void main(String[] args) {
        Editor e = new Editor(); History h = new History();
        h.run(new Append(e, "Hello")); h.run(new Append(e, " World"));
        T.eq("Hello World", e.text.toString(), "run"); h.undo(); T.eq("Hello", e.text.toString(), "undo");
        h.redo(); T.eq("Hello World", e.text.toString(), "redo");
    }
}
