"""All major design patterns, minimal runnable examples. Run: python3 patterns.py"""
from abc import ABC, abstractmethod
import copy

# ---------- CREATIONAL ----------
class Singleton:                                   # thread-safe enough via module import; or use __new__
    _i = None
    def __new__(cls):
        if cls._i is None: cls._i = super().__new__(cls)
        return cls._i

class Notification(ABC):
    @abstractmethod
    def send(self, msg): ...
class Email(Notification):
    def send(self, msg): return f"email:{msg}"
class SMS(Notification):
    def send(self, msg): return f"sms:{msg}"
def notification_factory(kind): return {"email": Email, "sms": SMS}[kind]()        # Factory

class Pizza:                                                                        # Builder
    def __init__(s): s.size, s.toppings = "M", []
class PizzaBuilder:
    def __init__(s): s.p = Pizza()
    def size(s, v): s.p.size = v; return s
    def topping(s, t): s.p.toppings.append(t); return s
    def build(s): return s.p

class Shape:                                                                        # Prototype
    def __init__(s, pts): s.pts = pts
    def clone(s): return copy.deepcopy(s)

# ---------- STRUCTURAL ----------
class OldPrinter:                                                                   # Adapter
    def print_text(s, t): return "OLD:" + t
class PrinterAdapter:
    def __init__(s, old): s.old = old
    def print(s, t): return s.old.print_text(t)

class Coffee(ABC):                                                                  # Decorator
    @abstractmethod
    def cost(self): ...
class Espresso(Coffee):
    def cost(self): return 100
class MilkDecorator(Coffee):
    def __init__(s, c): s.c = c
    def cost(s): return s.c.cost() + 20
class SugarDecorator(Coffee):
    def __init__(s, c): s.c = c
    def cost(s): return s.c.cost() + 5

class HomeTheaterFacade:                                                            # Facade
    def watch(s): return ["lights off", "projector on", "play"]

class RealImage:                                                                    # Proxy (lazy load)
    def __init__(s, f): s.f = f; print("loading", f)
    def show(s): return "showing " + s.f
class ImageProxy:
    def __init__(s, f): s.f, s._real = f, None
    def show(s):
        if not s._real: s._real = RealImage(s.f)
        return s._real.show()

class FSItem(ABC):                                                                  # Composite
    @abstractmethod
    def size(self): ...
class File(FSItem):
    def __init__(s, n): s.n = n
    def size(s): return s.n
class Folder(FSItem):
    def __init__(s): s.children = []
    def add(s, c): s.children.append(c); return s
    def size(s): return sum(c.size() for c in s.children)

# ---------- BEHAVIORAL ----------
class PayStrategy(ABC):                                                             # Strategy
    @abstractmethod
    def pay(self, a): ...
class UPI(PayStrategy):
    def pay(s, a): return f"UPI {a}"
class Card(PayStrategy):
    def pay(s, a): return f"CARD {a}"
class Checkout:
    def __init__(s, st): s.st = st
    def pay(s, a): return s.st.pay(a)

class Subject:                                                                      # Observer
    def __init__(s): s.obs = []
    def subscribe(s, f): s.obs.append(f)
    def notify(s, d): return [f(d) for f in s.obs]

class Light:                                                                        # Command (undo)
    def __init__(s): s.on = False
class Cmd(ABC):
    @abstractmethod
    def do(self): ...
    @abstractmethod
    def undo(self): ...
class LightOn(Cmd):
    def __init__(s, l): s.l = l
    def do(s): s.l.on = True
    def undo(s): s.l.on = False

class TrafficLight:                                                                 # State
    def __init__(s): s.state = "RED"
    def next(s): s.state = {"RED": "GREEN", "GREEN": "YELLOW", "YELLOW": "RED"}[s.state]; return s.state

class Handler:                                                                      # Chain of Responsibility
    def __init__(s, nxt=None): s.nxt = nxt
    def handle(s, req):
        if s.can(req): return s.process(req)
        if s.nxt: return s.nxt.handle(req)
        return "unhandled"
class Auth(Handler):
    def can(s, r): return not r.get("user")
    def process(s, r): return "401"
class RateLimit(Handler):
    def can(s, r): return r.get("rate", 0) > 5
    def process(s, r): return "429"

class DataImport(ABC):                                                              # Template Method
    def run(s): return [s.read(), s.transform(), s.save()]
    @abstractmethod
    def read(self): ...
    def transform(s): return "default-transform"
    def save(s): return "saved"
class CsvImport(DataImport):
    def read(s): return "csv-read"

class Editor:                                                                       # Memento
    def __init__(s): s.text = ""
    def save(s): return s.text
    def restore(s, m): s.text = m

class ChatRoom:                                                                     # Mediator
    def __init__(s): s.users = []
    def send(s, frm, msg): return [(u, msg) for u in s.users if u != frm]

class Tree:                                                                         # Iterator (generator)
    def __init__(s, items): s.items = items
    def __iter__(s):
        for i in s.items: yield i

if __name__ == "__main__":
    assert Singleton() is Singleton()
    print(notification_factory("sms").send("hi"))
    p = PizzaBuilder().size("L").topping("cheese").topping("olives").build(); print(p.size, p.toppings)
    print(PrinterAdapter(OldPrinter()).print("x"))
    print(SugarDecorator(MilkDecorator(Espresso())).cost())            # 125
    im = ImageProxy("a.png"); print(im.show(), im.show())
    print(Folder().add(File(10)).add(Folder().add(File(5))).size())     # 15
    print(Checkout(UPI()).pay(500))
    s = Subject(); s.subscribe(lambda d: "A got " + d); s.subscribe(lambda d: "B got " + d); print(s.notify("evt"))
    l = Light(); c = LightOn(l); c.do(); print(l.on); c.undo(); print(l.on)
    t = TrafficLight(); print(t.next(), t.next(), t.next())
    print(Auth(RateLimit()).handle({"user": "u", "rate": 9}))             # 429
    print(CsvImport().run())
