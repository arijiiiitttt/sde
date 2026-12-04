# Docker / Linux / Git / DevOps - Interview Questions & Answers

**Q1. Docker vs VM?** VMs virtualize hardware and run a full guest OS (GBs, minutes); containers virtualize the OS (share host kernel, MBs, seconds) - less isolation but more efficient.

**Q2. Image vs container?** Image = immutable template; container = running instance with writable layer. Many containers from one image.

**Q3. How do Docker layers and caching work?** Each Dockerfile instruction creates a layer; unchanged layers are reused. Copy dependency manifests and install before copying source to maximize cache hits.

**Q4. CMD vs ENTRYPOINT? COPY vs ADD? ARG vs ENV?** CMD default command, overridable; ENTRYPOINT fixed executable. ADD adds tar-extraction/URL (prefer COPY). ARG build-time only; ENV persists at runtime.

**Q5. How do you persist data in Docker?** Volumes (managed by Docker, best), bind mounts (host path, dev), tmpfs (memory). Container filesystem is ephemeral.

**Q6. How do containers talk to each other?** Same user-defined bridge network (compose creates one) and use service names as hostnames; publish ports (`-p`) only for host/external access.

**Q7. What is a multi-stage build?** Use multiple `FROM`s; build in a heavy stage, copy only artifacts into slim final image -> smaller, safer images.

**Q8. What is docker-compose?** YAML to define/run multi-container apps (services, networks, volumes) with one command; good for local dev/testing, not full production orchestration.

**Q9. What is Kubernetes and why?** Orchestrator: scheduling, self-healing, scaling, rolling updates, service discovery, config/secrets across a cluster. Docker builds/runs containers; K8s manages many across nodes.

**Q10. Pod vs Deployment vs Service?** Pod: smallest unit (1+ containers sharing network/storage). Deployment: declares desired replicas + update strategy, manages ReplicaSets. Service: stable endpoint/load balancing to pods selected by labels.

**Q11. How to reduce Docker image size?** Alpine/slim/distroless base, multi-stage builds, `.dockerignore`, combine RUN commands, remove caches, install only prod deps.

**Q12. How do you handle secrets in containers?** Never bake into images or commit; use env vars from secret stores, Docker/K8s secrets, Vault/Secrets Manager, runtime injection.

**Q13. Explain Linux permissions `chmod 755`.** Owner rwx (7), group r-x (5), others r-x (5).

**Q14. How to find which process uses port 3000 and kill it?** `lsof -i :3000` or `ss -tulpn | grep 3000`, then `kill <pid>` (`-9` last resort).

**Q15. Hard vs soft links? Process vs service? `kill -9` vs `-15`?** See OS. -15 asks gracefully (SIGTERM); -9 (SIGKILL) force kills without cleanup.

**Q16. How do you check logs of a service?** `journalctl -u svc -f`, `tail -f /var/log/...`, `docker logs -f`, `kubectl logs`.

**Q17. Useful one-liners?** `grep -rn "ERROR" /var/log | wc -l`; `ps aux | grep node`; `du -sh * | sort -h`; `awk '{print $1}' access.log | sort | uniq -c | sort -nr | head`.

**Q18. git merge vs rebase?** Merge preserves history with merge commit; rebase gives linear history by replaying commits; don't rebase shared branches.

**Q19. git reset vs revert vs checkout/restore?** reset moves branch pointer (rewrites history; --hard discards changes); revert creates a new commit undoing a change (safe for public history); restore/checkout discards working changes of files.

**Q20. git fetch vs pull?** fetch downloads remote changes only; pull = fetch + merge (or rebase).

**Q21. How to resolve merge conflicts?** Open conflicted files, choose/merge changes, remove markers, `git add`, continue merge/rebase, run tests.

**Q22. How to undo the last commit but keep changes?** `git reset --soft HEAD~1`. Recover lost work: `git reflog`.

**Q23. What is CI/CD?** CI: automatically build/test every change; CD: automatically deliver/deploy. Benefits: faster feedback, fewer integration bugs, repeatable releases.

**Q24. Blue-green vs canary vs rolling?** Rolling: replace instances gradually. Blue-green: full parallel env, instant switch/rollback. Canary: route small % traffic to new version, monitor, then expand.

**Q25. What is Infrastructure as Code?** Define infra in versioned code (Terraform) for reproducibility, review, automation.

**Q26. What is the 12-factor app?** Principles for cloud apps: config in env, stateless processes, backing services as attached resources, logs to stdout, disposability, dev/prod parity, etc.

**Q27. What is IAM / least privilege?** Identity and access management; give only the permissions needed; prefer roles over long-lived keys.

**Q28. Serverless pros/cons?** Pros: no server mgmt, auto-scale, pay per use. Cons: cold starts, time limits, vendor lock-in, harder local debug, stateless only.

**Q29. Environment variables vs config files?** Env vars for per-environment/secret config (12-factor); files for structured defaults; never commit secrets.

**Q30. How would you deploy a Node app to production?** Dockerize -> CI builds image -> push to registry -> deploy to ECS/K8s/VM behind ALB with HTTPS -> env config + secrets -> health checks -> logs/metrics -> autoscaling -> rollback plan.
