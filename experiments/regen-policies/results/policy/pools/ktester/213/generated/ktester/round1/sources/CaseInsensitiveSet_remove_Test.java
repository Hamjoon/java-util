package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_remove_Test {

    private CaseInsensitiveSet<Object> set;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh set before each test
        set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        // non‑String element
        set.add(42);
        set.add("Cherry");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required
        set = null;
    }

    /**
     * Provides test data for the “basic behavior” group.
     */
    private static Stream<Arguments> basicBehaviorProvider() {
        return Stream.of(// element, expectedResult, description
        Arguments.of("alpha", true, "The set contains the string \"alpha\"."), Arguments.of("beta", false, "The set does not contain the string \"beta\"."), Arguments.of(null, NullPointerException.class, "Underlying map does not permit null keys."), Arguments.of(123, false, "Set holds only String elements; Integer not present."), Arguments.of("TeSt", true, "Case‑insensitive removal of \"test\"."));
    }

    /**
     * Uses reflection to replace the private {@code map} field of {@link CaseInsensitiveSet}
     * with the supplied map (or {@code null}). This is required for testing behaviour
     * under non‑standard backing map configurations.
     *
     * @param target the {@code CaseInsensitiveSet} instance whose map should be replaced
     * @param newMap the new map to inject; may be {@code null}
     * @throws Exception if reflection fails
     */
    private static void setMap(CaseInsensitiveSet<?> target, Map<?, ?> newMap) throws Exception {
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(target, newMap);
    }

    @Test
    void removeExistingStringSameCase() {
        // remove returns true when the element is present
        assertTrue(set.remove("Apple"));
        // element is really gone
        assertFalse(set.contains("Apple"));
        // size decreased by one
        assertEquals(3, set.size());
    }

    @Test
    void removeExistingStringDifferentCase() {
        // case‑insensitive removal
        assertTrue(set.remove("bAnAnA"));
        assertFalse(set.contains("BANANA"));
        assertEquals(3, set.size());
    }

    @Test
    void removeNonExistingString() {
        // trying to remove a string that is not in the set returns false
        assertFalse(set.remove("Durian"));
        // original contents stay untouched
        assertTrue(set.contains("Apple"));
        assertTrue(set.contains("Banana"));
        assertEquals(4, set.size());
    }

    @Test
    void removeNonStringElement() {
        // removal of a non‑String element works like a normal Set
        assertTrue(set.remove(42));
        assertFalse(set.contains(42));
        assertEquals(3, set.size());
    }

    @Test
    void removeFromEmptySet() {
        CaseInsensitiveSet<Object> empty = new CaseInsensitiveSet<>();
        assertFalse(empty.remove("anything"));
        assertEquals(0, empty.size());
    }

    @Test
    void removeSameElementTwice() {
        // first removal succeeds
        assertTrue(set.remove("Cherry"));
        // second removal fails because it is already gone
        assertFalse(set.remove("CHERRY"));
        assertEquals(3, set.size());
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("basicBehaviorProvider")
    void removeBasicBehavior(Object element, Object expected, String description) {
        // Prepare a fresh set that contains "alpha" and "test"
        set.clear();
        set.add("alpha");
        // lower‑case entry for the mixed‑case test
        set.add("test");
        if (expected instanceof Class && RuntimeException.class.isAssignableFrom((Class<?>) expected)) {
            // Expected an exception
            assertThrows((Class<? extends Throwable>) expected, () -> set.remove(element));
        } else {
            // Expected a boolean result
            boolean expectedBool = (Boolean) expected;
            assertEquals(expectedBool, set.remove(element), description);
        }
    }

    @Test
    void removeAfterClear() {
        // Populate with a known element, clear, then attempt removal
        set.add("epsilon");
        set.clear();
        assertFalse(set.remove("epsilon"));
        assertEquals(0, set.size());
    }

    @Test
    void removeElementAddedWithDifferentCase() {
        // Add lower‑case version, remove mixed‑case
        set.clear();
        set.add("testcase");
        assertTrue(set.remove("TeStCaSe"));
        assertFalse(set.contains("testcase"));
    }

    @Test
    void removeDifferentObjectButEqualString() {
        // StringBuilder is not equal to a String, removal should fail
        set.clear();
        set.add("alpha");
        StringBuilder sb = new StringBuilder("alpha");
        assertFalse(set.remove(sb));
        assertTrue(set.contains("alpha"));
    }

    @Test
    void removeWithConcurrentSkipListMapBacking() throws Exception {
        // Replace backing map with a ConcurrentSkipListMap using CASE_INSENSITIVE_ORDER
        ConcurrentSkipListMap<String, Object> concurrentMap = new ConcurrentSkipListMap<>(String.CASE_INSENSITIVE_ORDER);
        set = new CaseInsensitiveSet<>();
        // inject the custom map BEFORE adding elements
        setMap(set, concurrentMap);
        set.add("omega");
        set.add("lambda");
        // Verify removal works
        assertTrue(set.remove("OMEGA"));
        assertFalse(set.contains("omega"));
        assertEquals(1, set.size());
    }

    @Test
    void removeWithTreeMapCausingClassCastException() throws Exception {
        // TreeMap with String comparator will throw ClassCastException for non‑String keys
        TreeMap<String, Object> treeMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        set = new CaseInsensitiveSet<>();
        // inject the custom map BEFORE adding elements
        setMap(set, treeMap);
        set.add("alpha");
        assertThrows(ClassCastException.class, () -> set.remove(123));
    }

    @Test
    void removeFromUnmodifiableMapThrowsUnsupportedOperationException() throws Exception {
        // Wrap a TreeMap in an unmodifiable view
        Map<String, Object> unmodifiable = Collections.unmodifiableMap(new TreeMap<>(String.CASE_INSENSITIVE_ORDER));
        set = new CaseInsensitiveSet<>();
        set.add("zeta");
        // inject the unmodifiable map
        setMap(set, unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> set.remove("zeta"));
    }

    @Test
    void removeWhenInternalMapIsNullThrowsNullPointerException() throws Exception {
        // Create a set and force its internal map to null via reflection
        set = new CaseInsensitiveSet<>();
        // explicitly set the map field to null
        setMap(set, null);
        assertThrows(NullPointerException.class, () -> set.remove("any"));
    }
}
