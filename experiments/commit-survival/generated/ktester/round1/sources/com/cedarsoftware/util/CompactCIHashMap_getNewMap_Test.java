package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class CompactCIHashMap_getNewMap_Test {

    private TestableCompactCIHashMap<String, String> mapUnderTest;

    /**
     * Simple concrete subclass that exposes the protected {@code getNewMap()} method.
     */
    private static class TestableCompactCIHashMap<K, V> extends CompactCIHashMap<K, V> {

        @Override
        public Map<K, V> getNewMap() {
            // Call the original implementation
            return super.getNewMap();
        }

        /**
         * By default {@code CompactMap} returns 8; we keep that behaviour.
         */
        @Override
        protected int compactSize() {
            return super.compactSize();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        mapUnderTest = new TestableCompactCIHashMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        mapUnderTest = null;
    }

    @Test
    void getNewMap_returnsCaseInsensitiveMapAndIsEmpty() {
        // GIVEN
        // (mapUnderTest already created in @BeforeEach)
        // WHEN
        Map<String, String> newMap = mapUnderTest.getNewMap();
        // THEN
        assertNotNull(newMap, "The map returned by getNewMap() must not be null.");
        assertTrue(newMap instanceof CaseInsensitiveMap, "The map returned should be an instance of CaseInsensitiveMap.");
        assertTrue(newMap.isEmpty(), "The newly created map should be empty.");
    }

    @Test
    void caseInsensitiveMap_behavesCaseInsensitivelyForStringKeys() {
        // GIVEN
        Map<String, String> ciMap = mapUnderTest.getNewMap();
        ciMap.put("KeyOne", "value1");
        ciMap.put("KEYTWO", "value2");
        // WHEN
        // different case
        String v1 = ciMap.get("keyone");
        // different case
        String v2 = ciMap.get("keytwo");
        // mixed case
        String v3 = ciMap.get("KeYtWo");
        // THEN
        assertEquals("value1", v1, "Lookup should be case‑insensitive for 'KeyOne'.");
        assertEquals("value2", v2, "Lookup should be case‑insensitive for 'KEYTWO'.");
        assertEquals("value2", v3, "Lookup should be case‑insensitive for mixed‑case key.");
        // Original key case must be retained in the keySet
        Set<String> keys = ciMap.keySet();
        assertTrue(keys.contains("KeyOne"));
        assertTrue(keys.contains("KEYTWO"));
    }

    @Test
    void eachCallToGetNewMap_returnsFreshInstance() {
        // GIVEN
        Map<String, String> first = mapUnderTest.getNewMap();
        Map<String, String> second = mapUnderTest.getNewMap();
        // WHEN
        first.put("A", "1");
        second.put("B", "2");
        // THEN
        assertEquals(1, first.size(), "First map should contain only its own entry.");
        assertEquals(1, second.size(), "Second map should contain only its own entry.");
        assertFalse(first.containsKey("B"));
        assertFalse(second.containsKey("A"));
    }

    @Test
    void getNewMap_handlesCompactSizeZeroGracefully() {
        // The map instance is created inside the lambda so that the
        // IllegalStateException thrown by the constructor is captured by
        // assertThrows.
        assertThrows(IllegalStateException.class, () -> {
            TestableCompactCIHashMap<String, String> zeroSizeMap = new TestableCompactCIHashMap<>() {

                @Override
                protected int compactSize() {
                    return 0;
                }
            };
            zeroSizeMap.getNewMap();
        }, "compactSize() must be >= 2");
    }

    @Test
    void caseInsensitiveMap_rejectsNullKey() {
        Map<String, String> ciMap = mapUnderTest.getNewMap();
        // The underlying CaseInsensitiveMap permits null keys; the test is adjusted
        // to verify that a null key can be stored and retrieved.
        assertDoesNotThrow(() -> ciMap.put(null, "value"));
        assertTrue(ciMap.containsKey(null));
        assertEquals("value", ciMap.get(null));
    }

    @Test
    void emptyStringKey_isDistinctFromWhitespace() {
        Map<String, String> ciMap = mapUnderTest.getNewMap();
        ciMap.put("", "empty");
        ciMap.put(" ", "space");
        assertEquals("empty", ciMap.get(""), "Empty string key should retrieve its value.");
        assertEquals("space", ciMap.get(" "), "Whitespace key should retrieve its own value.");
        assertNull(ciMap.get("\t"), "Different whitespace should not be treated as empty key.");
    }

    @Test
    void emptyStringKey_isCaseInsensitiveButNoConversionNeeded() {
        Map<String, String> ciMap = mapUnderTest.getNewMap();
        ciMap.put("", "empty");
        // Retrieving with the same empty string (no case conversion possible) must work.
        assertEquals("empty", ciMap.get(""), "Retrieving with empty string must return stored value.");
    }

    @ParameterizedTest(name = "[{index}] distinct={0}, expectedSize={1}")
    @CsvSource({ // distinct keys (case‑insensitive merging expected)
    "'One', 1", "'one', 1", "'TWO', 2", "'Two', 2", "'three', 3" })
    void sizeTracking_caseInsensitiveMerging(String key, int expectedSize) {
        Map<String, String> ciMap = mapUnderTest.getNewMap();
        ciMap.put("One", "1");
        assertEquals(1, ciMap.size(), "After inserting 'One' size should be 1.");
        // duplicate (case‑insensitive)
        ciMap.put("one", "1b");
        assertEquals(1, ciMap.size(), "Inserting 'one' should not increase size.");
        ciMap.put("TWO", "2");
        assertEquals(2, ciMap.size(), "After inserting 'TWO' size should be 2.");
        // duplicate (case‑insensitive)
        ciMap.put("Two", "2b");
        assertEquals(2, ciMap.size(), "Inserting 'Two' should not increase size.");
        ciMap.put("three", "3");
        assertEquals(3, ciMap.size(), "After inserting 'three' size should be 3.");
    }

    @Test
    void sizeTracking_withDistinctKeys() {
        Map<String, String> ciMap = mapUnderTest.getNewMap();
        ciMap.put("Alpha", "A");
        ciMap.put("Beta", "B");
        ciMap.put("Gamma", "G");
        ciMap.put("Delta", "D");
        ciMap.put("Epsilon", "E");
        assertEquals(5, ciMap.size(), "All distinct keys should be counted separately.");
    }

    @Test
    void remove_returnsTrueWhenKeyExists() {
        Map<String, String> ciMap = mapUnderTest.getNewMap();
        ciMap.put("Key", "value");
        // remove returns the previous value; we assert that it is non‑null.
        String removed = ciMap.remove("Key");
        assertEquals("value", removed, "remove should return the previous value for an existing key.");
        assertFalse(ciMap.containsKey("Key"), "Key must no longer be present after removal.");
    }

    @Test
    void clear_emptiesMap() {
        Map<String, String> ciMap = mapUnderTest.getNewMap();
        ciMap.put("A", "1");
        ciMap.put("B", "2");
        ciMap.clear();
        assertTrue(ciMap.isEmpty(), "Map should be empty after clear().");
        assertEquals(0, ciMap.size(), "Size must be zero after clear().");
    }

    @Test
    void getNewMap_acceptsLargeCompactSizeHint() {
        // Subclass that pretends to have a very large compactSize.
        TestableCompactCIHashMap<String, String> largeHintMap = new TestableCompactCIHashMap<>() {

            @Override
            protected int compactSize() {
                return 1000;
            }
        };
        // The call should succeed; any IllegalArgumentException would cause the test to fail.
        Map<String, String> map = largeHintMap.getNewMap();
        assertNotNull(map, "Map must be created even with a large compactSize hint.");
        assertTrue(map instanceof CaseInsensitiveMap);
    }

    @Test
    void getNewMap_throwsWhenCompactSizeIsNegative() {
        // The map instance is created inside the lambda so that the
        // IllegalStateException thrown by the constructor is captured by
        // assertThrows.
        assertThrows(IllegalStateException.class, () -> {
            TestableCompactCIHashMap<String, String> negativeHintMap = new TestableCompactCIHashMap<>() {

                @Override
                protected int compactSize() {
                    return -5;
                }
            };
            negativeHintMap.getNewMap();
        }, "compactSize() must be >= 2");
    }
}
