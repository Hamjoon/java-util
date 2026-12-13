# Consistency checks

```json
{
  "transition_identity": true,
  "alive_within_denominator": true,
  "never_failed_at_most_alive": true,
  "never_failed_nonincreasing": true,
  "index_zero_equals_denominators": true,
  "raw_records": 1176,
  "expected_raw_records": 1176,
  "raw_count_matches": true,
  "missing_records": [],
  "build_fail_indices": [
    29,
    225,
    226,
    227,
    256,
    257
  ],
  "measured_raw_records": 1176,
  "derived_raw_records": 0,
  "expected_measured_raw_records": 1176,
  "expected_derived_raw_records": 0,
  "skipped_indices": [
    3,
    23,
    93,
    95,
    97,
    98,
    99,
    100,
    108,
    110,
    114,
    115,
    116,
    119,
    128,
    138,
    139,
    142,
    146,
    154,
    159,
    172,
    173,
    179,
    182,
    183,
    187,
    190,
    196,
    197,
    205,
    206,
    208,
    209,
    210,
    211,
    212,
    214,
    230,
    232,
    238,
    246,
    248,
    251,
    259,
    270,
    278,
    282,
    284,
    286,
    287,
    294,
    295,
    296,
    297,
    298,
    299,
    300
  ]
}
```

dev: excluded after control at t: 17; denominator used: 1185
ouedraogo: excluded after control at t: 0; denominator used: 3517
ktester: excluded after control at t: 10; denominator used: 7907
testpilot: excluded after control at t: 1; denominator used: 3014

Coverage: identical executable line sets across all 4 groups at 227 indices. Required indices: 239. Missing measurements: 30 (enumerated in coverage-consistency.json).

## Four-group checks

| Check | Dev | Ouédraogo | KTester | TestPilot |
|---|---:|---:|---:|---:|
| Fixed denominator | 1185 | 3517 | 7907 | 3014 |
| Passing at the last index | 612 | 2423 | 5501 | 2678 |
| Survival records | 294 | 294 | 294 | 294 |
| Coverage records | 237 | 237 | 237 | 237 |
| Matching executable universes | 227 | 227 | 227 | 227 |
