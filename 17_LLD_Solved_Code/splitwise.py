"""Splitwise - Strategy for splits + debt simplification with heaps."""
import heapq
from abc import ABC, abstractmethod
from collections import defaultdict

class Split(ABC):
    @abstractmethod
    def shares(self, amount, users): ...
class EqualSplit(Split):
    def shares(self, amount, users):
        base = round(amount/len(users), 2); out = {u: base for u in users}
        out[users[0]] = round(amount - base*(len(users)-1), 2); return out
class ExactSplit(Split):
    def __init__(self, amounts): self.amounts = amounts
    def shares(self, amount, users):
        assert abs(sum(self.amounts.values()) - amount) < 0.01; return dict(self.amounts)
class PercentSplit(Split):
    def __init__(self, pct): self.pct = pct
    def shares(self, amount, users):
        assert abs(sum(self.pct.values()) - 100) < 0.01
        return {u: round(amount*p/100, 2) for u, p in self.pct.items()}

class Splitwise:
    def __init__(self): self.balance = defaultdict(float)     # + means others owe this user
    def add_expense(self, payer, amount, users, split=None):
        for u, s in (split or EqualSplit()).shares(amount, users).items():
            if u != payer: self.balance[payer] += s; self.balance[u] -= s
    def simplify(self):
        creditors = [(-b, u) for u, b in self.balance.items() if b > 0.005]
        debtors = [(b, u) for u, b in self.balance.items() if b < -0.005]
        heapq.heapify(creditors); heapq.heapify(debtors); out = []
        while creditors and debtors:
            c, cu = heapq.heappop(creditors); d, du = heapq.heappop(debtors)   # c negative amount owed to cu
            pay = min(-c, -d); out.append((du, cu, round(pay, 2)))
            if -c - pay > 0.005: heapq.heappush(creditors, (c + pay, cu))
            if -d - pay > 0.005: heapq.heappush(debtors, (d + pay, du))
        return out

if __name__ == "__main__":
    s = Splitwise()
    s.add_expense("A", 300, ["A", "B", "C"])           # each owes 100
    s.add_expense("B", 150, ["A", "B", "C"])           # each owes 50
    print(s.simplify())   # e.g. [('C','A',...),('C','B',...)...] minimal transfers
