# Student Monitoring · v1.0.0

Manage student records in the browser and see how long each API endpoint takes to respond. Spring Boot serves the HTML, CSS and JavaScript interface and validates requests. Spring Data JPA stores records in H2 or MySQL. Prometheus collects Micrometer measurements for Grafana.

[Java API documentation](docs/javadoc/index.html) · [Release notes](RELEASE.md) · [Grafana dashboard configuration](monitoring/dashboards/latency.json)


## Quick start for reviewers

From the folder containing pom.xml, use JDK 21 and Maven 3.9 or open StudentApplication in IntelliJ and run its main method. The default profile uses H2 in memory. It starts with an empty student table and needs no MySQL server, credentials, Docker or frontend build.

```sh
mvn clean verify
java -jar target/student-monitoring-1.0.0.jar
```

Visit [the directory](http://localhost:8080/). Add a fictional student, search by course, edit the row, reload the page and delete the record. Try a blank name or invalid email. Records survive a page refresh and reset on application restart. Check [health](http://localhost:8080/actuator/health) and [metrics](http://localhost:8080/actuator/prometheus). Stop with Ctrl+C before starting Docker.

The automated Java tests cover repository persistence, validation, missing IDs, the web interface entry point and a complete API create/read/update/delete cycle. The optional command `node tests/frontend.cjs` exercises the JavaScript with mocked API responses.

## Optional MySQL persistence

Run schema.sql in MySQL Workbench and grant your local app user access to student_db. Set DB_USERNAME and DB_PASSWORD through your local environment and start with `java -jar target/student-monitoring-1.0.0.jar --spring.profiles.active=mysql`. Override DB_URL if MySQL is outside localhost:3306. Keep credentials outside the repository.

## Full monitoring stack on Windows

Start Docker Desktop with Linux containers. Open PowerShell in the extracted directory containing compose.yaml. Use the same terminal for these commands. The password is randomly generated for this local session. The dashboard uses anonymous read-only access.

```powershell
$env:GRAFANA_PASSWORD = [guid]::NewGuid().ToString('N')
docker compose up -d --build
docker compose run --rm verify
```

The first run downloads images and Maven dependencies. The Dockerfile runs Maven tests before packaging. The verifier waits up to 150 seconds, sends GET requests, checks the histogram, checks the Prometheus target, reads the provisioned Grafana data source and dashboard, then executes all four panel queries directly against Prometheus. Look for PASS. A GitHub Actions workflow repeats this on push and pull requests.

| Page | What to check |
| --- | --- |
| [Student app](http://localhost:8080/) | Refresh records or add a sample student |
| [Raw metrics](http://localhost:8080/actuator/prometheus) | Find http_server_requests_seconds_bucket after traffic |
| [Prometheus targets](http://localhost:9090/targets) | student-api should be UP |
| [Grafana dashboard](http://localhost:3000/d/student-latency/student-api-latency) | Check mean, p95, latency by endpoint and requests per second |

## Demonstrate collection

Open the dashboard and run the following for a minute in PowerShell. This reads the list without changing records.

```powershell
1..60 | ForEach-Object {
    Invoke-RestMethod http://localhost:8080/api/students | Out-Null
    Start-Sleep -Seconds 1
}
```

Prometheus scrapes app:8080/actuator/prometheus every 5 seconds on the Compose network. Grafana queries Prometheus at http://prometheus:9090. Charts use a one-minute window and filter to student endpoints so monitoring requests do not distort latency. Mean is total request duration divided by request count over the window. P95 is estimated from histogram buckets. Low traffic makes it less stable. Idle periods can show gaps. Save screenshots of the UP target and live dashboard for submission.

## Troubleshooting and cleanup

- Run `docker compose ps` and `docker compose logs --tail 80` to diagnose startup issues. Stop conflicting programs using ports 8080, 9090 or 3000.
- If you open a fresh terminal, set GRAFANA_PASSWORD again. Re-run verify to produce traffic.
- Stop with `docker compose down`. This local demo uses in-memory H2. App data disappears on restart. For persistent data, use the MySQL profile above. Compose targets the containerized app by default.
- This demo binds published ports to localhost. Do not expose the unauthenticated app, metrics or anonymous dashboard publicly.


## Try a complete workflow

Open the student app. Enter a sample name, email and course. Choose **Add student**, then **Edit**, change the course and choose **Save changes**. Refresh the list to confirm the new value. Select **Delete** and confirm to remove the record.

Use PowerShell to exercise the same endpoints. This example deletes only the record it creates.

```powershell
$url = 'http://localhost:8080/api/students'
$demo = @{name='Demo Student'; email='demo@example.com'; course='EXTC'}
$s = Invoke-RestMethod $url -Method Post -ContentType 'application/json' -Body ($demo | ConvertTo-Json)
$item = "$url/$($s.id)"
Invoke-RestMethod $item
$demo.course = 'Computer Science'
Invoke-RestMethod $item -Method Put -ContentType 'application/json' -Body ($demo | ConvertTo-Json)
Invoke-RestMethod $item -Method Delete
```

| Method | Path | Expected result |
| --- | --- | --- |
| GET | /api/students | 200, list |
| GET | /api/students/{id} | 200, one student |
| POST | /api/students | 201, generated ID |
| PUT | /api/students/{id} | 200, updated fields |
| DELETE | /api/students/{id} | 204, empty body |

All three fields are required. Invalid requests return 400 with a JSON error. An unknown record returns 404. Run the included Postman collection in order for more examples.

## Java documentation and release

Open [index.html](docs/javadoc/index.html) locally after extraction. GitHub shows tracked HTML as source. The bundled JDK 21 preview documents the application classes with temporary framework symbols for offline generation. The release workflow rebuilds the site with Maven dependencies and publishes javadoc.zip alongside the executable JAR. For a local rebuild with JDK 21 and Maven, run:

```sh
mvn clean verify javadoc:javadoc -Ddoclint=none
```

On GitHub, push main before the annotated v1.0.0 tag. The tag workflow builds the application, tests monitoring, regenerates Javadoc and creates a release only after successful checks. View logs under Actions. The JAR runs with an in-memory database by default. Use the source archive for the complete container demo.
