"""Rate limiters: token bucket + sliding window log, common interface."""
import time, threading
from abc import ABC, abstractmethod
from collections import deque, defaultdict
class RateLimiter(ABC):
    @abstractmethod
    def allow(self, key: str) -> bool: ...
class TokenBucket(RateLimiter):
    def __init__(self, rate, capacity):
        self.rate, self.cap = rate, capacity; self.b = {}; self.l = threading.Lock()
    def allow(self, key):
        with self.l:
            now = time.monotonic(); tokens, last = self.b.get(key, (self.cap, now))
            tokens = min(self.cap, tokens + (now-last)*self.rate)
            ok = tokens >= 1; self.b[key] = (tokens - 1 if ok else tokens, now); return ok
class SlidingWindowLog(RateLimiter):
    def __init__(self, limit, window): self.limit, self.window = limit, window; self.logs = defaultdict(deque); self.l = threading.Lock()
    def allow(self, key):
        with self.l:
            now = time.monotonic(); q = self.logs[key]
            while q and now - q[0] > self.window: q.popleft()
            if len(q) < self.limit: q.append(now); return True
            return False
if __name__ == "__main__":
    rl = TokenBucket(rate=1, capacity=3); print([rl.allow("u") for _ in range(5)])   # T T T F F
