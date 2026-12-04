# Behavioral, HR, Resume & Project Deep-Dive

## 1. STAR framework
**S**ituation (1-2 sentences) -> **T**ask (your responsibility) -> **A**ction (what *you* did - 60% of the answer; use "I" not "we") -> **R**esult (measurable: %, time, users, learning). 2 minutes max. Prepare a **story bank** of 6-8 stories that can be reused:
1. Technical challenge you solved  2. Conflict with teammate  3. Failure/mistake + learning  4. Leadership/initiative without authority  5. Tight deadline/pressure  6. Learning a new tech quickly  7. Disagreeing with a decision (disagree and commit)  8. Helping/mentoring someone  9. Proudest project  10. Handling ambiguity.

## 2. Self-introduction template (60-90 sec)
"I'm <name>, a <final-year student / developer> with <X> experience in <stack>. I've built <project 1 with metric> and <project 2>. I enjoy <area: backend/system design/DSA>. Recently I <learning/achievement>. I'm excited about this role because <specific reason about the company/team>."

## 3. Project deep-dive (they WILL grill you)
Be ready to answer for each project:
- Problem, users, why you built it. Your exact role.
- Architecture diagram (frontend, backend, DB, auth, deployment).
- Why each tech (why Postgres not Mongo? why JWT? why Redis?).
- Data model and 2 hardest queries. Indexes used.
- Hardest bug / biggest challenge / tradeoff.
- Scaling: what breaks at 10x/100x users? How would you fix it?
- Security: auth, validation, secrets. Testing and deployment (CI/CD).
- What you would improve; what you learned.
Rule: never list a technology on your resume that you cannot discuss for 5 minutes.

## 4. Resume checklist (1 page for < 3 yrs experience)
- Header: name, email, phone, GitHub, LinkedIn, portfolio. No photo/DOB/address needed.
- Order: Education (if fresher) -> Projects -> Skills -> Experience/Internships -> Achievements.
- Bullet formula: **Action verb + what + how (tech) + measurable impact.** e.g. "Reduced API latency from 800 ms to 120 ms by adding Redis cache-aside and composite indexes on a 2M-row Postgres table."
- Quantify (users, QPS, %, time saved). ATS-friendly (simple format, PDF, standard headings, keywords from the job description).
- Skills grouped: Languages, Frameworks, Databases, Tools/Cloud. No skill bars/ratings.
- Proofread; consistent tense; no typos; links work; GitHub README polished with screenshots.

## 5. Common HR questions (prepare 90-second answers)
- Tell me about yourself. | Why this company/role? | Strengths and weaknesses (real weakness + what you do about it). | Where do you see yourself in 5 years? | Why should we hire you? | Why are you leaving (current job)? | Biggest achievement. | Tell me about a failure. | How do you handle pressure/deadlines? | How do you handle conflict? | How do you prioritize? | How do you learn new tech? | What do you do outside work? | Salary expectations (research range; give a range; "open to discuss based on role and growth"). | Any questions for us?
- **Questions to ask them:** team structure & tech stack; what does success in first 6 months look like; code review/testing/deployment practices; on-call; growth/mentorship; biggest technical challenge currently.

## 6. Interview-day communication rules
- Think out loud; clarify before coding; state assumptions; test with examples; if stuck, say what you're considering; accept hints gracefully.
- Be honest ("I haven't used X, but here's how I'd approach it").
- Never badmouth previous employers/teammates.
- Time management in coding rounds: 5 min clarify, 10 min approach, 20 min code, 5-10 min test.
- Online assessment tips: read constraints, handle edge cases, practise on the platform's editor (HackerRank/Codility/CodeSignal).

## 7. Negotiation & offers (short)
Know market range (levels.fyi, Glassdoor, AmbitionBox in India), compare total comp (base + bonus + equity + joining bonus), ask for time, be polite, get it in writing. Evaluate team/growth, not only the number.

## 8. Interview process overview (typical SDE-1)
Resume shortlist -> Online assessment (DSA + sometimes MCQs: OS/DBMS/CN/aptitude) -> Technical round 1 (DSA) -> Round 2 (DSA/CS fundamentals + projects) -> LLD/HLD (SDE-1: LLD more common, simple HLD for some) -> Hiring manager/behavioral -> HR.
