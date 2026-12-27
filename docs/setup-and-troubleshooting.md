# Setup and troubleshooting

## Install

1. **JDK 25** (21 works too): Eclipse Temurin from https://adoptium.net/. Check with `java -version`.
2. **A browser:** Chrome, Firefox or Edge. Selenium Manager downloads the matching driver on the
   first run (and the browser too, if none is installed).
3. **Git**, and **Docker** only for the Selenium Grid lesson.

No Maven install is needed: `./mvnw` (macOS, Linux, Git Bash) or `mvnw.cmd` (Windows) downloads
Maven 3.10.3 the first time.

## Build and run

```
./mvnw -v                                   # Maven and Java versions
./mvnw test -Dsuite=suites/offline.xml             # first check: no browser needed
./mvnw test                                 # suites/certification.xml on Chrome
./mvnw test -Dsuite=suites/lessons.xml -Dheadless=true -Dlocal.browser=firefox
```

On JDK 21 add `-Djava.release=21`.

## IDE setup

**IntelliJ IDEA:** File > Open the folder, choose "Open as Project", trust the Maven project. Set the
project SDK to 25 (or 21 and change `java.release` in `pom.xml`). Right-click `suites/certification.xml` > Run.

**Eclipse:** File > Import > Maven > Existing Maven Projects. Install "TestNG for Eclipse" from the
Marketplace. Right-click `suites/certification.xml` > Run As > TestNG Suite. Eclipse files are not committed; the
import creates them from `pom.xml`.

**VS Code:** install the "Extension Pack for Java". Open the folder; the Testing view lists the
TestNG tests. Run suites from the terminal with `./mvnw`.

To pass a setting from the IDE, add it as a VM option, for example `-Dlocal.browser=firefox`.
Add `LT_USERNAME` and `LT_ACCESS_KEY` as environment variables of the run configuration.

## Selenium Grid in Docker

```
docker compose up -d                        # hub + Chrome + Firefox nodes; UI at http://localhost:4444/ui
./mvnw test -Dgrid.url=http://localhost:4444
./mvnw test -Dgrid.url=http://localhost:4444 -Dlocal.browser=firefox
docker compose down
```

The compose file uses host networking, which works on Linux. On Docker Desktop (Windows, macOS)
remove `network_mode: host`, publish port 4444 on the hub, set `SE_EVENT_BUS_HOST: selenium-hub`
on the nodes, and run the tests with
`-Dpractice.bind=0.0.0.0 -Dpractice.host=host.docker.internal` so the browsers in the containers
can reach the practice site on your machine.

## LambdaTest

1. Sign in to LambdaTest (TestMu AI) and copy the user name and access key from Account Settings.
2. Set `LT_USERNAME` and `LT_ACCESS_KEY` as environment variables (never in a file or in code).
3. `./mvnw test`: each `<test>` of `suites/certification.xml` runs on its own cloud browser and platform.

For CI, add both as repository secrets (Settings > Secrets and variables > Actions). The
`lambdatest-cloud` job then runs weekly and on "Run workflow".

If a key was ever committed, regenerate it in Account Settings first: the old key stays in git
history even after the file is fixed.

### LambdaTest Tunnel

The tunnel lets a cloud browser open pages on your machine, here the local practice site.

1. Download the tunnel program for your OS from the LambdaTest (TestMu AI) Tunnel documentation.
2. Start it with your credentials and a name, for example
   `LT --user $LT_USERNAME --key $LT_ACCESS_KEY --tunnelName selenium-101`.
3. Run `./mvnw test -Dlt.tunnel=true -Dlt.tunnel.name=selenium-101`. The tests then open the local
   practice site through the tunnel instead of the live playground.

## Troubleshooting

| Problem | Cause and fix |
|---|---|
| `Detected JDK ... requireJavaVersion` from the enforcer | JDK older than 21: install 21 or 25 |
| `release version 25 not supported` | JDK 21: add `-Djava.release=21` |
| `SessionNotCreatedException` locally | Browser missing or too old for its driver: update the browser; Selenium Manager fetches the driver |
| Edge fails to start in CI | First-run pages on a new runner: the options and the CI warm-up step handle it |
| `Could not start a new session` on the Grid | Grid not ready or no free slot: open http://localhost:4444/ui |
| The Grid browser cannot open the practice site | Docker Desktop: see the Grid section above |
| `401 Unauthorized` from the LambdaTest hub | Wrong or old access key, or the variables are not set in that shell |
| Live-site tests are skipped with "showed a bot check" | The playground's Cloudflare protection refused the automated browser (common from CI machines). This is not worked around; run on LambdaTest or from your own machine, or run lesson 1 on demoqa.com with `-Dscript.site=demoqa` |
| A live-site run fails but the local suite passes | The live page changed: compare its ids with `practice-site/` and update both |
| Tests share a browser or fail only in parallel | A driver kept in a static field: use `DriverContext` |
| `-Dtest=SomeTest` runs nothing | Tests are chosen by the suite file: write a small suite and pass `-Dsuite=` |
