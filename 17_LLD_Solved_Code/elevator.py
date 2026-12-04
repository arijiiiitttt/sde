"""Elevator system - nearest-car dispatch + LOOK-style stop ordering (simplified)."""
from enum import Enum
class Dir(Enum): UP = 1; DOWN = -1; IDLE = 0
class Elevator:
    def __init__(self, eid, floors=10):
        self.id, self.floor, self.dir, self.stops = eid, 0, Dir.IDLE, set()
    def add_stop(self, f): self.stops.add(f)
    def step(self):
        if not self.stops: self.dir = Dir.IDLE; return
        up = [s for s in self.stops if s >= self.floor]; down = [s for s in self.stops if s < self.floor]
        if self.dir == Dir.DOWN and down: target = max(down)
        elif self.dir == Dir.UP and up: target = min(up)
        else: target = min(up) if up else max(down)
        self.dir = Dir.UP if target > self.floor else Dir.DOWN if target < self.floor else self.dir
        self.floor += (target > self.floor) - (target < self.floor)
        self.stops.discard(self.floor)
    def cost(self, f): return abs(self.floor - f) + len(self.stops)
class Controller:
    def __init__(self, n=3): self.cars = [Elevator(i) for i in range(n)]
    def request(self, floor):                         # external call
        car = min(self.cars, key=lambda e: e.cost(floor)); car.add_stop(floor); return car.id
    def tick(self): [c.step() for c in self.cars]
if __name__ == "__main__":
    c = Controller(2); print(c.request(5), c.request(2))
    for _ in range(6): c.tick()
    print([(e.id, e.floor) for e in c.cars])
