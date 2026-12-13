package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;
import java.util.*;
import java.util.AbstractMap.SimpleEntry;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
// <-- added import
import java.util.Map.Entry;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_putAll_Test {

    private CaseInsensitiveMap<String, Integer> targetMap;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test
        targetMap = new CaseInsensitiveMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to help GC (not strictly required)
        targetMap.clear();
    }

    private static Stream<Arguments> regularMapProvider() {
        return Stream.of(// regular non‑null entries
        Arguments.of(Map.of("Key1", 1, "Key2", 2), Map.of("Key1", 1, "Key2", 2)), // null key and null value handling
        Arguments.of(new HashMap<String, Integer>() {

            {
                put("Key1", null);
                put(null, 5);
            }
        }, new HashMap<String, Integer>() {

            {
                put("Key1", null);
                put(null, 5);
            }
        }));
    }

    @Test
    void putAll_WithEmptyMap_DoesNothing() {
        // GIVEN
        Map<String, Integer> empty = new HashMap<>();
        // WHEN
        targetMap.putAll(empty);
        // THEN
        assertTrue(targetMap.isEmpty(), "Target map should remain empty after putAll with empty map");
        assertEquals(0, targetMap.size());
    }

    @Test
    void putAll_WithRegularMap_CopiesAllEntriesAndIsCaseInsensitive() {
        // GIVEN
        Map<String, Integer> source = new HashMap<>();
        source.put("One", 1);
        source.put("TWO", 2);
        source.put("three", 3);
        // WHEN
        targetMap.putAll(source);
        // THEN
        assertEquals(3, targetMap.size());
        // Original case keys are retained
        assertTrue(targetMap.keySet().contains("One"));
        assertTrue(targetMap.keySet().contains("TWO"));
        assertTrue(targetMap.keySet().contains("three"));
        // Retrieval is case‑insensitive
        assertEquals(1, targetMap.get("one"));
        assertEquals(2, targetMap.get("two"));
        assertEquals(3, targetMap.get("THREE"));
    }

    @Test
    void putAll_WithCaseInsensitiveEntrySource_UsesOriginalKey() {
        // GIVEN
        CaseInsensitiveMap<String, Integer> source = new CaseInsensitiveMap<>();
        // internal entry will be a CaseInsensitiveEntry
        source.put("MiXeD", 42);
        // source.entrySet().iterator().next() is a CaseInsensitiveEntry
        // WHEN
        targetMap.putAll(source);
        // THEN
        assertEquals(1, targetMap.size());
        // The key stored retains its original case
        assertTrue(targetMap.keySet().contains("MiXeD"));
        // Retrieval works regardless of case
        assertEquals(42, targetMap.get("mixed"));
        assertEquals(42, targetMap.get("MIXED"));
    }

    @Test
    void putAll_WithNullMap_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> targetMap.putAll(null), "putAll(null) must throw NPE because the implementation dereferences the argument");
    }

    @ParameterizedTest
    @MethodSource("regularMapProvider")
    void putAll_WithRegularMap_CopiesAllEntries(Map<String, Integer> source, Map<String, Integer> expected) {
        targetMap.putAll(source);
        assertEquals(expected.size(), targetMap.size(), "Size must match expected");
        expected.forEach((k, v) -> assertEquals(v, targetMap.get(k), () -> "Value for key '" + k + "' does not match"));
    }

    @Test
    void putAll_WithMixedEntries_ProcessesBothCorrectly() {
        // regular entry
        Map<String, Integer> regular = new LinkedHashMap<>();
        regular.put("A", 1);
        // CaseInsensitiveEntry entry – created via a source CaseInsensitiveMap
        CaseInsensitiveMap<String, Integer> ciSource = new CaseInsensitiveMap<>();
        // creates a CaseInsensitiveEntry internally
        ciSource.put("b", 2);
        Entry<String, Integer> ciEntry = ciSource.entrySet().iterator().next();
        // custom map that returns a mixed entry set
        Map<String, Integer> mixed = new AbstractMap<>() {

            @Override
            public Set<Entry<String, Integer>> entrySet() {
                Set<Entry<String, Integer>> set = new LinkedHashSet<>();
                // regular entry
                set.addAll(regular.entrySet());
                // cast is safe because ciEntry is a CaseInsensitiveEntry
                @SuppressWarnings("unchecked")
                Entry<String, Integer> cast = (Entry<String, Integer>) ciEntry;
                set.add(cast);
                return set;
            }
        };
        targetMap.putAll(mixed);
        assertEquals(2, targetMap.size());
        assertEquals(1, targetMap.get("A"));
        assertEquals(2, targetMap.get("b"));
    }

    @Test
    void putAll_WithDuplicateRegularKeys_LastWins() {
        Map<String, Integer> dup = new LinkedHashMap<>() {

            {
                put("Key", 1);
                // overwrites previous
                put("Key", 2);
            }
        };
        targetMap.putAll(dup);
        assertEquals(1, targetMap.size());
        assertEquals(2, targetMap.get("Key"));
    }

    @Test
    void putAll_WithDuplicateKey_MixedRegularAndCaseInsensitiveEntry_LastWins() {
        // regular entry first
        Map<String, Integer> base = new LinkedHashMap<>();
        base.put("Key", 1);
        // CaseInsensitiveEntry with same logical key
        CaseInsensitiveMap<String, Integer> ci = new CaseInsensitiveMap<>();
        ci.put("Key", 2);
        Entry<String, Integer> ciEntry = ci.entrySet().iterator().next();
        // custom map that iterates regular then ciEntry
        Map<String, Integer> mixed = new AbstractMap<>() {

            @Override
            public Set<Entry<String, Integer>> entrySet() {
                Set<Entry<String, Integer>> set = new LinkedHashSet<>();
                set.addAll(base.entrySet());
                @SuppressWarnings("unchecked")
                Entry<String, Integer> cast = (Entry<String, Integer>) ciEntry;
                set.add(cast);
                return set;
            }
        };
        targetMap.putAll(mixed);
        assertEquals(1, targetMap.size());
        assertEquals(2, targetMap.get("Key"));
    }

    @Test
    void putAll_WithDuplicateCaseInsensitiveStringKeys_LaterWins() throws Exception {
        // Build a map with CaseInsensitiveString keys (different case)
        Map<CaseInsensitiveMap.CaseInsensitiveString, Integer> dupCi = new LinkedHashMap<>() {

            {
                put(new CaseInsensitiveMap.CaseInsensitiveString("Test"), 1);
                put(new CaseInsensitiveMap.CaseInsensitiveString("test"), 2);
            }
        };
        // The target map is a normal CaseInsensitiveMap<String,Integer>
        // raw cast because generics differ
        targetMap.putAll((Map) dupCi);
        assertEquals(1, targetMap.size());
        // The original key from the *last* entry should be retained ("test")
        assertTrue(targetMap.keySet().contains("test"));
        assertEquals(2, targetMap.get("TEST"));
    }

    @Test
    void putAll_MergesIntoExistingMap_RespectsOverwriteSemantics() {
        // pre‑populate target
        targetMap.put("A", 10);
        // stored as original "b"
        targetMap.put("b", 15);
        Map<String, Integer> source = Map.of("B", 20, "c", 30);
        targetMap.putAll(source);
        assertEquals(4, targetMap.size());
        assertEquals(10, targetMap.get("A"));
        assertEquals(30, targetMap.get("c"));
        assertEquals(20, targetMap.get("B"));
        // key "b" should be overwritten by "c" entry because case‑insensitive match
        assertEquals(30, targetMap.get("b"));
    }

    @Test
    void putAll_WithNonStringKeys_StoresThemUnchanged() {
        CaseInsensitiveMap<Object, String> nonStringMap = new CaseInsensitiveMap<>();
        Map<Object, String> source = Map.of(1, "one", 2L, "two", true, "bool");
        nonStringMap.putAll(source);
        assertEquals(3, nonStringMap.size());
        assertEquals("one", nonStringMap.get(1));
        assertEquals("two", nonStringMap.get(2L));
        assertEquals("bool", nonStringMap.get(true));
    }

    @Test
    void putAll_WithCaseInsensitiveStringKey_ButRegularEntry_StoresOriginalString() {
        Map<Object, Integer> source = new LinkedHashMap<>() {

            {
                put(new CaseInsensitiveMap.CaseInsensitiveString("MiXeD"), 5);
            }
        };
        // The map's generic type does not match <String, Integer>, so we need an unchecked cast.
        @SuppressWarnings("unchecked")
        Map rawSource = (Map) source;
        targetMap.putAll(rawSource);
        assertEquals(1, targetMap.size());
        // The key is stored as the original string representation
        assertTrue(targetMap.keySet().contains("MiXeD"));
        assertEquals(5, targetMap.get("mixed"));
    }

    @Test
    void putAll_WithLargeMap_AllEntriesAreAdded() {
        Map<String, Integer> large = IntStream.range(0, 1000).boxed().collect(Collectors.toMap(i -> "k" + i, i -> i));
        targetMap.putAll(large);
        assertEquals(1000, targetMap.size());
        // Spot‑check a few entries
        assertEquals(0, targetMap.get("k0"));
        assertEquals(500, targetMap.get("k500"));
        assertEquals(999, targetMap.get("k999"));
    }

    @Test
    void putAll_WithCustomMapImplementation_ProcessesEntriesNormally() {
        Map<String, Integer> custom = new AbstractMap<>() {

            private final Map<String, Integer> inner = Map.of("X", 9);

            @Override
            public Set<Entry<String, Integer>> entrySet() {
                return inner.entrySet();
            }
        };
        targetMap.putAll(custom);
        assertEquals(1, targetMap.size());
        assertEquals(9, targetMap.get("X"));
    }

    @Test
    void putAll_WithModifyingMap_ThrowsConcurrentModificationException() {
        Map<String, Integer> modifyingMap = new AbstractMap<>() {

            private final Map<String, Integer> inner = new LinkedHashMap<>() {

                {
                    put("first", 1);
                    put("second", 2);
                }
            };

            @Override
            public Set<Entry<String, Integer>> entrySet() {
                return new AbstractSet<>() {

                    private final Iterator<Entry<String, Integer>> it = inner.entrySet().iterator();

                    private boolean firstCall = true;

                    @Override
                    public Iterator<Entry<String, Integer>> iterator() {
                        return new Iterator<>() {

                            @Override
                            public boolean hasNext() {
                                return it.hasNext();
                            }

                            @Override
                            public Entry<String, Integer> next() {
                                // On the first call to next(), mutate the underlying map
                                if (firstCall) {
                                    firstCall = false;
                                    // structural change
                                    inner.put("third", 3);
                                }
                                return it.next();
                            }
                        };
                    }

                    @Override
                    public int size() {
                        return inner.size();
                    }
                };
            }
        };
        assertThrows(ConcurrentModificationException.class, () -> targetMap.putAll(modifyingMap), "Iterating over a map that is structurally modified should raise CME");
    }

    @Test
    void putAll_WithNullEntry_ThrowsNullPointerException() {
        Map<String, Integer> mapWithNullEntry = new AbstractMap<>() {

            @Override
            public Set<Entry<String, Integer>> entrySet() {
                Set<Entry<String, Integer>> set = new LinkedHashSet<>();
                // deliberately insert a null entry
                set.add(null);
                return set;
            }
        };
        assertThrows(NullPointerException.class, () -> targetMap.putAll(mapWithNullEntry), "Null entry should cause NPE when accessed");
    }

    @Test
    void putAll_WithIncompatibleCaseInsensitiveEntry_ThrowsClassCastException() {
        // Target map expects Integer keys
        CaseInsensitiveMap<Integer, String> intKeyMap = new CaseInsensitiveMap<>();
        // Source map contains a CaseInsensitiveEntry whose original key is a String
        CaseInsensitiveMap<String, String> ciSource = new CaseInsensitiveMap<>();
        ciSource.put("not-an-int", "value");
        Entry<String, String> ciEntry = ciSource.entrySet().iterator().next();
        Map<Object, Object> source = new AbstractMap<>() {

            @Override
            public Set<Entry<Object, Object>> entrySet() {
                Set<Entry<Object, Object>> set = new LinkedHashSet<>();
                @SuppressWarnings("unchecked")
                Entry<Object, Object> // unchecked cast
                cast = (Entry) ciEntry;
                set.add(cast);
                return set;
            }
        };
        // Cast to raw Map to satisfy the generic signature
        assertThrows(ClassCastException.class, () -> intKeyMap.putAll((Map) source), "Putting a String key into a Map<Integer,?> should cause CCE");
    }

    @Test
    void putAll_WithCaseInsensitiveEntryHavingNullOriginalKey_ThrowsNullPointerException() throws Exception {
        // Build a CaseInsensitiveEntry manually with a null original key using reflection
        Constructor<?> ctor = CaseInsensitiveMap.CaseInsensitiveEntry.class.getDeclaredConstructor(CaseInsensitiveMap.class, Map.Entry.class);
        ctor.setAccessible(true);
        // Underlying map entry with null key
        Entry<Object, Integer> underlying = new SimpleEntry<>(null, 99);
        // Create a dummy CaseInsensitiveMap to satisfy the first parameter
        CaseInsensitiveMap<Object, Integer> dummy = new CaseInsensitiveMap<>();
        // The entry we create will report isCaseInsenstiveEntry == true
        CaseInsensitiveMap.CaseInsensitiveEntry ciEntry = (CaseInsensitiveMap.CaseInsensitiveEntry) ctor.newInstance(dummy, underlying);
        Map<Object, Object> source = new AbstractMap<>() {

            @Override
            public Set<Entry<Object, Object>> entrySet() {
                Set<Entry<Object, Object>> set = new LinkedHashSet<>();
                @SuppressWarnings("unchecked")
                Entry<Object, Object> // unchecked cast
                cast = (Entry) ciEntry;
                set.add(cast);
                return set;
            }
        };
        // Cast to raw Map for compilation
        assertThrows(NullPointerException.class, () -> targetMap.putAll((Map) source), "Putting a null original key via CaseInsensitiveEntry should NPE");
    }
}
