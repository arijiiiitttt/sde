# Cheat Sheets (print these)

## 1. Big-O quick reference
| Notation | Name | Example |
|---|---|---|
| O(1) | constant | hash lookup, array index |
| O(log n) | logarithmic | binary search, heap op |
| O(n) | linear | scan, BFS |
| O(n log n) | linearithmic | merge sort, heap sort |
| O(n^2) | quadratic | nested loops, bubble sort |
| O(2^n) | exponential | subsets |
| O(n!) | factorial | permutations |

## 2. Python built-in complexity
`list.append` O(1) | `list.insert(0,x)` O(n) | `x in list` O(n) | `x in set/dict` O(1) | `list.sort()` O(n log n) | `heapq.heappush` O(log n) | `deque.popleft` O(1) | `str concat in loop` O(n^2) | slicing O(k).

## 3. Python/Java interview syntax reminders
```python
from collections import defaultdict, Counter, deque
import heapq, bisect, itertools, functools
heapq.nlargest(k, a); bisect.bisect_left(a, x); sorted(a, key=lambda x: (-x[1], x[0]))
Counter(s).most_common(2); list(itertools.permutations(a)); functools.lru_cache(None)
INF = float('inf'); a[::-1]; a[i:j]; ''.join(chars); divmod(a, b); int(x, 2); bin(x)
```
```java
Arrays.sort(a, (x, y) -> x[0] - y[0]);  PriorityQueue<int[]> pq = new PriorityQueue<>((a,b)->a[1]-b[1]);
Map<K,List<V>> m = new HashMap<>(); m.computeIfAbsent(k, x -> new ArrayList<>()).add(v);
Deque<Integer> dq = new ArrayDeque<>(); StringBuilder sb = new StringBuilder(); Integer.MAX_VALUE; Long.MAX_VALUE
```

## 4. SQL cheat sheet
```sql
SELECT cols FROM t JOIN t2 ON ... WHERE ... GROUP BY ... HAVING ... ORDER BY ... LIMIT n OFFSET m;
INSERT INTO t(a,b) VALUES (1,'x');  UPDATE t SET a=2 WHERE id=1;  DELETE FROM t WHERE id=1;
CREATE TABLE t (id SERIAL PRIMARY KEY, name TEXT NOT NULL, dept_id INT REFERENCES d(id), UNIQUE(name));
CREATE INDEX idx ON t(a, b);  EXPLAIN ANALYZE SELECT ...;
ROW_NUMBER()/RANK()/DENSE_RANK() OVER (PARTITION BY x ORDER BY y);  LAG(v) OVER (ORDER BY d);
WITH cte AS (...) SELECT ...;  CASE WHEN a THEN b ELSE c END;  COALESCE(a,b);  EXISTS (SELECT 1 ...)
BEGIN; ... COMMIT; ROLLBACK;
```

## 5. Linux cheat sheet
```bash
ls -la | cd | pwd | cp -r | mv | rm -rf | mkdir -p | touch | cat | less | head -n | tail -f | find . -name "*.log"
grep -rn "text" . | sed 's/a/b/g' | awk '{print $1}' | sort | uniq -c | sort -nr | wc -l | xargs | tee
chmod 755 f | chown u:g f | sudo | ps aux | top | kill -15 PID | kill -9 PID | df -h | du -sh * | free -m
curl -I url | wget url | ss -tulpn | lsof -i :80 | ping | dig | ssh user@host | scp f user@host:/path | tar -czf a.tgz dir
crontab -e  (* * * * *  min hour dom mon dow) | systemctl status svc | journalctl -u svc -f | export VAR=val
```

## 6. Git cheat sheet
```bash
git clone url | git status | git add -p | git commit -m "msg" | git log --oneline --graph | git diff --staged
git switch -c feat | git merge feat | git rebase main | git cherry-pick sha | git stash / stash pop
git fetch | git pull --rebase | git push -u origin feat | git tag v1.0
git restore f | git reset --soft HEAD~1 | git revert sha | git reflog | git bisect start/good/bad
git branch -d feat | git remote -v | git blame f | git commit --amend | git rebase -i HEAD~3
```

## 7. Docker cheat sheet
```bash
docker build -t app:1 . | docker run -d -p 8080:80 --name a -e K=v -v vol:/data app:1 | docker ps -a | docker logs -f a
docker exec -it a sh | docker stop a | docker rm a | docker rmi app:1 | docker compose up -d --build | docker compose down -v
docker network ls | docker volume ls | docker system prune -a | docker tag app:1 user/app:1 | docker push user/app:1
```

## 8. HTTP status codes
200 OK | 201 Created | 202 Accepted | 204 No Content | 301 Moved Permanently | 302 Found | 304 Not Modified | 400 Bad Request | 401 Unauthorized | 403 Forbidden | 404 Not Found | 405 Method Not Allowed | 409 Conflict | 410 Gone | 422 Unprocessable | 429 Too Many Requests | 500 Internal Error | 502 Bad Gateway | 503 Service Unavailable | 504 Gateway Timeout.

## 9. Regex essentials
`.` any | `\d \w \s` | `^ $` anchors | `* + ?` | `{n,m}` | `[abc] [^abc]` | `(group) (?:non-capture)` | `a|b` | lookahead `(?=...)`. Email-ish: `^[\w.+-]+@[\w-]+\.[\w.]+$`.

## 10. Numbers every engineer should know (approx)
L1 cache 1 ns | RAM 100 ns | SSD read 100 us | HDD seek 10 ms | same-DC RTT 0.5 ms | cross-continent RTT 150 ms | 1 day = 86,400 s | 2^10 ~ 1e3, 2^20 ~ 1e6, 2^30 ~ 1e9, 2^40 ~ 1e12.

## 11. Availability table
99% = 3.65 days/yr | 99.9% = 8.76 h | 99.99% = 52.6 min | 99.999% = 5.26 min.

## 12. Java collections choice
List: ArrayList (default) | Queue/Deque: ArrayDeque | Priority: PriorityQueue | Map: HashMap / LinkedHashMap (order) / TreeMap (sorted) | Set: HashSet / TreeSet | Concurrent: ConcurrentHashMap, CopyOnWriteArrayList, BlockingQueue.

## 13. Interview communication checklist
Clarify -> examples -> brute force -> optimize -> complexity -> code -> test -> edge cases -> trade-offs.

## 14. React hooks reminder
useState (functional updates) | useEffect (deps + cleanup) | useRef | useMemo/useCallback | useContext | useReducer | custom hooks start with `use`.

## 15. REST endpoint design template
`GET /orders?status=open&limit=20&cursor=abc` | `POST /orders` -> 201 + Location | `GET /orders/{id}` | `PATCH /orders/{id}` | `DELETE /orders/{id}` -> 204 | errors `{code,message,details}`.
