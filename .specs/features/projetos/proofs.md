# projetos proofs

**HEAD**: 4841784
**Tree**: clean
**Shell**: C:/Program Files/Git\bin\bash.exe -o pipefail
**Result**: 35 pass, 2 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `browser captures/projects.running.png` | **not judged** (screens.md) |
| C2 | `browser captures/projects-mobile.running.png` | **not judged** (screens.md) |
| PRJ-01 | `run back` | pass |
| PRJ-02 | `run back` | pass |
| PRJ-03 | `run back` | pass |
| PRJ-04 | `run back` | pass |
| PRJ-05 | `run back` | pass |
| PRJ-06 | `run back` | pass |
| PRJ-07 | `run back` | pass |
| PRJ-08 | `run back` | pass |
| PRJ-09 | `run back` | pass |
| PRJ-10 | `run back` | pass |
| PRJ-11 | `run back` | pass |
| PRJ-12 | `run back` | pass |
| PRJ-32 | `run front` | pass |
| PRJ-13 | `run front` | pass |
| PRJ-14 | `run front` | pass |
| PRJ-15 | `run front` | pass |
| PRJ-16 | `run front` | pass |
| PRJ-17 | `run front` | pass |
| PRJ-18 | `run front` | pass |
| PRJ-27 | `run front` | pass |
| PRJ-28 | `run front` | pass |
| PRJ-21 | `run front` | pass |
| PRJ-22 | `run front` | pass |
| PRJ-23 | `run front` | pass |
| PRJ-24 | `run front` | pass |
| PRJ-25 | `run front` | pass |
| PRJ-26 | `run front` | pass |
| PRJ-29 | `run front` | pass |
| PRJ-19 | `run front` | pass |
| PRJ-20 | `run front` | pass |
| PRJ-30 | `run front` | pass |
| PRJ-31 | `run front` | pass |
| Build | `(cd front-end && npm run build)` | pass |
| Build | `(cd front-end && npx vitest run)` | pass |
| Build | `(cd back-end && ./mvnw -q test -Dtest='!PortfolioProfissionalApplicationTests' -Dsurefire.failIfNoSpecifiedTes` | pass |

## Output

`Run back` - exit 0

```
testcase name="PRJ-03 the migration empties the old table, fits the new model and cannot wipe it twice
testcase name="PRJ-11 refuses values over the limits, naming the field, and accepts the limits themselves
testcase name="PRJ-12 refuses a link that is not http or https, naming the field, and accepts valid ones
testcase name="PRJ-10 refuses a blank or missing required field, naming it, and saves nothing
testcase name="PRJ-06 PUT on an unknown id returns 404 with &apos;Project not found&apos; and saves nothing
testcase name="PRJ-09 POST creates a project with a generated id, ignoring the id in the body
testcase name="PRJ-06 GET on an unknown id returns 404 with &apos;Project not found&apos;
testcase name="PRJ-07 PUT replaces every field but the id and returns the saved project
testcase name="PRJ-08 a PUT whose body carries another id changes only the project in the path
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
Java HotSpot(TM) 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (C:\Users\alexa\.m2\repository\net\bytebuddy\byte-buddy-agent\1.18.11\byte-buddy-agent-1.18.11.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`Run front` - exit 0

```
 ✓ src/pages/projects/Projects.test.tsx > projects page > PRJ-15 shows hero, filter bar, cards and final call in that order 64ms
 ✓ src/pages/projects/Projects.test.tsx > projects page > PRJ-16 scrolls to the filter bar and cards from the hero button 109ms
 ✓ src/pages/projects/Projects.test.tsx > projects page > PRJ-26 shows the two final buttons disabled and without a destination 80ms
 ✓ src/pages/projects/Projects.test.tsx > projects page > PRJ-29 lays the cards in one column, two from 640px and three from 1024px 44ms
 ✓ src/pages/projects/Projects.test.tsx > projects page > PRJ-32 the Project type declares the fields the API returns 1ms

 Test Files  3 passed (3)
      Tests  29 passed (29)
   Start at  16:29:11
   Duration  9.88s (environment 61%, setup 16%, tests 12%, import 8%, transform 2%, worker 1%)

npm notice run portfolio-profissional-front@0.0.0 npx
npm notice run vitest run --reporter=verbose
stderr | src/pages/projects/Projects.test.tsx
Warning: Please use the `legacy` build in Node.js environments.
```
