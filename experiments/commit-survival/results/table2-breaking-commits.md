# Table 2. Breaking and recovering commits

Broken: methods that passed at the previous evaluated commit and do not pass here, with their failure kinds. Recovered: methods that did not pass at the previous evaluated commit and pass here.

| Index | Dev broken | Dev recovered | Ouédraogo broken | Ouédraogo recovered | KTester broken | KTester recovered | TestPilot broken | TestPilot recovered |
|---:|---|---:|---|---:|---|---:|---|---:|
| 1 | 0 | 0 | 0 | 0 | 2 (fail: 2) | 0 | 3 (fail: 3) | 0 |
| 2 | 1 (fail: 1) | 0 | 0 | 0 | 24 (compile-fail: 17, fail: 7) | 1 | 2 (compile-fail: 2) | 0 |
| 5 | 0 | 0 | 45 (compile-fail: 45) | 0 | 10 (compile-fail: 10) | 0 | 4 (compile-fail: 4) | 0 |
| 6 | 1 (compile-fail: 1) | 0 | 0 | 0 | 7 (compile-fail: 7) | 0 | 3 (compile-fail: 3) | 0 |
| 8 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 | 0 | 0 |
| 9 | 0 | 0 | 5 (fail: 5) | 0 | 0 | 0 | 0 | 0 |
| 11 | 76 (compile-fail: 76) | 0 | 30 (compile-fail: 30) | 0 | 14 (compile-fail: 14) | 0 | 3 (compile-fail: 3) | 0 |
| 13 | 0 | 0 | 0 | 0 | 9 (fail: 9) | 0 | 2 (fail: 2) | 0 |
| 18 | 265 (compile-fail: 265) | 0 | 18 (compile-fail: 18) | 0 | 12 (compile-fail: 11, fail: 1) | 0 | 2 (fail: 2) | 0 |
| 19 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| 24 | 0 | 0 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 |
| 30 | 0 | 0 | 6 (fail: 6) | 0 | 46 (compile-fail: 46) | 0 | 5 (compile-fail: 5) | 0 |
| 31 | 1 (fail: 1) | 0 | 0 | 1 | 61 (fail: 61) | 0 | 7 (fail: 7) | 0 |
| 32 | 0 | 0 | 0 | 0 | 0 | 2 | 0 | 0 |
| 37 | 0 | 0 | 0 | 0 | 0 | 0 | 3 (compile-fail: 2, fail: 1) | 0 |
| 39 | 0 | 0 | 0 | 0 | 4 (fail: 4) | 0 | 2 (fail: 2) | 0 |
| 43 | 0 | 0 | 3 (fail: 3) | 0 | 4 (fail: 4) | 0 | 0 | 0 |
| 45 | 0 | 0 | 0 | 0 | 0 | 3 | 0 | 0 |
| 47 | 0 | 0 | 0 | 0 | 2 (fail: 2) | 0 | 0 | 0 |
| 61 | 0 | 0 | 4 (fail: 4) | 0 | 5 (fail: 5) | 23 | 3 (fail: 3) | 6 |
| 63 | 0 | 0 | 86 (compile-fail: 86) | 0 | 1 (fail: 1) | 0 | 2 (compile-fail: 2) | 0 |
| 64 | 0 | 0 | 0 | 0 | 2 (fail: 2) | 0 | 5 (fail: 5) | 0 |
| 65 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| 67 | 0 | 0 | 0 | 0 | 0 | 2 | 0 | 5 |
| 68 | 4 (fail: 4) | 0 | 0 | 0 | 23 (fail: 23) | 0 | 14 (fail: 14) | 0 |
| 82 | 0 | 0 | 0 | 0 | 3 (fail: 3) | 0 | 0 | 0 |
| 84 | 0 | 0 | 0 | 0 | 1 (absent: 1) | 0 | 0 | 0 |
| 88 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 89 | 2 (fail: 2) | 0 | 27 (compile-fail: 15, fail: 12) | 0 | 46 (absent: 1, fail: 45) | 0 | 36 (compile-fail: 2, fail: 34) | 0 |
| 90 | 0 | 0 | 60 (compile-fail: 59, fail: 1) | 0 | 22 (compile-fail: 19, fail: 3) | 0 | 5 (compile-fail: 5) | 0 |
| 92 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 6 |
| 101 | 1 (fail: 1) | 0 | 12 (fail: 12) | 0 | 6 (fail: 6) | 0 | 2 (fail: 2) | 0 |
| 103 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 104 | 0 | 0 | 2 (fail: 2) | 0 | 0 | 0 | 15 (fail: 15) | 0 |
| 107 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 | 0 | 0 |
| 111 | 0 | 1 | 0 | 7 | 0 | 2 | 0 | 2 |
| 118 | 0 | 0 | 0 | 0 | 2 (compile-fail: 2) | 0 | 7 (compile-fail: 3, fail: 4) | 0 |
| 122 | 0 | 0 | 10 (fail: 10) | 0 | 10 (fail: 10) | 0 | 46 (fail: 46) | 0 |
| 123 | 78 (compile-fail: 78) | 0 | 311 (compile-fail: 311) | 0 | 1467 (compile-fail: 1464, fail: 3) | 0 | 16 (compile-fail: 16) | 0 |
| 126 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 | 1 (fail: 1) | 0 |
| 127 | 0 | 0 | 1 (fail: 1) | 0 | 6 (fail: 6) | 0 | 0 | 0 |
| 130 | 0 | 0 | 1 (fail: 1) | 0 | 7 (fail: 7) | 0 | 4 (fail: 4) | 0 |
| 131 | 1 (fail: 1) | 0 | 23 (compile-fail: 16, fail: 7) | 0 | 14 (compile-fail: 3, fail: 11) | 0 | 3 (fail: 3) | 0 |
| 132 | 0 | 0 | 4 (fail: 4) | 0 | 54 (fail: 54) | 0 | 15 (fail: 15) | 0 |
| 133 | 0 | 0 | 0 | 0 | 35 (compile-fail: 4, fail: 31) | 0 | 11 (compile-fail: 5, fail: 6) | 0 |
| 134 | 0 | 0 | 108 (compile-fail: 88, fail: 20) | 0 | 70 (compile-fail: 30, fail: 40) | 0 | 11 (compile-fail: 4, fail: 7) | 0 |
| 135 | 0 | 0 | 21 (compile-fail: 19, fail: 2) | 0 | 50 (compile-fail: 16, fail: 34) | 0 | 24 (compile-fail: 1, fail: 23) | 1 |
| 143 | 0 | 0 | 7 (compile-fail: 7) | 0 | 6 (compile-fail: 6) | 0 | 3 (compile-fail: 3) | 0 |
| 153 | 0 | 0 | 7 (fail: 7) | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 158 | 1 (fail: 1) | 0 | 0 | 0 | 16 (fail: 16) | 1 | 8 (fail: 8) | 0 |
| 160 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 | 0 | 0 |
| 165 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 168 | 0 | 0 | 2 (fail: 2) | 0 | 17 (fail: 17) | 0 | 5 (fail: 5) | 0 |
| 170 | 0 | 0 | 5 (fail: 5) | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 176 | 0 | 0 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 |
| 178 | 27 (compile-fail: 27) | 0 | 36 (compile-fail: 36) | 0 | 196 (compile-fail: 196) | 0 | 2 (compile-fail: 2) | 0 |
| 180 | 0 | 0 | 0 | 0 | 5 (compile-fail: 3, fail: 2) | 0 | 6 (fail: 6) | 0 |
| 181 | 0 | 0 | 0 | 5 | 0 | 1 | 0 | 0 |
| 184 | 0 | 0 | 1 (fail: 1) | 0 | 2 (fail: 2) | 0 | 1 (fail: 1) | 0 |
| 185 | 0 | 0 | 0 | 0 | 2 (fail: 2) | 0 | 1 (fail: 1) | 0 |
| 188 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| 192 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 193 | 14 (fail: 14) | 1 | 153 (fail: 153) | 2 | 54 (fail: 54) | 0 | 28 (fail: 28) | 0 |
| 194 | 1 (fail: 1) | 14 | 2 (fail: 2) | 153 | 0 | 54 | 0 | 28 |
| 199 | 0 | 0 | 0 | 2 | 0 | 0 | 0 | 15 |
| 220 | 0 | 0 | 0 | 0 | 0 | 0 | 5 (fail: 5) | 0 |
| 233 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 3 (fail: 3) | 0 |
| 234 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 3 |
| 236 | 0 | 0 | 26 (compile-fail: 26) | 0 | 1 (compile-fail: 1) | 0 | 0 | 0 |
| 237 | 0 | 0 | 0 | 0 | 6 (fail: 6) | 0 | 1 (fail: 1) | 0 |
| 240 | 0 | 0 | 3 (fail: 3) | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 241 | 0 | 0 | 0 | 0 | 2 (fail: 2) | 0 | 5 (fail: 5) | 0 |
| 242 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| 244 | 0 | 0 | 4 (fail: 4) | 0 | 13 (fail: 13) | 0 | 3 (fail: 3) | 0 |
| 247 | 2 (fail: 2) | 0 | 0 | 0 | 3 (fail: 3) | 0 | 0 | 0 |
| 249 | 0 | 0 | 69 (compile-fail: 69) | 0 | 74 (compile-fail: 74) | 0 | 6 (compile-fail: 6) | 0 |
| 253 | 0 | 0 | 0 | 0 | 3 (absent: 3) | 0 | 0 | 0 |
| 254 | 0 | 0 | 0 | 0 | 2 (fail: 2) | 0 | 2 (fail: 2) | 0 |
| 255 | 0 | 0 | 2 (fail: 2) | 0 | 2 (fail: 2) | 0 | 3 (fail: 3) | 0 |
| 258 | 0 | 0 | 8 (fail: 8) | 0 | 13 (fail: 13) | 0 | 3 (fail: 3) | 0 |
| 261 | 0 | 0 | 4 (fail: 4) | 8 | 1 (fail: 1) | 13 | 2 (fail: 2) | 3 |
| 264 | 4 (fail: 4) | 0 | 3 (fail: 3) | 0 | 7 (fail: 7) | 0 | 13 (fail: 13) | 0 |
| 265 | 0 | 0 | 14 (fail: 14) | 0 | 27 (fail: 27) | 0 | 6 (fail: 6) | 0 |
| 266 | 49 (compile-fail: 49) | 0 | 22 (compile-fail: 22) | 0 | 8 (fail: 8) | 0 | 8 (compile-fail: 1, fail: 7) | 0 |
| 267 | 0 | 0 | 0 | 0 | 11 (fail: 11) | 0 | 17 (fail: 17) | 0 |
| 273 | 61 (compile-fail: 61) | 0 | 123 (compile-fail: 123) | 0 | 11 (compile-fail: 6, fail: 5) | 0 | 15 (compile-fail: 8, fail: 7) | 0 |
| 275 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 280 | 0 | 0 | 0 | 0 | 2 (fail: 2) | 0 | 1 (fail: 1) | 0 |
| 281 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 1 |
| 283 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 1 (fail: 1) | 0 |
