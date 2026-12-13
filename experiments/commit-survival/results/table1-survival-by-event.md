# Table 1. Survival by event

Cells show methods passing at the index. Rows are t, the last index and every index where a count changed.

| Index | Date | Subject | Dev | Ouédraogo | KTester | TestPilot |
|---:|---|---|---:|---:|---:|---:|
| 0 | 2024-10-17 | t = 2.18.0 | 1185 (100.0%) | 3517 (100.0%) | 7907 (100.0%) | 3014 (100.0%) |
| 1 | 2024-11-29 | Converter - code cleanup and updated Javadoc | 1185 (100.0%) | 3517 (100.0%) | 7905 (100.0%) | 3011 (99.9%) |
| 2 | 2024-12-02 | Converter now supports Collection, Array, and EnumSet conversions, including multiple dimension support, between collections of primitives, primitive wrappers, Date, Time, java.time.Temporal, the same set of base conversions that existed, are now supported in all possible way that I can think of. I'm sure I will hear from the Internet about other opportunities. | 1184 (99.9%) | 3517 (100.0%) | 7882 (99.7%) | 3009 (99.8%) |
| 5 | 2024-12-02 | Improved performance of Convert by no longer requiring creating of a "pair" Map.Entry instance for lookup in the CONVERSION_DB and USER_DB. | 1184 (99.9%) | 3472 (98.7%) | 7872 (99.6%) | 3005 (99.7%) |
| 6 | 2024-12-02 | Opened more tests to EnabledIf instead of Disabled. These can be run with -DperformRelease=true (whether you are doing an install or a deploy) | 1183 (99.8%) | 3472 (98.7%) | 7865 (99.5%) | 3002 (99.6%) |
| 8 | 2024-12-03 | - Converter: performance improvements (no object creation when pairing keys) and improved scoring algorithm to find conversion pair that has the least distance in total for the source/target items. - UniqueIdGenerator - better approach to guarantee monotonically increase numbers and also supports a clock that may be been adjusted backward.  More supported added for cluster environments to identify unique node/pod (last component of it). Also fixed rate but possible non-monotonically increasing ID in rare race-condition with LinkedHashMap eviction. No longer maintains last 1000 or last 10,000 ids. | 1183 (99.8%) | 3471 (98.7%) | 7865 (99.5%) | 3002 (99.6%) |
| 9 | 2024-12-03 | Opened more tests to EnabledIf instead of Disabled. These can be run with -DperformRelease=true (whether you are doing an install or a deploy) | 1183 (99.8%) | 3466 (98.5%) | 7865 (99.5%) | 3002 (99.6%) |
| 11 | 2024-12-07 | - Adding more Javadoc - CaseInsensitiveMap, additional capabilities being added for the keySet() and entrySet() - toArray. Also may add the computeIfPresnet, etc. APIs to the CaseInsenstiveMap as well. | 1107 (93.4%) | 3436 (97.7%) | 7851 (99.3%) | 2999 (99.5%) |
| 13 | 2024-12-08 | - 100% code coverage on CaseInsensitiveMap and Javadoc at 100% - Small cache used for creating/reusing CaseInsenstiveStrings. | 1107 (93.4%) | 3436 (97.7%) | 7842 (99.2%) | 2997 (99.4%) |
| 18 | 2024-12-15 | - recursive unmodifiability and synchronize on Collections when multidimensional copied - CollectionUtilities beefed up to handle all the wrapper types (wraps with most correct wrapper) - Massive Javadoc update | 842 (71.1%) | 3418 (97.2%) | 7830 (99.0%) | 2995 (99.4%) |
| 19 | 2024-12-15 | - CompactMap has new factory constructor methods so that no subclassing of CompactMap is necessary to support alternative behaviors (compactSize, cpaacity, case-sensitivity, Map type to use, source Map, usage of copying iterators, single-key setting) - Starting to break-out put/get so that it will honor ordering-based Maps. | 842 (71.1%) | 3418 (97.2%) | 7831 (99.0%) | 2995 (99.4%) |
| 24 | 2024-12-16 | almost there - struggling with sorting... | 842 (71.1%) | 3418 (97.2%) | 7831 (99.0%) | 2994 (99.3%) |
| 30 | 2024-12-21 | Fighting backwards compatibility... | 842 (71.1%) | 3412 (97.0%) | 7785 (98.5%) | 2989 (99.2%) |
| 31 | 2024-12-21 | - ReflectionUtils massively updated (improved, complete adjustible LRU caching) and new API to easily get methods (deep or shallow) - CompactMap now supports old construction patterns while offering new improved factory methods. - CompactMap factory method approach will be replaced with Builder pattern before this is released. | 841 (71.0%) | 3413 (97.0%) | 7724 (97.7%) | 2982 (98.9%) |
| 32 | 2024-12-22 | Added more tests to ensure old-style CompactMap construction works in all cases.  Fixed a couple of bugs it uncovered. | 841 (71.0%) | 3413 (97.0%) | 7726 (97.7%) | 2982 (98.9%) |
| 37 | 2024-12-22 | - removed getNewMap(int size) as it was not always overwritten by users, leaving inconsistent behavior if they overwrote getNewMap() to return TreeMap(case insensitive, reverse order), but did not overwrite getNewMap(int size) to be the same way.  This improves correctness and avoids the customer running into hard-to-solve bugs. | 841 (71.0%) | 3413 (97.0%) | 7726 (97.7%) | 2979 (98.8%) |
| 39 | 2024-12-23 | prep for conversion to builder pattern | 841 (71.0%) | 3413 (97.0%) | 7722 (97.7%) | 2977 (98.8%) |
| 43 | 2024-12-24 | CompactMap automatic subclass generation for constants now complete.  CompactMap has one and only one member variable, 'val.'  And the class name will always be CompactMap$<options> | 841 (71.0%) | 3410 (97.0%) | 7718 (97.6%) | 2977 (98.8%) |
| 45 | 2024-12-24 | ThreadLocal removed. Temporary state.  New to remove getNewMap() calls making determinations about maptype. | 841 (71.0%) | 3410 (97.0%) | 7721 (97.6%) | 2977 (98.8%) |
| 47 | 2024-12-24 | Finally taking shape.  More documentation coming, should be near final version. | 841 (71.0%) | 3410 (97.0%) | 7719 (97.6%) | 2977 (98.8%) |
| 61 | 2024-12-27 | DeepEquals breadcrumb trails | 841 (71.0%) | 3406 (96.8%) | 7737 (97.9%) | 2980 (98.9%) |
| 63 | 2024-12-28 | - bread crumb output further refined. - Improved stack handling in deepEquals() | 841 (71.0%) | 3320 (94.4%) | 7736 (97.8%) | 2978 (98.8%) |
| 64 | 2024-12-28 | formatting deepEquals differences getting much better... | 841 (71.0%) | 3320 (94.4%) | 7734 (97.8%) | 2973 (98.6%) |
| 65 | 2024-12-28 | - working out formatting delta issues... | 841 (71.0%) | 3320 (94.4%) | 7735 (97.8%) | 2973 (98.6%) |
| 67 | 2024-12-29 | improving DeepEquals breadcrumb output. | 841 (71.0%) | 3320 (94.4%) | 7737 (97.9%) | 2978 (98.8%) |
| 68 | 2024-12-30 | - Formatting for deepEquals "diff" nearing completion.  Worrying about "fonts" and "colors" now (j/k) - ReflectionUtils is finished | 837 (70.6%) | 3320 (94.4%) | 7714 (97.6%) | 2964 (98.3%) |
| 82 | 2025-01-04 | - working through support of key of map being map itself - no stackoverflow | 837 (70.6%) | 3320 (94.4%) | 7711 (97.5%) | 2964 (98.3%) |
| 84 | 2025-01-04 | - solved stackoverflow issue | 837 (70.6%) | 3320 (94.4%) | 7710 (97.5%) | 2964 (98.3%) |
| 88 | 2025-01-06 | DeepEquals "diff" breadcrumb output complete. | 837 (70.6%) | 3320 (94.4%) | 7709 (97.5%) | 2964 (98.3%) |
| 89 | 2025-01-07 | Deprecated CompactSet derivative classes. Use the builder pattern instead. | 835 (70.5%) | 3293 (93.6%) | 7663 (96.9%) | 2928 (97.1%) |
| 90 | 2025-01-07 | Nearing Release. minor clean ups, Javadoc | 835 (70.5%) | 3233 (91.9%) | 7641 (96.6%) | 2923 (97.0%) |
| 92 | 2025-01-08 | - ReflectionUtils - increased flexibility in filtering fields | 835 (70.5%) | 3233 (91.9%) | 7641 (96.6%) | 2929 (97.2%) |
| 101 | 2025-01-10 | markdown updates | 834 (70.4%) | 3221 (91.6%) | 7635 (96.6%) | 2927 (97.1%) |
| 103 | 2025-01-11 | More Javadoc and userguide.md updates | 834 (70.4%) | 3221 (91.6%) | 7634 (96.5%) | 2927 (97.1%) |
| 104 | 2025-01-11 | userguide.md and Javadoc updates | 834 (70.4%) | 3219 (91.5%) | 7634 (96.5%) | 2912 (96.6%) |
| 107 | 2025-01-11 | Useful SystemUtilities added. Javadoc and userguide.md added | 834 (70.4%) | 3218 (91.5%) | 7634 (96.5%) | 2912 (96.6%) |
| 111 | 2025-01-11 | too aggressive on gzip guaging | 835 (70.5%) | 3225 (91.7%) | 7636 (96.6%) | 2914 (96.7%) |
| 118 | 2025-01-13 | - ReflectionUtils uses computeIfAbsent() style caching for all of it's cached items, ensuring that one instance only, is ever handed out from a cache. No race conditions, less "heapy" - Moved Sealable* back to json-io | 835 (70.5%) | 3225 (91.7%) | 7634 (96.5%) | 2907 (96.4%) |
| 122 | 2025-01-15 | Removed references to CompactLinkedMapp | 835 (70.5%) | 3215 (91.4%) | 7624 (96.4%) | 2861 (94.9%) |
| 123 | 2025-01-20 | > * [ClassUtilities](userguide.md#classutilities) adds >   * `Set<Class<?>> findLowestCommonSupertypes(Class<?> a, Class<?> b)` >     * which returns the lowest common anscestor(s) of two classes, excluding `Object.class.`  This is useful for finding the common ancestor of two classes that are not related by inheritance.  Generally, executes in O(n log n) - uses sort internally.  If more than one exists, you can filter the returned Set as you please, favoring classes, interfaces, etc. >   * `Class<?> findLowestCommonSupertype(Class<?> a, Class<?> b)` >     * which is a convenience method that calls the above method and then returns the first one in the Set or null. >   * `boolean haveCommonAncestor(Class<?> a, Class<?> b)` >     * which returns true if the two classes have a common ancestor (excluding `Object.class`). >   * `Set<Class<?>> getAllSupertypes(Class<?> clazz)` >     * which returns all superclasses and interfaces of a class, including itself.  This is useful for finding all the classes and interfaces that a class implements or extends. > * Moved `Sealable*` test cases to json-io project. > * Removed remaining usages of deprecated `CompactLinkedMap.` | 757 (63.9%) | 2904 (82.6%) | 6157 (77.9%) | 2845 (94.4%) |
| 126 | 2025-01-24 | Timestamp outputs reliably in fully qualified ISO 8601 format (in UTC - "Z"), or it can read from epochMillis and optional nanos if passed that way to Converter. | 757 (63.9%) | 2903 (82.5%) | 6157 (77.9%) | 2844 (94.4%) |
| 127 | 2025-01-25 | Date and sql Date conversions are no longer ambiguous on timezone.  The reader side (Map to Date, Map to sql date) always ensure timezone is included. If it is not specified (older JSON format) then it will use the system's timezone, which is what it did in the past. | 757 (63.9%) | 2902 (82.5%) | 6151 (77.8%) | 2844 (94.4%) |
| 130 | 2025-01-26 | Cleaning up Calendar conversions and strengthening DateUtilities.parseDate | 757 (63.9%) | 2901 (82.5%) | 6144 (77.7%) | 2840 (94.2%) |
| 131 | 2025-01-31 | Dates, java.util.Dates, and Timestamps now written out in String form by default. | 756 (63.8%) | 2878 (81.8%) | 6130 (77.5%) | 2837 (94.1%) |
| 132 | 2025-02-01 | LocalDateTime, LocalDate, LocalTime, ZonedDateTime, OffsetDateTime all now use single String value for representation. | 756 (63.8%) | 2874 (81.7%) | 6076 (76.8%) | 2822 (93.6%) |
| 133 | 2025-02-02 | - Added support for more number values to OffsetTime - Ensured no tests use Timestamp before year 0001 as it is not supported by java.sql.Timestamp - Ensured no tests use Calendar before year 0002, as it is not supported by Java Calendar. | 756 (63.8%) | 2874 (81.7%) | 6041 (76.4%) | 2811 (93.3%) |
| 134 | 2025-02-03 | - All older Java date-time classes and newer temporal classes, output in "one field" when in Map form. - Many, many new tests added - Timezone handling improved - ZonedDateTime ISO_ZONE_DATE_TIME format used consistently and round trips. - GMT time supported but turns into Etc/GMT internally. | 756 (63.8%) | 2766 (78.6%) | 5971 (75.5%) | 2800 (92.9%) |
| 135 | 2025-02-08 | - Added Currency and Pattern to Converter. - All Date-time types can be converted to Year, YearMonth, and MonthDay - java.sql.Date is treated as a true "date" with no surprises, like a birth date. | 756 (63.8%) | 2745 (78.0%) | 5921 (74.9%) | 2777 (92.1%) |
| 143 | 2025-02-22 | TypeUtilities added | 756 (63.8%) | 2738 (77.9%) | 5915 (74.8%) | 2774 (92.0%) |
| 153 | 2025-02-23 | Minor performance tweaks | 756 (63.8%) | 2731 (77.7%) | 5914 (74.8%) | 2774 (92.0%) |
| 158 | 2025-02-24 | - Updated IOUtilities to use autoclose - Significant documentation updates on userguide | 755 (63.7%) | 2731 (77.7%) | 5899 (74.6%) | 2766 (91.8%) |
| 160 | 2025-02-25 | Merge pull request #114 from kpartlow/kpartlow/cleaning-up-warnings | 755 (63.7%) | 2730 (77.6%) | 5899 (74.6%) | 2766 (91.8%) |
| 165 | 2025-02-28 | performance improvements | 755 (63.7%) | 2730 (77.6%) | 5898 (74.6%) | 2766 (91.8%) |
| 168 | 2025-03-01 | performance and cleanup | 755 (63.7%) | 2728 (77.6%) | 5881 (74.4%) | 2761 (91.6%) |
| 170 | 2025-03-06 | performance and cleanup | 755 (63.7%) | 2723 (77.4%) | 5880 (74.4%) | 2761 (91.6%) |
| 176 | 2025-03-09 | - getConfig() and withConfig() support for CompactMap and CompactSet - Tests added for getConfig() withConfig() - If a non-JDK Map is uses as the "mapType" it no longer has to have both a constructor that takes an int (initialSize) and a default constructor | 755 (63.7%) | 2723 (77.4%) | 5880 (74.4%) | 2760 (91.6%) |
| 178 | 2025-03-09 | deprecated shutdown api | 728 (61.4%) | 2687 (76.4%) | 5684 (71.9%) | 2758 (91.5%) |
| 180 | 2025-03-23 | - Added back CompactMap/CompactSet specific subclasses to allow usage of common specialized CompactMaps/CompactSets without having to write specialized reader/writers. - ByteBuffer and CharBuffer converstions to/from Map added. - updated to use json-io 4.51.0 for testing - DEFAULT_FIELD_FILTER in ReflectionUtils made public. | 728 (61.4%) | 2687 (76.4%) | 5679 (71.8%) | 2752 (91.3%) |
| 181 | 2025-03-23 | Merge remote-tracking branch 'origin/master' | 728 (61.4%) | 2692 (76.5%) | 5680 (71.8%) | 2752 (91.3%) |
| 184 | 2025-03-26 | Merge pull request #116 from ozhelezniak-talend/ozhelezniak/fastwriter_int_write_fix | 728 (61.4%) | 2691 (76.5%) | 5678 (71.8%) | 2751 (91.3%) |
| 185 | 2025-04-09 | Sped up StringUtilities.hashCodeIgnoreCase by using ASCII trick when the current Locale represents a county that uses latin letters. | 728 (61.4%) | 2691 (76.5%) | 5676 (71.8%) | 2750 (91.2%) |
| 188 | 2025-05-04 | JDK 24 compatibility added | 728 (61.4%) | 2691 (76.5%) | 5677 (71.8%) | 2750 (91.2%) |
| 192 | 2025-05-21 | Merge pull request #118 from jdereg/codex/find-and-fix-a-bug | 728 (61.4%) | 2691 (76.5%) | 5676 (71.8%) | 2750 (91.2%) |
| 193 | 2025-05-26 | converting groovy to java | 715 (60.3%) | 2540 (72.2%) | 5622 (71.1%) | 2722 (90.3%) |
| 194 | 2025-05-26 | Merge pull request #119 from jdereg/codex/fix-compactset-to-support-subclass-overriding-in-jre | 728 (61.4%) | 2691 (76.5%) | 5676 (71.8%) | 2750 (91.2%) |
| 199 | 2025-05-26 | Merge pull request #123 from jdereg/codex/update-fallback-stream-hashing-methods | 728 (61.4%) | 2693 (76.6%) | 5676 (71.8%) | 2765 (91.7%) |
| 220 | 2025-06-14 | Merge pull request #143 from jdereg/codex/change-stack-to-arraydeque-in-deepequals | 728 (61.4%) | 2693 (76.6%) | 5676 (71.8%) | 2760 (91.6%) |
| 233 | 2025-06-14 | Merge pull request #155 from jdereg/codex/refactor-caseinsensitiveset-methods | 728 (61.4%) | 2693 (76.6%) | 5675 (71.8%) | 2757 (91.5%) |
| 234 | 2025-06-14 | The explicitly coded retainAll() and removeAll() are exactly, properly implemented routines that properly manage the Set change state.  The CompileClassResourceTest needed a missing import. | 728 (61.4%) | 2693 (76.6%) | 5676 (71.8%) | 2760 (91.6%) |
| 236 | 2025-06-14 | Merge pull request #158 from jdereg/codex/review-compactset-implementation | 728 (61.4%) | 2667 (75.8%) | 5675 (71.8%) | 2760 (91.6%) |
| 237 | 2025-06-14 | Merge pull request #159 from jdereg/codex/refactor-headset-and-tailset-methods | 728 (61.4%) | 2667 (75.8%) | 5669 (71.7%) | 2759 (91.5%) |
| 240 | 2025-06-14 | Merge pull request #162 from jdereg/codex/validate-capacity-in-lrucache-constructors | 728 (61.4%) | 2664 (75.7%) | 5668 (71.7%) | 2759 (91.5%) |
| 241 | 2025-06-14 | Merge pull request #163 from jdereg/codex/modify-lockinglrucachestrategy.put-behavior | 728 (61.4%) | 2664 (75.7%) | 5666 (71.7%) | 2754 (91.4%) |
| 242 | 2025-06-14 | Merge pull request #164 from jdereg/codex/update-javadocs-and-userguide.md | 728 (61.4%) | 2664 (75.7%) | 5667 (71.7%) | 2754 (91.4%) |
| 244 | 2025-06-14 | Merge pull request #166 from jdereg/codex/update-ttlcache.put-and-add-tests | 728 (61.4%) | 2660 (75.6%) | 5654 (71.5%) | 2751 (91.3%) |
| 247 | 2025-06-14 | Merge pull request #169 from jdereg/codex/update-hashcode-implementation-with-cachemap-entries | 726 (61.3%) | 2660 (75.6%) | 5651 (71.5%) | 2751 (91.3%) |
| 249 | 2025-06-14 | Merge pull request #171 from jdereg/codex/review-trackingmap-for-defects-and-improvements | 726 (61.3%) | 2591 (73.7%) | 5577 (70.5%) | 2745 (91.1%) |
| 253 | 2025-06-14 | Merge pull request #173 from jdereg/codex/review-concurrentnavigablemapnullsafe-for-issues | 726 (61.3%) | 2591 (73.7%) | 5574 (70.5%) | 2745 (91.1%) |
| 254 | 2025-06-14 | Merge pull request #174 from jdereg/codex/conduct-code-review-for-arrayutilities | 726 (61.3%) | 2591 (73.7%) | 5572 (70.5%) | 2743 (91.0%) |
| 255 | 2025-06-14 | Merge pull request #175 from jdereg/codex/review-byteutilities-for-improvements | 726 (61.3%) | 2589 (73.6%) | 5570 (70.4%) | 2740 (90.9%) |
| 258 | 2025-06-14 | Merge pull request #177 from jdereg/tzkbmk-codex/review-and-improve-concurrentlist-code | 726 (61.3%) | 2581 (73.4%) | 5557 (70.3%) | 2737 (90.8%) |
| 261 | 2025-06-15 | Merge pull request #180 from jdereg/4l9ef3-codex/review-and-improve-concurrentlist-code | 726 (61.3%) | 2585 (73.5%) | 5569 (70.4%) | 2738 (90.8%) |
| 264 | 2025-06-15 | Merge pull request #183 from jdereg/codex/review-encryptionutilities-for-issues-and-improvements | 722 (60.9%) | 2582 (73.4%) | 5562 (70.3%) | 2725 (90.4%) |
| 265 | 2025-06-15 | Merge pull request #184 from jdereg/codex/review-and-optimize-executor-class | 722 (60.9%) | 2568 (73.0%) | 5535 (70.0%) | 2719 (90.2%) |
| 266 | 2025-06-15 | Merge pull request #185 from jdereg/codex/review-ioutilities-for-defects-and-improvements | 673 (56.8%) | 2546 (72.4%) | 5527 (69.9%) | 2711 (89.9%) |
| 267 | 2025-06-15 | Merge pull request #186 from jdereg/codex/review-mathutilities-for-code-quality-improvements | 673 (56.8%) | 2546 (72.4%) | 5516 (69.8%) | 2694 (89.4%) |
| 273 | 2025-06-15 | Merge pull request #191 from jdereg/codex/review-stringutilities-for-code-quality-improvements | 612 (51.6%) | 2423 (68.9%) | 5505 (69.6%) | 2679 (88.9%) |
| 275 | 2025-06-15 | Merge pull request #193 from jdereg/codex/review-and-improve-traverser-class-code | 612 (51.6%) | 2423 (68.9%) | 5504 (69.6%) | 2679 (88.9%) |
| 280 | 2025-06-15 | Merge pull request #198 from jdereg/codex/replace-system.out/system.err-with-java-logger | 612 (51.6%) | 2423 (68.9%) | 5502 (69.6%) | 2678 (88.9%) |
| 281 | 2025-06-15 | Merge pull request #199 from jdereg/dg8z2w-codex/fix-failing-lazy-field-collection-test | 612 (51.6%) | 2423 (68.9%) | 5502 (69.6%) | 2679 (88.9%) |
| 283 | 2025-06-15 | Merge pull request #201 from jdereg/codex/standardize-java-logging-format | 612 (51.6%) | 2423 (68.9%) | 5501 (69.6%) | 2678 (88.9%) |
| 300 | 2025-06-15 | Merge pull request #213 from jdereg/codex/write-junit-tests-for-collectionswrappers-apis | 612 (51.6%) | 2423 (68.9%) | 5501 (69.6%) | 2678 (88.9%) |
