"""Logger - levels, Chain of Responsibility handlers, formatter strategy, singleton access."""
import datetime, threading
from enum import IntEnum
class Level(IntEnum): DEBUG = 1; INFO = 2; WARN = 3; ERROR = 4
class Handler:
    def __init__(self, level): self.level, self.next = level, None
    def set_next(self, h): self.next = h; return h
    def handle(self, level, msg):
        if level >= self.level: self.write(level, msg)
        if self.next: self.next.handle(level, msg)
class ConsoleHandler(Handler):
    def write(self, level, msg): print(f"[{datetime.datetime.now():%H:%M:%S}] {level.name}: {msg}")
class FileHandler(Handler):
    def __init__(self, level, path): super().__init__(level); self.path = path
    def write(self, level, msg):
        with open(self.path, "a") as f: f.write(f"{level.name}: {msg}\n")
class Logger:
    _inst = None; _lock = threading.Lock()
    @classmethod
    def get(cls):
        if not cls._inst:
            with cls._lock:
                if not cls._inst: cls._inst = Logger()
        return cls._inst
    def __init__(self):
        self.head = ConsoleHandler(Level.DEBUG); self.head.set_next(FileHandler(Level.ERROR, "errors.log"))
    def log(self, level, msg): self.head.handle(level, msg)
if __name__ == "__main__":
    Logger.get().log(Level.INFO, "hello"); Logger.get().log(Level.ERROR, "boom")
