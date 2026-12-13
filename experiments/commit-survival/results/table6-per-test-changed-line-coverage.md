# Table 6. Per-test changed-line coverage

A pair is one test method at one evaluated commit with at least one executable changed line, where the method ran (passing or failing). A pair touches when the method executes at least one of that commit's changed lines.

| Group | Union covered / executable | Pairs | Pairs touching | Mean coverage, all pairs | Mean coverage, touching pairs | Best single test, mean over commits | Methods with pairs, none touching | Methods without a pair |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Dev | 6849 / 12884 (53.16%) | 163898 | 8952 (5.5%) | 1.18% | 21.64% | 38.91% | 401 / 1185 | 0 / 1185 |
| Ouédraogo | 5159 / 12884 (40.04%) | 618262 | 12795 (2.1%) | 0.43% | 20.63% | 31.75% | 1765 / 3517 | 0 / 3517 |
| KTester | 6455 / 12884 (50.10%) | 1392817 | 22138 (1.6%) | 0.30% | 19.05% | 34.27% | 4681 / 7907 | 0 / 7907 |
| TestPilot | 6588 / 12718 (51.80%) | 579791 | 31664 (5.5%) | 1.33% | 24.36% | 35.95% | 586 / 3014 | 0 / 3014 |

The union is line-weighted over all commits. The per-test means are pair-weighted. A method without a pair was not observed at any commit with executable changed lines (its group's coverage was unavailable there, or the method did not run): whether it touches changed lines is unknown.
