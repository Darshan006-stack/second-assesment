# second-assesment - Calculator CI Pipeline (Git + GitHub + Jenkins + SonarQube)

Project layout:

```
second-assesment/
├── Jenkinsfile
├── pom.xml
├── .gitignore
├── README.md
└── src/
    ├── main/java/calci.java
    └── test/java/calcitest.java
```

NOTE: GitHub does not allow spaces in repo names. "second assesment" becomes **second-assesment**.

---------------------------------------------------------------------

## STEP 0 - Install prerequisites (once)

| Tool | Version | Check command |
|------|---------|---------------|
| JDK | 17 | `java -version` |
| Maven | 3.9+ | `mvn -version` |
| Git | any | `git --version` |
| Jenkins | LTS | http://localhost:8080 |
| SonarQube | Community | http://localhost:9000 |

Quick SonarQube with Docker (easiest):
```
docker run -d --name sonarqube -p 9000:9000 sonarqube:lts-community
```
Open http://localhost:9000 (login admin / admin, then set a new password).

---------------------------------------------------------------------

## STEP 1 - Local Git repository  (checklist item 1)

Open a terminal in the project folder (`second-assesment`):

```
git config --global user.name  "Your Name"
git config --global user.email "you@example.com"

git init
git add .
git commit -m "Initial commit: calculator with unit tests and Jenkinsfile"
git branch -M main
git log --oneline
```
Verify locally before going further:
```
mvn clean test
```
Expected: `Tests run: 5, Failures: 0`.

---------------------------------------------------------------------

## STEP 2 - Push code to GitHub  (checklist item 2)

1. Go to https://github.com -> **New repository**.
2. Repository name: `second-assesment`. Keep it empty (no README / .gitignore). Create.
3. Create a Personal Access Token: GitHub -> Settings -> Developer settings ->
   Personal access tokens -> Tokens (classic) -> Generate. Scope: `repo`. Copy it.
4. Push:
```
git remote add origin https://github.com/<your-username>/second-assesment.git
git push -u origin main
```
(Username = your GitHub username, Password = the token.)
5. Refresh the GitHub page - you should see calci.java, calcitest.java, Jenkinsfile, pom.xml.

---------------------------------------------------------------------

## STEP 3 - SonarQube setup (token + project)

1. Open http://localhost:9000 and log in.
2. Top right avatar -> **My Account -> Security -> Generate Tokens**.
   Name: `jenkins-token`, Type: User/Global Analysis token. Copy the token.
3. (Optional) Create the project manually: Projects -> Create project -> Manually ->
   Project key `second-assesment`. (It is also created automatically on first analysis.)

---------------------------------------------------------------------

## STEP 4 - Jenkins configuration  (checklist item 3)

### 4.1 Install plugins
Manage Jenkins -> Plugins -> Available plugins. Install and restart:
- Git plugin
- GitHub plugin
- Pipeline
- SonarQube Scanner for Jenkins
- JUnit (usually pre-installed)

### 4.2 Configure tools
Manage Jenkins -> **Tools**:
- **JDK installations** -> Add JDK -> Name: `JDK17` -> untick "Install automatically" and set JAVA_HOME
  (or tick auto-install and choose Java 17).
- **Maven installations** -> Add Maven -> Name: `Maven3` -> tick "Install automatically" -> version 3.9.x.

Names must match the `tools { }` block in the Jenkinsfile exactly.

### 4.3 Add credentials
Manage Jenkins -> Credentials -> System -> Global credentials -> Add Credentials:
- **GitHub** (only needed if repo is private): Kind = Username with password,
  Username = GitHub username, Password = GitHub token, ID = `github-creds`.
- **SonarQube**: Kind = **Secret text**, Secret = Sonar token from Step 3,
  ID = `sonar-token`.

### 4.4 Connect Jenkins to SonarQube
Manage Jenkins -> **System** -> section "SonarQube servers":
- Tick "Environment variables".
- Add SonarQube -> Name: `SonarQube` (must match Jenkinsfile)
- Server URL: `http://localhost:9000`
- Server authentication token: choose `sonar-token`
- Save.

### 4.5 Connect Jenkins to GitHub
Manage Jenkins -> System -> "GitHub" -> Add GitHub Server -> API URL
`https://api.github.com` -> (optional) add credentials -> Save.

### 4.6 Create the pipeline job
1. Dashboard -> **New Item** -> name `second-assesment-pipeline` -> **Pipeline** -> OK.
2. Build Triggers: tick **Poll SCM**, schedule `H/2 * * * *`
   (and "GitHub hook trigger for GITScm polling" if you use a webhook).
3. Pipeline section:
   - Definition: **Pipeline script from SCM**
   - SCM: **Git**
   - Repository URL: `https://github.com/<your-username>/second-assesment.git`
   - Credentials: `github-creds` (if private)
   - Branch Specifier: `*/main`
   - Script Path: `Jenkinsfile`
4. Save.

### 4.7 (Optional) GitHub webhook
Needs a public URL (e.g. `ngrok http 8080`). GitHub repo -> Settings -> Webhooks -> Add:
Payload URL `https://<public-url>/github-webhook/`, content type `application/json`, event "push".
If Jenkins is only on localhost, skip this - Poll SCM does the job.

---------------------------------------------------------------------

## STEP 5 - Run the Jenkins pipeline  (checklist item 4)

1. Open the job -> **Build Now**.
2. Click build #1 -> **Console Output**.
3. Expected stages (all green): Checkout -> Build -> Test -> SonarQube Analysis -> Quality Gate.
4. Final console line: `Finished: SUCCESS`.
5. Take a screenshot of the Stage View for your submission.

Trigger a second run by changing code and pushing:
```
git add .
git commit -m "Update calculator"
git push
```
Jenkins will start a build automatically within ~2 minutes.

---------------------------------------------------------------------

## STEP 6 - SonarQube report  (checklist item 5)

Open http://localhost:9000 -> Projects -> `second-assesment`.
You will see: Quality Gate (Passed/Failed), Bugs, Vulnerabilities, Code Smells,
Coverage (from JaCoCo), Duplications. Take a screenshot.

Direct link: `http://localhost:9000/dashboard?id=second-assesment`

---------------------------------------------------------------------

## FINAL CHECKLIST

- [ ] Local Git repo created and committed (`git log`)
- [ ] Code pushed to GitHub repo `second-assesment`
- [ ] Jenkins and GitHub configurations done (plugins, tools, credentials, SonarQube server, job)
- [ ] Jenkins pipeline executed successfully
- [ ] SonarQube report generated

## Troubleshooting

| Problem | Fix |
|---------|-----|
| `Tool type "maven" does not have an install of "Maven3"` | Tool name in Jenkins must be exactly `Maven3` / `JDK17` |
| `No tests run` | Surefire includes `**/calcitest.java` in pom.xml - keep file name as is |
| `Unauthorized` from Sonar | Regenerate token, update `sonar-token` credential |
| `Invalid server name 'SonarQube'` | Check Step 4.4 name spelling |
| Quality Gate stage hangs | Needs SonarQube webhook: Sonar -> Administration -> Configuration -> Webhooks -> `http://<jenkins-url>:8080/sonarqube-webhook/` |
| Push rejected / auth fail | Use the GitHub token as the password, not your account password |
