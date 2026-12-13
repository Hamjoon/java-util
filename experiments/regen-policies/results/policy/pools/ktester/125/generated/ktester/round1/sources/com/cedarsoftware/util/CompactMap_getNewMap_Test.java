package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class CompactMap_getNewMap_Test {

    private static class CustomKey {

        final int id;

        CustomKey(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CustomKey) && ((CustomKey) o).id == id;
        }

        @Override
        public String toString() {
            return "CustomKey{" + id + '}';
        }
    }

    /**
     * Verify that the default implementation returns a fresh {@link HashMap}
     * and that the map is empty.
     */
    @Test
    void defaultGetNewMapReturnsEmptyHashMap() {
        // CompactMap requires a compactSize >= 2; we provide a minimal override.
        CompactMap<String, Integer> map = new CompactMap<String, Integer>() {

            @Override
            protected int compactSize() {
                return 3;
            }
        };
        Map<String, Integer> newMap = map.getNewMap();
        assertNotNull(newMap, "getNewMap() must not return null");
        assertTrue(newMap instanceof HashMap, "Default implementation should be a HashMap");
        assertEquals(0, newMap.size(), "Returned map must be empty");
    }

    /**
     * Verify that a subclass overriding {@code getNewMap()} receives the
     * overridden implementation.
     */
    @Test
    void overriddenGetNewMapReturnsLinkedHashMap() {
        CompactMap<String, String> map = new CompactMap<String, String>() {

            @Override
            protected int compactSize() {
                return 4;
            }

            @Override
            protected Map<String, String> getNewMap() {
                // Custom backing map – LinkedHashMap preserves insertion order.
                return new LinkedHashMap<>();
            }
        };
        Map<String, String> newMap = map.getNewMap();
        assertNotNull(newMap, "Overridden getNewMap() must not return null");
        assertTrue(newMap instanceof LinkedHashMap, "Overridden getNewMap() should return a LinkedHashMap");
        assertEquals(0, newMap.size(), "Returned map must be empty");
    }

    /**
     * Ensure that each call to {@code getNewMap()} yields a distinct instance.
     */
    @Test
    void getNewMapReturnsDistinctInstances() {
        CompactMap<Integer, Integer> map = new CompactMap<Integer, Integer>() {

            @Override
            protected int compactSize() {
                return 5;
            }
        };
        Map<Integer, Integer> first = map.getNewMap();
        Map<Integer, Integer> second = map.getNewMap();
        assertNotSame(first, second, "Each invocation must return a new map instance");
        assertTrue(first.isEmpty() && second.isEmpty(), "Both returned maps should be empty");
    }

    /**
     * Verify that {@code getNewMap()} can be called on a CompactMap that
     * has been constructed with an existing source map without throwing.
     */
    @Test
    void getNewMapWorksWhenMapHasSourceEntries() {
        Map<String, String> source = new HashMap<>();
        source.put("a", "alpha");
        source.put("b", "beta");
        CompactMap<String, String> map = new CompactMap<>(source) {

            @Override
            protected int compactSize() {
                return 6;
            }
        };
        // The map now contains the source entries; calling getNewMap() must still succeed.
        Map<String, String> fresh = map.getNewMap();
        assertNotNull(fresh, "getNewMap() must still return a map when source entries exist");
        assertTrue(fresh instanceof HashMap, "Default implementation should still be a HashMap");
        assertEquals(0, fresh.size(), "Returned map must be a new, empty instance");
    }

    @Test
    void returnedMapIsMutable() {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }
        };
        Map<String, Integer> newMap = map.getNewMap();
        newMap.put("a", 1);
        assertEquals(1, newMap.size(), "Map should contain one entry after put");
        assertEquals(1, newMap.get("a"), "Value retrieved must match the inserted one");
    }

    @Test
    void returnedMapClassIsHashMap() {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 4;
            }
        };
        Map<String, String> newMap = map.getNewMap();
        assertEquals(HashMap.class, newMap.getClass(), "Concrete implementation should be java.util.HashMap");
    }

    @Test
    void mapsAreIndependent() {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 4;
            }
        };
        Map<String, Integer> map1 = map.getNewMap();
        Map<String, Integer> map2 = map.getNewMap();
        map1.put("x", 10);
        assertEquals(1, map1.size(), "map1 should contain the inserted entry");
        assertEquals(0, map2.size(), "map2 must remain empty and unaffected");
    }

    @Test
    void mapAcceptsNullKeyAndNullValue() {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 4;
            }
        };
        Map<String, String> newMap = map.getNewMap();
        newMap.put(null, "nullKey");
        newMap.put("nullValue", null);
        assertEquals(2, newMap.size(), "Map should contain two entries (null key & null value)");
        assertEquals("nullKey", newMap.get(null), "Value for null key must be stored correctly");
        assertNull(newMap.get("nullValue"), "Null value must be stored correctly");
    }

    @Test
    void putAllWithNonEmptySource() {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }
        };
        Map<String, Integer> fresh = map.getNewMap();
        Map<String, Integer> source = Map.of("a", 1, "b", 2, "c", 3);
        fresh.putAll(source);
        assertEquals(3, fresh.size(), "Size must match source map size after putAll");
        assertTrue(fresh.entrySet().containsAll(source.entrySet()), "All entries from source must be present");
    }

    @Test
    void putAllWithEmptyMapLeavesEmpty() {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }
        };
        Map<String, Integer> fresh = map.getNewMap();
        fresh.putAll(Collections.emptyMap());
        assertEquals(0, fresh.size(), "putAll with empty map must leave map empty");
    }

    @Test
    void removeReturnsPreviousValueAndUpdatesSize() {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }
        };
        Map<String, Integer> fresh = map.getNewMap();
        fresh.put("k", 42);
        Integer removed = fresh.remove("k");
        assertEquals(42, removed, "remove should return the previous value");
        assertEquals(0, fresh.size(), "Map size must be zero after removal");
    }

    @Test
    void containsKeyReflectsCurrentState() {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }
        };
        Map<String, Integer> fresh = map.getNewMap();
        fresh.put("present", 1);
        assertTrue(fresh.containsKey("present"), "containsKey must be true for existing key");
        fresh.remove("present");
        assertFalse(fresh.containsKey("present"), "containsKey must be false after removal");
    }

    @Test
    void containsValueReflectsCurrentState() {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }
        };
        Map<String, Integer> fresh = map.getNewMap();
        fresh.put("x", 99);
        assertTrue(fresh.containsValue(99), "containsValue must be true for existing value");
        fresh.remove("x");
        assertFalse(fresh.containsValue(99), "containsValue must be false after entry removal");
    }

    @Test
    void mapsWithIdenticalEntriesAreEqualAndShareHashCode() {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }
        };
        Map<String, Integer> m1 = map.getNewMap();
        Map<String, Integer> m2 = map.getNewMap();
        m1.put("a", 1);
        m1.put("b", 2);
        // identical content
        m2.putAll(m1);
        assertEquals(m1, m2, "Maps with same entries must be equal");
        assertEquals(m1.hashCode(), m2.hashCode(), "Equal maps must have identical hashCode values");
    }

    @Test
    void equalsReturnsFalseForNonMapObject() {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }
        };
        Map<String, Integer> fresh = map.getNewMap();
        assertFalse(fresh.equals("not a map"), "equals should return false when compared with a non‑Map object");
    }

    @Test
    void iteratorFailsFastOnConcurrentModification() {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }
        };
        Map<String, Integer> fresh = map.getNewMap();
        fresh.put("a", 1);
        fresh.put("b", 2);
        Iterator<Map.Entry<String, Integer>> it = fresh.entrySet().iterator();
        assertTrue(it.hasNext());
        // Modify the map while iterating
        fresh.put("c", 3);
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator must throw CME after concurrent modification");
    }

    @Test
    void iteratorRemoveWorksWithoutException() {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }
        };
        Map<String, Integer> fresh = map.getNewMap();
        fresh.put("x", 10);
        fresh.put("y", 20);
        Iterator<String> keyIt = fresh.keySet().iterator();
        while (keyIt.hasNext()) {
            String key = keyIt.next();
            if ("x".equals(key)) {
                // should succeed
                keyIt.remove();
            }
        }
        assertFalse(fresh.containsKey("x"), "Key 'x' must have been removed via iterator");
        assertEquals(1, fresh.size(), "Only one entry should remain after iterator removal");
    }

    @Test
    void largeScaleInsertionMaintainsIntegrity() {
        CompactMap<Integer, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                // arbitrary, large enough
                return 100;
            }
        };
        Map<Integer, Integer> fresh = map.getNewMap();
        int total = 10_000;
        for (int i = 0; i < total; i++) {
            fresh.put(i, i * 2);
        }
        assertEquals(total, fresh.size(), "Map size must reflect number of inserted entries");
        // Sample a few keys to verify correctness
        assertEquals(0, fresh.get(0));
        assertEquals(19998, fresh.get(9_999));
        assertEquals(1234 * 2, fresh.get(1234));
    }

    @Test
    void duplicateKeyReplacesValue() {
        CompactMap<String, String> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }
        };
        Map<String, String> fresh = map.getNewMap();
        fresh.put("dup", "first");
        // replace
        fresh.put("dup", "second");
        assertEquals(1, fresh.size(), "Size must remain 1 after overwriting same key");
        assertEquals("second", fresh.get("dup"), "Value must be the most recent one");
    }

    @Test
    void heterogeneousKeysAndValuesAreSupported() {
        CompactMap<Object, Object> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }
        };
        Map<Object, Object> fresh = map.getNewMap();
        fresh.put("stringKey", "stringValue");
        fresh.put(42, Arrays.asList("list", "of", "strings"));
        fresh.put(new CustomKey(7), null);
        assertEquals("stringValue", fresh.get("stringKey"));
        assertEquals(Arrays.asList("list", "of", "strings"), fresh.get(42));
        assertTrue(fresh.containsKey(new CustomKey(7)));
        assertNull(fresh.get(new CustomKey(7)));
    }

    @Test
    void clearEmptiesMap() {
        CompactMap<String, Integer> map = new CompactMap<>() {

            @Override
            protected int compactSize() {
                return 3;
            }
        };
        Map<String, Integer> fresh = map.getNewMap();
        fresh.put("a", 1);
        fresh.put("b", 2);
        assertFalse(fresh.isEmpty(), "Map should not be empty before clear");
        fresh.clear();
        assertEquals(0, fresh.size(), "Size must be zero after clear");
        assertTrue(fresh.isEmpty(), "isEmpty() must return true after clear");
    }
}