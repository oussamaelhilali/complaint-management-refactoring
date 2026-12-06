# Online Complaint Management System — Refactoring Project

A Java console application for registering, tracking, and managing
complaints, refactored to improve separation of responsibilities,
testability, and enforcement of complaint lifecycle rules.

This repository contains an academic refactoring of an existing project.
The application retains its console interface, file persistence, and
existing user and administrator workflows.

## Requirements

- JDK 17
- Apache Maven
- Git, if cloning the repository
- Docker, only for the optional container execution

Check your Java and Maven installation:

```shell
java -version
javac -version
mvn -version
```

Maven must use JDK 17. Internet access is needed for the first build
to download build plugins and test dependencies.

No database server or graphical interface is required.

## Download and build

Clone this repository:

```shell
git clone https://github.com/oussamaelhilali/complaint-management-refactoring.git
cd complaint-management-refactoring
```

Access must be granted before cloning if the repository is private.

If using a downloaded ZIP, extract it and open a terminal in the
directory containing pom.xml.

Build the application, run its tests, and generate coverage reports:

```shell
mvn clean verify
```

The generated application is:

```text
target/online-complaint-management-system.jar
```

## Run the application

From the project root:

```shell
java -jar target/online-complaint-management-system.jar
```

The main menu provides:

```text
1. Register (New User)
2. User Login
3. Admin Login
4. Exit
```

Enter the number of the action you want to perform.

### User workflow

1. Register a user account.
2. Select User Login and enter the registered credentials.
3. Submit a complaint with a title, description, category, and priority.
4. Keep the generated complaint ID.
5. View submitted complaints or track a complaint by its ID.
6. Give feedback while an owned complaint is RESOLVED.
7. Log out or exit through the menus.

### Administrator workflow

If no administrator account exists, startup creates this demonstration
account:

```text
Email: admin@system.com
Password: Admin@123
```

Choose Admin Login from the main menu.

Administrators can:

- View complaints.
- Filter by status, category, or priority.
- Assign complaints to staff.
- Change priority before closure.
- Start progress.
- Add a resolution note.
- Reject complaints with a reason.
- Close resolved or rejected complaints.
- Inspect complaint history and feedback.

Status changes must follow the permitted lifecycle transitions.

These credentials and the existing plaintext password storage are
suitable for an academic demonstration, not production use.

### Run a downloaded CI artifact

Download complaint-management-jar from a successful Java CI run
and extract its ZIP archive.

Open a terminal in the extracted directory containing the JAR:

```shell
java -jar online-complaint-management-system.jar
```

Java 17 is required. Maven and the source files are not required to run
this application JAR.

## Runtime files

Paths are relative to the terminal's current working directory.

Startup initializes the data directory and storage files. Logging
creates the logs directory when needed.

```text
data/
    users.dat
    complaints.dat
    status_history.dat
    feedback.dat

logs/
    app.log
```

Reusing the same working directory preserves application data between
runs. Running from a different directory uses a different set of
runtime files.

Generated runtime data, log files, and build output are excluded from Git.

File-access failures propagate as StorageException. Main reports fatal
storage failures and stops with a nonzero exit code.
Logging failures remain nonfatal warnings.

## Refactoring approach

| Original concern | Refactoring |
|---|---|
| Services coupled to concrete file storage | Introduced focused repository interfaces |
| User and complaint persistence grouped together | Extracted file repository implementations |
| Startup mixed with console interaction | Extracted ConsoleApplication |
| Complaint display mixed with interaction | Extracted ComplaintPrinter |
| Transition rules separate from unrestricted status mutation | Enforced transitions through Complaint and state-specific behavior |
| Saved state reconstructed through business actions | Introduced a dedicated reconstruction factory |
| Repeated menu dispatch switches | Introduced registered menu commands |
| Repeated filtering pipelines | Introduced interchangeable filtering strategies |
| Storage errors hidden from callers | Propagated storage failures and tested startup failure |
| Standalone execution lacked a log directory | Created the directory before appending logs |

