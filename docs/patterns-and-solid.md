# Design patterns and SOLID

## Implemented patterns

### Repository — architectural pattern

Problem:
Services depended directly on a concrete class containing all file logic.

Implementation:
UserService depends on UserRepository.
ComplaintService depends on ComplaintRepository.
FileUserRepository and FileComplaintRepository implement file storage.
Tests provide implementations that store data in memory.

Benefit:
Application rules can be tested without reading or writing application data.

Tradeoff:
The current contracts load and save whole collections. They are designed
for this small file-based application, not a general database framework.

### State — enum-based GoF variant

Problem:
ComplaintService contained a large switch describing allowed transitions,
while Complaint exposed an unrestricted status setter.

Implementation:
ComplaintState defines transition behavior.
Each ComplaintStatus constant supplies its own implementation.
Complaint is the context: transitionTo() delegates permission checking
to the current status before changing state.

Benefit:
Transition rules are centralized in state-specific behavior and enforced
by the complaint itself.

Evidence:
ComplaintStatusTest checks all 36 status pairs.
ComplaintTest checks accepted, forbidden, and null transitions, plus
restoration of an existing Closed complaint.

Tradeoff:
Enum constants suit a fixed lifecycle. Adding a status requires editing
the enum and updating the transition tests. This implementation does not
provide dynamically installed state classes.

### Facade — role of FileManager

Problem:
Application startup needs to initialize and connect several storage files.

Implementation:
FileManager offers one initialization entry point and delegates user
and complaint persistence to focused repositories. It implements both
repository interfaces, allowing Main to supply it to both services.

Benefit:
Startup uses a simple storage entry point while services depend on
their focused contracts.

Tradeoff:
FileManager remains a coordinating class and must change when storage
initialization requirements change. It is a small facade, not a new
storage engine.

### Command — callback-based GoF implementation

Problem:
Three menus combined option selection with action dispatch in switches.

Implementation:
MenuCommand defines execute().
CommandMenu registers, displays, and invokes commands.
ConsoleApplication supplies commands through method references and lambdas.
Its existing handlers perform the selected actions.

Benefit:
Menu display and dispatch share the same registered options.
Dispatch can be tested independently of keyboard input.

Evidence:
CommandMenuTest checks selection, unknown choices, display order,
duplicate choices, and propagation of command failures.
ApplicationStartupTest also exercises registration, user login,
administrator login, and menu actions in a separate Java process.

Tradeoff:
This adds a small abstraction for fixed menus. Undo and queuing are
not implemented. Exit and logout remain controlled by the menu loops.

## Strategy — callback-based GoF implementation

Problem:
ComplaintService repeated the filtering pipeline for status, category,
and priority. Matching rules were embedded in separate service methods.

Implementation:
ComplaintFilter defines matches(Complaint).
ComplaintFilters supplies status, category, and priority strategies
through lambda implementations.

ComplaintService is the context: filter(ComplaintFilter) applies the
supplied strategy to its complaints. The original filter methods
delegate to this common operation.

ConsoleApplication selects the strategy using the existing filter menu
and passes it to the service.

Benefit:
Matching behavior can vary without changing the filtering pipeline.
The existing menu choices, matching rules, and result order are preserved.

Evidence:
ComplaintFilterTest contains six tests covering the three existing
criteria, result order, empty results, an alternative test strategy,
and compatibility with the original filter methods.

The test repository rejects writes, ensuring filtering remains read-only.

Tradeoff:
The abstraction adds two small types for three simple rules.
Lambdas keep implementations compact, but their behavior is less visible
in a class diagram than separate named strategy classes.

The alternative strategy exists only in a test. No new application
filtering option was introduced.

## Pattern inventory

| Pattern | Classification | Main participants |
|---|---|---|
| Repository | Architectural | Repository interfaces, file repositories, services |
| State | GoF behavioral, enum-based | Complaint, ComplaintState, ComplaintStatus |
| Facade | GoF structural role | FileManager and focused file repositories |
| Command | GoF behavioral, callback-based | MenuCommand, CommandMenu, ConsoleApplication |
| Strategy | GoF behavioral, callback-based | ComplaintFilter, ComplaintFilters, ComplaintService |

Constructor injection and the named static reconstruction factory are
supporting techniques, not additional GoF patterns.

## Supporting techniques

- Constructor injection supplies repositories, services, and the printer.
- ComplaintPrinter receives a PrintStream so output can be tested.
- Complaint.fromStoredData() is a named static factory for reconstruction.
  It is not the GoF Factory Method pattern.

## SOLID assessment

| Principle | Evidence and practical limit |
|---|---|
| Single Responsibility | Startup, interaction, formatting, and file persistence have separate classes. ConsoleApplication still contains multiple menu handlers. |
| Open/Closed | Alternative repository implementations can be supplied without editing service logic. The fixed status enum and console menus still require modification when extended. |
| Liskov Substitution | File repositories and test substitutes implement the same contracts. Tests exercise substitution for relevant scenarios; this is not a formal proof of every behavioral contract. |
| Interface Segregation | UserService receives only user-storage operations. ComplaintService receives complaint, history, and feedback operations supporting its lifecycle. |
| Dependency Inversion | Services depend on repository interfaces, with implementations supplied through constructors. Static logging and validation helpers remain direct dependencies. |

## Patterns considered but not introduced

| Pattern | Decision |
|---|---|
| Observer | Not introduced. Persisting complaint state and history needs explicit consistency handling; event notifications alone would not solve that problem. |

Patterns were selected to address observed problems. Refactoring benefits
and tradeoffs are documented rather than treating pattern count as a
measure of quality.