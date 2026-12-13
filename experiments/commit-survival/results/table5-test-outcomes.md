# Table 5. Test outcomes

Always pass: passes at every evaluated commit. Recovered: did not pass at one or more evaluated commits and passes at the last one. Broken at end: does not pass at the last evaluated commit, split by its state there. Broken commits: evaluated commits where a method did not pass, over methods with at least one.

| Group | Methods | Always pass | Recovered | Broken at end | Compile failure | Run failure | Absent | Broken commits: median | min | max |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| Dev | 1185 | 598 (50.5%) | 14 (1.2%) | 573 (48.4%) | 564 | 9 | 0 | 220 | 1 | 235 |
| Ouédraogo | 3517 | 2272 (64.6%) | 151 (4.3%) | 1094 (31.1%) | 999 | 95 | 0 | 122 | 1 | 233 |
| KTester | 7907 | 5423 (68.6%) | 78 (1.0%) | 2406 (30.4%) | 2089 | 313 | 4 | 129 | 1 | 236 |
| TestPilot | 3014 | 2613 (86.7%) | 65 (2.2%) | 336 (11.1%) | 130 | 206 | 0 | 118 | 1 | 236 |