Bug corrections are distinguished from structural refactorings
in the baseline review.

## Design patterns

| Pattern | Classification | Implementation |
|---|---|---|
| Repository | Architectural | UserRepository and ComplaintRepository |
| State | GoF behavioral, enum-based | ComplaintState, ComplaintStatus, and Complaint |
| Facade | GoF structural role | FileManager delegates to focused repositories |
| Command | GoF behavioral, callback-based | MenuCommand and CommandMenu |
| Strategy | GoF behavioral, callback-based | ComplaintFilter and ComplaintFilters |

Constructor injection and the named static reconstruction factory are
supporting techniques, not additional GoF patterns.

See [Design patterns and SOLID](docs/patterns-and-solid.md) for
participants, evidence, tradeoffs, and remaining limitations.

## Project structure

```text
.github/workflows/       Continuous integration and container verification
src/main/                Application startup
src/console/             Interaction, menu commands, and display
src/model/               Domain objects and complaint states
src/service/             Application rules
src/service/filter/      Filtering strategies
src/repository/          Persistence contracts and file implementations
src/exception/           Application exceptions
src/utility/             Input, validation, IDs, and logging
tests/                   Automated tests
docs/                    Refactoring documentation and report
docs/uml/                Class and behavior diagrams
Dockerfile               Multi-stage container build
.dockerignore            Restricted container build context
.gitattributes           Binary-file handling for PDFs
pom.xml                  Maven build and coverage configuration
```

This project explicitly configures Maven to use src and tests as its
source directories.

## Tests

Run the complete test suite:

```shell
mvn test
```

Perform a clean build, run tests, and generate coverage reports:

```shell
mvn clean verify
```

The latest recorded local clean verify build passed **113 tests** with
zero failures, errors, or skipped tests.

Coverage includes:

- Registration and authentication.
- Complaint submission and lifecycle workflows.
- All 36 pairs of complaint statuses.
- Complaint, history, and feedback persistence.
- Feedback timestamp preservation and older record compatibility.
- Storage initialization and file-access failures.
- Complaint formatting and menu command dispatch.
- Filtering strategies and compatibility with existing filter methods.
- Application startup and interaction in separate Java processes.
- Complaint history and feedback persistence across an application restart.
- Invalid staff names, empty resolution notes, and empty rejection reasons.
- Out-of-range ratings and forbidden complaint updates.
- Missing complaint handling.
- Rejection followed by closure.
- Generic status updates with default or supplied history notes.

Rejected service actions are checked for unchanged complaint state and
absence of storage writes.

File persistence tests use temporary directories. Service tests use
repository substitutes where appropriate.

Test reports are generated in:

```text
target/surefire-reports/
```

### Testing approach and TDD evidence

The approach combines regression tests around existing behavior with
selected test-first defect corrections.

Feedback timestamp persistence, storage failure propagation, and
standalone log-directory creation were observed failing before their
fixes and passing afterward.

This provides evidence of selected red-green cycles. It is not a claim
that every change followed strict TDD.

## Measured test coverage

JaCoCo generates coverage reports during:

```shell
mvn clean verify
```

Open the HTML report at:

```text
target/site/jacoco/index.html
```

The latest local 113-test run measured:

| Metric | Covered | Total | Coverage |
|---|---:|---:|---:|
| Lines | 804 | 882 | 91.2% |
| Branches | 198 | 236 | 83.9% |

Coverage includes application subprocesses launched by the startup tests.

No application classes are explicitly excluded from the coverage report.
Coverage identifies exercised code; it does not prove that every
assertion or business rule is correct.

## Continuous integration

