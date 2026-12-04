"""Movie ticket booking - seat hold with TTL to prevent double booking (thread-safe)."""
import threading, time
class SeatUnavailable(Exception): pass
class Show:
    def __init__(self, seats, hold_ttl=300):
        self.seats = {s: "FREE" for s in seats}; self.holds = {}; self.ttl = hold_ttl; self.lock = threading.Lock()
    def _expire(self, now):
        for s, (u, exp) in list(self.holds.items()):
            if exp <= now: del self.holds[s]; self.seats[s] = "FREE"
    def hold(self, user, seats, now=None):
        now = now or time.time()
        with self.lock:
            self._expire(now)
            if any(self.seats.get(s) != "FREE" for s in seats): raise SeatUnavailable(seats)
            for s in seats: self.seats[s] = "HELD"; self.holds[s] = (user, now + self.ttl)
    def confirm(self, user, seats, now=None):
        now = now or time.time()
        with self.lock:
            self._expire(now)
            if any(self.holds.get(s, (None,))[0] != user for s in seats): raise SeatUnavailable("hold expired")
            for s in seats: self.seats[s] = "BOOKED"; del self.holds[s]
if __name__ == "__main__":
    sh = Show(["A1", "A2"]); sh.hold("u1", ["A1"])
    try: sh.hold("u2", ["A1"])
    except SeatUnavailable: print("u2 blocked")
    sh.confirm("u1", ["A1"]); print(sh.seats)
