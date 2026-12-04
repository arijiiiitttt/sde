"""In-memory Pub/Sub with topics, consumer groups and a worker thread per subscriber."""
import threading, queue
from collections import defaultdict
class Broker:
    def __init__(self): self.topics = defaultdict(lambda: defaultdict(list))   # topic -> group -> [queues]
    def subscribe(self, topic, group, handler):
        q = queue.Queue(); self.topics[topic][group].append(q)
        def worker():
            while True:
                msg = q.get()
                if msg is None: break
                handler(msg)
        t = threading.Thread(target=worker, daemon=True); t.start(); return q
    def publish(self, topic, msg):
        for group, qs in self.topics[topic].items():
            q = qs[hash(str(msg)) % len(qs)]        # one consumer per group gets the message
            q.put(msg)
if __name__ == "__main__":
    import time; b = Broker()
    b.subscribe("orders", "billing", lambda m: print("billing got", m))
    b.subscribe("orders", "email", lambda m: print("email got", m))
    b.publish("orders", {"id": 1}); time.sleep(0.2)
