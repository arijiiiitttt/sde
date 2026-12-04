"""Vending machine - State pattern."""
from abc import ABC, abstractmethod
class State(ABC):
    def insert_money(self, m, amt): raise RuntimeError("invalid in " + type(self).__name__)
    def select(self, m, code): raise RuntimeError("invalid in " + type(self).__name__)
    def cancel(self, m): raise RuntimeError("invalid in " + type(self).__name__)
class Idle(State):
    def insert_money(self, m, amt): m.balance += amt; m.state = HasMoney()
class HasMoney(State):
    def insert_money(self, m, amt): m.balance += amt
    def select(self, m, code):
        item = m.inventory.get(code)
        if not item or item["qty"] == 0: raise RuntimeError("sold out")
        if m.balance < item["price"]: raise RuntimeError("insufficient funds")
        item["qty"] -= 1; change = m.balance - item["price"]; m.balance = 0; m.state = Idle()
        return code, change
    def cancel(self, m): refund = m.balance; m.balance = 0; m.state = Idle(); return refund
class VendingMachine:
    def __init__(self, inventory): self.inventory, self.balance, self.state = inventory, 0, Idle()
    def insert_money(self, a): self.state.insert_money(self, a)
    def select(self, c): return self.state.select(self, c)
    def cancel(self): return self.state.cancel(self)
if __name__ == "__main__":
    vm = VendingMachine({"A1": {"price": 30, "qty": 2}})
    vm.insert_money(20); vm.insert_money(20); print(vm.select("A1"))   # ('A1', 10)
