# estatisticas proofs

**HEAD**: 47b063c
**Tree**: clean
**Shell**: C:/Program Files/Git\bin\bash.exe -o pipefail
**Result**: 35 pass, 2 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `browser captures/statistics-mobile.running.png` | **not judged** (screens.md) |
| DASH-01 | `run back` | pass |
| DASH-02 | `run back` | pass |
| DASH-03 | `run back` | pass |
| DASH-04 | `run back` | pass |
| DASH-05 | `run back` | pass |
| DASH-06 | `run back` | pass |
| DASH-07 | `run back` | pass |
| DASH-08 | `run back` | pass |
| DASH-09 | `run back` | pass |
| DASH-10 | `run back` | pass |
| DASH-11 | `run back` | pass |
| DASH-12 | `run back` | pass |
| DASH-13 | `run back` | pass |
| DASH-14 | `run back` | pass |
| DASH-15 | `run back` | pass |
| DASH-16 | `run back` | pass |
| DASH-17 | `run front` | pass |
| DASH-18 | `run front` | pass |
| DASH-19 | `run front` | pass |
| DASH-20 | `run back` | pass |
| DASH-21 | `run back` | pass |
| DASH-22 | `run back` | pass |
| DASH-23 | `run back` | pass |
| DASH-24 | `run front` | pass |
| DASH-25 | `run front` | pass |
| DASH-26 | `run front` | pass |
| DASH-27 | `run front` | pass |
| DASH-28 | `run front` | pass |
| DASH-29 | `run front` | pass |
| DASH-30 | `run front` | pass |
| DASH-31 | `run front` | pass |
| DASH-32 | `run front` | pass |
| DASH-33 | `run front` | pass |
| Build | `(cd front-end && npm run build)` | pass |
| Build | `(cd front-end && npx vitest run)` | **fail** - TestTimeoutError: Test timed out in 5000ms. |
| Build | `(cd back-end && ./mvnw -q test -Dtest='!PortfolioProfissionalApplicationTests' -Dsurefire.failIfNoSpecifiedTes` | pass |

## Output

`Run back` - exit 0

```
testcase name="DASH-23 Bean Validation, Mockito e Jackson são reconhecidos
testcase name="DASH-11 a chave não aparece em corpo, header nem log, em sucesso e em falha
testcase name="DASH-06 uma janela que falha não deixa as outras virarem total parcial
testcase name="DASH-23 o catálogo reconhece cada tecnologia prevista no design
testcase name="DASH-15 last_30_days não traz pontos mensais
testcase name="DASH-01 o contrato novo traz todos os campos, sem textos de duração nem rótulos
testcase name="DASH-23 imports Java sem org., react-router-dom e @vitejs/plugin-react são reconhecidos
testcase name="DASH-07 depois de uma falha, 60 s sem nova chamada; depois busca de novo e deixa de ser stale
testcase name="DASH-16 as sequências usam todos os dias do período, além da janela do heatmap
testcase name="DASH-23 next-themes não conta como Next.js, react-icons não conta como React, nem preact ou nextra
testcase name="DASH-04 tudo acima de 365 dias é pedido em janelas de até 365 dias, sem lacuna nem sobra
testcase name="DASH-16 dias ativos, total de dias, sequência atual e maior sequência
testcase name="DASH-08 sem chave e sem snapshot responde 502 sem corpo e não chama a WakaTime
testcase name="DASH-20 (API) linhas de IA e humanas somadas dos editores, com participação e dias com IA
testcase name="DASH-03 qualquer outro range responde 400 sem chamar a WakaTime
```

`Run front` - exit 0

```
/* assert on the output */

This ensures that you're testing the behavior the user would see in the browser. Learn more at https://react.dev/link/wrap-tests-with-act

stderr | src/pages/statistics/Statistics.test.tsx > statistics page > DASH-28 shows skeletons in the shape of the dashboard while a fetch is pending
An update to Statistics inside a test was not wrapped in act(...).

When testing, code that causes React state updates should be wrapped into act(...):

act(() => {
  /* fire events that update state */
});
/* assert on the output */

This ensures that you're testing the behavior the user would see in the browser. Learn more at https://react.dev/link/wrap-tests-with-act
```
