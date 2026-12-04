# Docker, Linux, Git, CI/CD & Cloud Basics - Concepts

# PART A - Docker & Containers
## 1. Why containers
Package app + dependencies + runtime into one portable unit. Containers share the host kernel (lightweight, start in seconds) unlike VMs (own guest OS + hypervisor). Built on Linux **namespaces** (isolation: pid, net, mnt, user...) and **cgroups** (resource limits).

## 2. Core terms
- **Image**: read-only layered template. **Container**: running instance of an image (adds writable layer). **Dockerfile**: build recipe. **Registry**: Docker Hub/ECR/GHCR. **Volume**: persistent data outside the container lifecycle. **Network**: bridge (default), host, none, overlay.
- Layers are cached; order Dockerfile instructions from least to most frequently changing.

## 3. Dockerfile essentials
```dockerfile
FROM node:20-alpine AS build          # base image (multi-stage)
WORKDIR /app
COPY package*.json ./                  # copy manifests first -> cache npm install
RUN npm ci
COPY . .
RUN npm run build

FROM node:20-alpine                    # small runtime image
WORKDIR /app
ENV NODE_ENV=production
COPY --from=build /app/dist ./dist
COPY --from=build /app/node_modules ./node_modules
USER node                              # don't run as root
EXPOSE 3000
HEALTHCHECK CMD wget -qO- http://localhost:3000/health || exit 1
CMD ["node", "dist/server.js"]
```
- `CMD` = default command (overridable); `ENTRYPOINT` = fixed executable (CMD gives default args). `COPY` vs `ADD` (ADD also extracts tars/URLs - prefer COPY). `ARG` build-time vs `ENV` runtime. `.dockerignore` to exclude node_modules, .git, secrets.
- Use exec form `CMD ["node","app.js"]` so signals (SIGTERM) reach the process.

## 4. Commands to know
```bash
docker build -t myapp:1.0 .
docker run -d -p 8080:3000 --name web -e KEY=val -v data:/var/lib/data --restart unless-stopped myapp:1.0
docker ps -a ; docker logs -f web ; docker exec -it web sh
docker stop/start/rm web ; docker images ; docker rmi
docker volume ls ; docker network ls ; docker inspect web
docker system prune -a            # clean unused
docker compose up -d --build ; docker compose down -v ; docker compose logs -f
docker tag myapp:1.0 user/myapp:1.0 ; docker push user/myapp:1.0
```
`-p host:container` publishes ports. Containers on the same user-defined network resolve each other by service name (DNS).

## 5. docker-compose sample
```yaml
services:
  api:
    build: .
    ports: ["3000:3000"]
    environment:
      DATABASE_URL: postgres://app:secret@db:5432/app
    depends_on: [db, cache]
  db:
    image: postgres:16
    environment: { POSTGRES_USER: app, POSTGRES_PASSWORD: secret, POSTGRES_DB: app }
    volumes: [pgdata:/var/lib/postgresql/data]
  cache:
    image: redis:7
volumes:
  pgdata:
```
## 6. Best practices
Small base images (alpine/distroless), multi-stage builds, pin versions (not `latest`), run as non-root, one process per container, no secrets in image (use env/secrets manager), scan images (Trivy), health checks, log to stdout, set resource limits.

## 7. Kubernetes (basic awareness)
Orchestrates containers across nodes. **Pod** (smallest unit, 1+ containers), **Deployment** (replicas + rolling updates), **ReplicaSet**, **Service** (stable virtual IP/DNS, load balances to pods; ClusterIP/NodePort/LoadBalancer), **Ingress** (HTTP routing), **ConfigMap/Secret**, **Namespace**, **HPA** (autoscaling), **Volumes/PV/PVC**, **StatefulSet**, **Job/CronJob**, probes (liveness, readiness). `kubectl get/describe/logs/apply`. Control plane: API server, etcd, scheduler, controller manager; node: kubelet, kube-proxy.