[View GitHub Actions runs](https://github.com/oussamaelhilali/complaint-management-refactoring/actions)

### Java CI

The workflow builds and tests the project using Java 17 on:

- Ubuntu
- Windows

It runs for pushes to main, pull requests targeting main,
and manual execution.

It executes Maven clean verify and is configured to upload:

- Test reports for both operating systems.
- JaCoCo coverage reports for both operating systems.
- The application JAR from successful non-pull-request Linux builds.

Artifacts are retained for 14 days. Build outputs can also be reproduced
locally from the source using Maven.

[Verified cross-platform run for commit 8935639](https://github.com/oussamaelhilali/complaint-management-refactoring/actions/runs/47700282819)

Both operating-system jobs succeeded for commit 8935639, with test reports,
coverage reports, and the application JAR available as artifacts.

### Docker verification

A separate workflow is configured to:

1. Build the Docker image, running Maven tests during the build.
2. Start the packaged application and exit through option 4.
3. Check that no logging failure is reported.
4. Run two containers sharing named volumes.
5. Verify that the administrator account persists between those runs.
6. Verify that user data and application logs exist in the volumes.
7. Upload container output for inspection.

Container verification succeeded for commit 8935639, including startup,
normal exit, and data/log persistence checks.

[Verified Docker run](https://github.com/oussamaelhilali/complaint-management-refactoring/actions/runs/47700282877)
Local Docker execution has not been tested.

These workflows provide automatic builds, tests, and build artifacts.
They do not deploy a running service.

## Optional Docker execution

Docker packages the existing console application without changing
its features. Normal Maven and Java execution remain available.

A multi-stage build runs Maven clean verify, then copies the application
JAR into a Java 17 runtime image. The application runs as a non-root user.

With Docker installed and running, build from the project root:

```shell
docker build -t complaint-management .
```

Run interactively with persistent data and log volumes:

```shell
docker run --rm -it -v complaint-data:/app/data -v complaint-logs:/app/logs complaint-management
```

The named volumes preserve data and logs when the container is removed.
Omitting the volumes makes those files temporary with the container.

No network ports are exposed because the application uses console input.

The base image tags specify Maven and Java variants but are not pinned
to immutable image digests.

## API scope

No HTTP API was introduced.

The existing application uses console input and local file storage.
Adding network endpoints would expand its functionality beyond this
refactoring scope.

Internal Java service and repository interfaces remain available
to their callers.

## Diagrams and documentation

- [Baseline review and refactoring history](docs/baseline-review.md)
- [Original class diagram](docs/uml/class-before.md)
- [Proposed architecture checkpoint](docs/uml/class-proposed.md)
- [Class diagrams after refactoring](docs/uml/class-after.md)
- [Complaint lifecycle state diagram](docs/uml/complaint-lifecycle.md)
- [Complaint submission sequence diagram](docs/uml/complaint-submission.md)
- [Design patterns and SOLID assessment](docs/patterns-and-solid.md)
- [Short refactoring report](docs/refactoring-report.md)
- [Short refactoring report (PDF)](docs/refactoring-report.pdf)
- [Detailed refactoring report (PDF, 20 pages)](docs/comprehensive-refactoring-report.pdf)

Diagrams use Mermaid fenced blocks. View them on GitHub or in a
Markdown preview with Mermaid support.

## Known limitations

- The interface remains a console application.
- Passwords remain stored as plaintext, with a demonstration admin account.
- File persistence has no transactions, automatic rollback, or
  coordination between concurrent application instances.
- Malformed-record handling is limited.
- Some models and services expose mutable data.
- ConsoleApplication still groups several menus and action handlers.
- Passing tests and high coverage do not establish the absence of defects.

These are documented limits of the current academic refactoring scope.

## Attribution

The original application README credits Shravani Margal.

Original source project:
[shravani358/online-complaint-management-system-java](https://github.com/shravani358/online-complaint-management-system-java)

This repository records the subsequent refactoring, automated tests,
build configuration, CI workflows, container packaging, and accompanying
documentation.

The original application is not claimed as newly authored work.