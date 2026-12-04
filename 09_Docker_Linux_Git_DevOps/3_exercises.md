# Docker / Linux / Git / DevOps - Exercises

## Docker labs
1. Write a Dockerfile for a Node/Python/Java Hello-World API; build, run, curl it.
2. Convert it into a multi-stage build; compare image sizes (`docker images`).
3. Add a Postgres + Redis via docker-compose; connect from the API using service names; persist DB with a volume; restart containers and verify data stays.
4. Add a healthcheck and `restart: unless-stopped`; kill the process inside the container; watch it recover.
5. Put nginx in front of 2 replicas of your API (`docker compose up --scale api=2`), verify round robin by returning hostname.
6. Use `.dockerignore`; show how the build context shrinks. Scan your image with Trivy.
7. Push the image to Docker Hub or GHCR with a version tag.
8. (Optional) Run it on a local Kubernetes (kind/minikube): Deployment (3 replicas) + Service + readiness probe; do a rolling update.

## Linux drills
1. In a folder of log files: count the "ERROR" lines per file; find the top 5 IPs in an access log (`awk | sort | uniq -c | sort -nr | head`).
2. Create a user, a group, set directory permissions so only the group can write.
3. Write a bash script that backs up a directory to `backup_YYYYMMDD.tar.gz` and deletes backups older than 7 days; schedule it with cron.
4. Start a background process, find its PID, send SIGTERM, then SIGKILL; check `/proc/<pid>`.
5. Set up SSH key login to a VM (or a local container), disable password auth.

## Git drills (use https://learngitbranching.js.org for the full set)
1. Create a repo, make 3 branches, merge one with a conflict and resolve it.
2. Rebase a feature branch onto main; compare `git log --graph` with the merge version.
3. Accidentally `reset --hard`; recover with `git reflog`.
4. Squash last 3 commits with `git rebase -i HEAD~3`.
5. Use `git bisect` on a repo with an intentionally broken commit.
6. Open a PR on a practice repo, request a review, address comments.

## CI/CD
1. Add a GitHub Actions workflow to your project: install, lint, test, build, upload artifact.
2. Extend: build and push the Docker image on tag, deploy to a free tier (Render/Railway/Fly/Cloud Run).
3. Add a status badge to README.

## Cloud (free tier)
Deploy a static site on S3/CloudFront or Netlify/Vercel; deploy an API on a VM with nginx + HTTPS (Let's Encrypt); set a budget alert so you never get a surprise bill.
