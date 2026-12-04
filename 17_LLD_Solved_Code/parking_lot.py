"""Parking Lot - Strategy (pricing), Factory (vehicle->spot type), thread-safe allocation."""
import threading, time, uuid
from abc import ABC, abstractmethod
from enum import Enum

class VehicleType(Enum): BIKE = 1; CAR = 2; TRUCK = 3

class Vehicle:
    def __init__(self, plate, vtype): self.plate, self.type = plate, vtype

class Spot:
    def __init__(self, sid, vtype): self.id, self.type, self.vehicle = sid, vtype, None
    def free(self): return self.vehicle is None

class Ticket:
    def __init__(self, vehicle, spot):
        self.id = str(uuid.uuid4())[:8]; self.vehicle, self.spot, self.entry = vehicle, spot, time.time()

class PricingStrategy(ABC):
    @abstractmethod
    def fee(self, hours: float, vtype: VehicleType) -> float: ...

class HourlyPricing(PricingStrategy):
    RATE = {VehicleType.BIKE: 10, VehicleType.CAR: 20, VehicleType.TRUCK: 50}
    def fee(self, hours, vtype):
        import math; return max(1, math.ceil(hours)) * self.RATE[vtype]

class AllocationStrategy(ABC):
    @abstractmethod
    def pick(self, spots, vtype): ...

class FirstFree(AllocationStrategy):
    def pick(self, spots, vtype):
        return next((s for s in spots if s.free() and s.type == vtype), None)

class ParkingLot:
    def __init__(self, spots, pricing=None, alloc=None):
        self.spots, self.pricing, self.alloc = spots, pricing or HourlyPricing(), alloc or FirstFree()
        self.tickets = {}; self.lock = threading.Lock()
    def park(self, vehicle):
        with self.lock:                      # avoid two cars getting the same spot
            spot = self.alloc.pick(self.spots, vehicle.type)
            if not spot: raise RuntimeError("Lot full for " + vehicle.type.name)
            spot.vehicle = vehicle; t = Ticket(vehicle, spot); self.tickets[t.id] = t; return t
    def unpark(self, ticket_id, now=None):
        with self.lock:
            t = self.tickets.pop(ticket_id)
            hours = ((now or time.time()) - t.entry) / 3600
            t.spot.vehicle = None
            return self.pricing.fee(hours, t.vehicle.type)

if __name__ == "__main__":
    lot = ParkingLot([Spot(1, VehicleType.CAR), Spot(2, VehicleType.BIKE)])
    t = lot.park(Vehicle("KA01", VehicleType.CAR))
    print("ticket", t.id, "fee", lot.unpark(t.id, now=t.entry + 2.5*3600))   # 3 hrs * 20 = 60
