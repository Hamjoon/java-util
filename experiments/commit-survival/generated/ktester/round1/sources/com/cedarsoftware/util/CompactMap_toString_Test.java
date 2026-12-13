package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class CompactMap_toString_Test {

    private CompactMap<Object, Object> map;

    @BeforeEach
    void setupBeforeEach() {
        map = new CompactMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        map.clear();
    }

    @Test
    void toString_EmptyMap_ReturnsBraces() {
        assertEquals("{}", map.toString(), "An empty CompactMap should be represented as {}");
    }

    @Test
    void toString_SingleEntry_ReturnsKeyEqualsValue() {
        map.put("key", "value");
        assertEquals("{key=value}", map.toString(), "A map with a single entry should be formatted as {key=value}");
    }

    @Test
    void toString_TwoEntries_ContainsBothPairs() {
        map.put("a", "1");
        map.put("b", "2");
        String result = map.toString();
        assertTrue(result.startsWith("{") && result.endsWith("}"), "Result should start with '{' and end with '}'");
        // Remove surrounding braces and split the pairs.
        String inner = result.substring(1, result.length() - 1);
        String[] pairs = inner.split(",\\s*");
        Set<String> actual = new HashSet<>();
        for (String p : pairs) {
            actual.add(p);
        }
        Set<String> expected = Set.of("a=1", "b=2");
        assertEquals(expected, actual, "Both key/value pairs must be present in any order");
    }

    @Test
    void toString_NullKeyAndValue_RepresentedAsNull() {
        map.put(null, null);
        assertEquals("{null=null}", map.toString(), "Null keys and values should be rendered as the literal \"null\"");
    }

    @Test
    void toString_SelfReferenceKeyAndValue_UsesPlaceholder() {
        // key is the map itself
        map.put(map, "value");
        // value is the map itself
        map.put("key", map);
        String result = map.toString();
        assertTrue(result.contains("(this Map)=value"), "When the key is the map itself it should be rendered as (this Map)");
        assertTrue(result.contains("key=(this Map)"), "When the value is the map itself it should be rendered as (this Map)");
    }

    @Test
    void toString_MultipleEntries_PreservesInsertionOrder() {
        // Insertion order: ("a",1), ("b",null), (null,"c")
        map.put("a", "1");
        map.put("b", null);
        map.put(null, "c");
        // Expected order must match the insertion order.
        assertEquals("{a=1, b=null, null=c}", map.toString(), "toString must list entries in insertion order separated by \", \"");
    }

    @Test
    void toString_AfterRemoval_ReflectsRemainingEntry() {
        map.put("first", "1");
        map.put("second", "2");
        // remove the second entry
        map.remove("second");
        assertEquals("{first=1}", map.toString(), "After removal, toString should reflect only the remaining entry");
    }

    @Test
    void toString_ConcurrentModification_ThrowsConcurrentModificationException() {
        CompactMap<Object, Object> concurrentMap = new CompactMap<Object, Object>() {

            @Override
            public Set<Entry<Object, Object>> entrySet() {
                // A Set with an iterator that throws CME after the first element.
                return new AbstractSet<>() {

                    @Override
                    public Iterator<Entry<Object, Object>> iterator() {
                        return new Iterator<>() {

                            private boolean first = true;

                            @Override
                            public boolean hasNext() {
                                // Always claim there is a next element to trigger next().
                                return true;
                            }

                            @Override
                            public Entry<Object, Object> next() {
                                if (first) {
                                    first = false;
                                    // Return a valid entry for the first iteration.
                                    return new AbstractMap.SimpleEntry<>("k", "v");
                                }
                                // Simulate concurrent modification detection.
                                throw new ConcurrentModificationException();
                            }
                        };
                    }

                    @Override
                    public int size() {
                        return 1;
                    }
                };
            }
        };
        // The toString() call should propagate the ConcurrentModificationException.
        assertThrows(ConcurrentModificationException.class, concurrentMap::toString, "toString must throw ConcurrentModificationException when the iterator detects a concurrent modification");
    }

    @Test
    void toString_NullEntrySet_ThrowsNullPointerException() {
        CompactMap<Object, Object> nullEntrySetMap = new CompactMap<Object, Object>() {

            @Override
            public Set<Entry<Object, Object>> entrySet() {
                // Deliberately return null to provoke NPE inside toString().
                return null;
            }
        };
        assertThrows(NullPointerException.class, nullEntrySetMap::toString, "toString should throw NullPointerException when entrySet() returns null");
    }

    @Test
    void toString_IteratorReturnsNullEntry_ThrowsNullPointerException() {
        CompactMap<Object, Object> nullEntryMap = new CompactMap<Object, Object>() {

            @Override
            public Set<Entry<Object, Object>> entrySet() {
                // Set whose iterator returns a null Entry on the first call to next().
                return new AbstractSet<>() {

                    @Override
                    public Iterator<Entry<Object, Object>> iterator() {
                        return new Iterator<>() {

                            private boolean first = true;

                            @Override
                            public boolean hasNext() {
                                return first;
                            }

                            @Override
                            public Entry<Object, Object> next() {
                                if (first) {
                                    first = false;
                                    // Null entry triggers NPE in toString().
                                    return null;
                                }
                                throw new NoSuchElementException();
                            }
                        };
                    }

                    @Override
                    public int size() {
                        return 1;
                    }
                };
            }
        };
        assertThrows(NullPointerException.class, nullEntryMap::toString, "toString should throw NullPointerException when iterator returns a null Entry");
    }
}