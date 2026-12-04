# OOP - Exercises

1. Model a `Shape` hierarchy (Circle, Rectangle, Triangle) with `area()` and `perimeter()`. Then add a new shape *without modifying existing code* (Open/Closed).
2. Write a class `Money` that is immutable, with `add`, `subtract`, and proper `equals/hashCode/toString`.
3. Create `Vehicle` -> `Car`, `Bike`. Show runtime polymorphism by storing in `List<Vehicle>`.
4. Replace an inheritance hierarchy `Bird -> FlyingBird/NonFlyingBird` with composition (`FlyBehavior`).
5. Implement a thread-safe Singleton in your language of choice (3 different ways).
6. Write a `Stack<T>` generic class with push/pop/peek and custom exception on empty pop.
7. Demonstrate shallow vs deep copy of an object containing a list.
8. Create a `Logger` interface with `ConsoleLogger` and `FileLogger`; inject into a `UserService` through the constructor. Write a unit test with a fake logger.
9. Find the LSP violation: `class Square extends Rectangle` with setWidth/setHeight. Fix the design.
10. Predict output (write on paper, then run):
```python
class A:
    def f(self): print("A")
class B(A):
    def f(self): print("B"); super().f()
class C(A):
    def f(self): print("C"); super().f()
class D(B, C):
    def f(self): print("D"); super().f()
D().f(); print([k.__name__ for k in D.__mro__])
```
11. Why does the second call print `[1, 2]` instead of `[2]`? (mutable default argument)
```python
def add(x, lst=[]):
    lst.append(x); return lst
print(add(1)); print(add(2))
```
12. Write a mini-explanation (1 minute, out loud) of "why override hashCode when overriding equals".