# PART B - Linux & Shell
- Filesystem: `/` root, `/etc` config, `/var/log` logs, `/home`, `/usr`, `/tmp`, `/proc`, `/dev`.
- Navigation/files: `ls -la`, `cd`, `pwd`, `cp`, `mv`, `rm -rf`, `mkdir -p`, `touch`, `cat`, `less`, `head`, `tail -f`, `find / -name x`, `ln -s`.
- Text: `grep -rn "text" .`, `sed 's/a/b/g'`, `awk '{print $1}'`, `cut`, `sort | uniq -c | sort -nr`, `wc -l`, `xargs`, pipes `|`, redirection `> >> 2>&1`.
- Permissions: `rwx` for user/group/other; `chmod 755 file` (7=rwx,5=r-x), `chown user:group`, `sudo`. umask. SUID.
- Processes: `ps aux`, `top/htop`, `kill -9 PID`, `jobs`, `bg/fg`, `nohup cmd &`, `systemctl status/start/enable svc`, `journalctl -u svc -f`.
- Network: `curl`, `wget`, `ping`, `ss -tulpn`, `netstat`, `ip a`, `dig`, `ssh user@host`, `scp`, `rsync`, `iptables/ufw`.
- Disk/memory: `df -h`, `du -sh *`, `free -m`, `lsblk`.
- Package mgmt: `apt/yum/apk`. Env vars: `export X=1`, `env`, `.bashrc`. Cron: `crontab -e` (`*/5 * * * * cmd`).
- Shell scripting: shebang `#!/bin/bash`, variables, `if [ -f x ]`, loops, functions, `$?` exit code, `set -euo pipefail`.
- SSH keys: `ssh-keygen`, public key in `~/.ssh/authorized_keys`.

# PART C - Git
- Areas: working dir -> staging (index) -> local repo -> remote.
- Basics: `git init/clone`, `status`, `add`, `commit -m`, `log --oneline --graph`, `diff`, `push`, `pull` (= fetch + merge), `fetch`.
- Branching: `git switch -c feature`, `merge`, `rebase`, `cherry-pick`, `stash`, `tag`.
- **Merge vs rebase**: merge keeps history (merge commit); rebase rewrites commits linearly on new base - never rebase shared/public branches.
- Undo: `git restore file`, `git reset --soft/--mixed/--hard HEAD~1`, `git revert <sha>` (safe for shared history), `git commit --amend`, `git reflog` (recover lost commits), `git clean`.
- Conflicts: edit markers `<<<<<<<`, `=======`, `>>>>>>>`, then `git add` + `git commit`/`rebase --continue`.
- Workflows: feature branch + PR + code review; trunk-based; GitFlow. Conventional commits. `.gitignore`. Hooks (pre-commit). `git bisect` finds the bad commit.
- `fork` vs `clone` vs `branch`; `origin/upstream`.

# PART D - CI/CD & DevOps
- **CI**: on each push, automatically build + lint + test (fast feedback). **CD**: Continuous Delivery (deployable anytime, manual release) / Deployment (auto to prod).
- Pipeline: checkout -> install -> lint -> unit tests -> build -> docker build/push -> deploy to staging -> integration/e2e -> deploy prod.
- Tools: GitHub Actions, GitLab CI, Jenkins, CircleCI, ArgoCD.
```yaml
# .github/workflows/ci.yml
name: CI
on: [push, pull_request]
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with: { node-version: 20, cache: npm }
      - run: npm ci
      - run: npm test
```
- Deployment strategies: rolling, blue-green (two envs, switch traffic), canary (small % first), feature flags, rollback.
- **Infrastructure as Code**: Terraform, CloudFormation, Ansible. **Config**: 12-factor app (config in env, stateless processes, logs as streams, dev/prod parity).
- **Observability**: logs, metrics, traces; alerting; dashboards.
- Environments: dev/staging/prod; secrets management (Vault, AWS Secrets Manager).

# PART E - Cloud basics (AWS-flavoured, concepts transfer to GCP/Azure)
- **Compute**: EC2 (VMs), Lambda (serverless functions), ECS/EKS (containers), Elastic Beanstalk. **Storage**: S3 (objects), EBS (block), EFS (file). **DB**: RDS, DynamoDB, ElastiCache, Aurora. **Network**: VPC, subnets (public/private), security groups, Route 53 (DNS), CloudFront (CDN), ELB/ALB, API Gateway. **Messaging**: SQS, SNS, Kinesis. **Security**: IAM (users, roles, policies - least privilege), KMS.
- Regions vs Availability Zones. Auto Scaling Groups. IaaS vs PaaS vs SaaS. Serverless trade-offs (cold starts, vendor lock-in, no server mgmt).
