package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapUtilities_getOrThrow_Test {

    /**
     * Map used by the tests – re‑initialised before each test.
     */
    private Map<String, Object> map;

    @BeforeEach
    void setupBeforeEach() {
        // Use a TreeMap to keep deterministic ordering (not required for logic,
        // but mirrors the original test class).
        map = new TreeMap<>();
        // present with non‑null value
        map.put("foo", Boolean.TRUE);
        // present with null value
        map.put("bar", null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid accidental cross‑test contamination.
        map.clear();
        map = null;
    }

    private static Stream<Arguments> provideKeyPresentScenarios() {
        return Stream.of(Arguments.of(new HashMap<String, Object>() {

            {
                put("alpha", "A");
            }
        }, "alpha", "A"), Arguments.of(new HashMap<String, Object>() {

            {
                put("beta", null);
            }
        }, "beta", null));
    }

    @Test
    void testGetOrThrowReturnsExistingNonNullValue() throws Exception {
        Object result = MapUtilities.getOrThrow(map, "foo", new RuntimeException("should not be thrown"));
        assertTrue(result instanceof Boolean, "Result should be a Boolean");
        assertTrue((Boolean) result, "Value associated with key \"foo\" should be true");
    }

    @Test
    void testGetOrThrowReturnsExistingNullValue() throws Exception {
        Object result = MapUtilities.getOrThrow(map, "bar", new RuntimeException("should not be thrown"));
        assertNull(result, "Value associated with key \"bar\" is null and should be returned as null");
    }

    @Test
    void testGetOrThrowThrowsProvidedThrowableWhenKeyMissing() {
        RuntimeException thrown = new RuntimeException("key not present");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> MapUtilities.getOrThrow(map, "baz", thrown));
        assertEquals("key not present", ex.getMessage(), "The throwable supplied to getOrThrow must be re‑thrown unchanged");
    }

    @Test
    void testGetOrThrowNullMapParameter() {
        NullPointerException npe = assertThrows(NullPointerException.class, () -> MapUtilities.getOrThrow(null, "any", new RuntimeException("ignored")));
        assertEquals("Map parameter cannot be null", npe.getMessage(), "Null map argument should produce a specific NPE message");
    }

    @Test
    void testGetOrThrowNullThrowableParameter() {
        NullPointerException npe = assertThrows(NullPointerException.class, () -> MapUtilities.getOrThrow(map, "foo", null));
        assertEquals("Throwable object cannot be null", npe.getMessage(), "Null throwable argument should produce a specific NPE message");
    }

    /**
     * Group: Null Map Parameter (already covered above, but exercised with a different throwable).
     */
    @Test
    void testNullMapParameterWithIllegalArgumentException() {
        NullPointerException npe = assertThrows(NullPointerException.class, () -> MapUtilities.getOrThrow(null, "anyKey", new IllegalArgumentException("msg")));
        assertEquals("Map parameter cannot be null", npe.getMessage());
    }

    /**
     * Group: Null Throwable Parameter (already covered above, but using a different map instance).
     */
    @Test
    void testNullThrowableParameterWithDifferentMap() {
        Map<String, Integer> localMap = new HashMap<>();
        NullPointerException npe = assertThrows(NullPointerException.class, () -> MapUtilities.getOrThrow(localMap, "anyKey", null));
        assertEquals("Throwable object cannot be null", npe.getMessage());
    }

    /**
     * Group: Key Present Returns Value
     */
    @Test
    void testKeyPresentReturnsValue() throws Exception {
        Map<String, Integer> localMap = new HashMap<>() {

            {
                put("k", 42);
            }
        };
        Object result = MapUtilities.getOrThrow(localMap, "k", new IllegalStateException("should not be thrown"));
        assertEquals(42, result);
    }

    /**
     * Group: Key Present With Null Value Returns Null
     */
    @Test
    void testKeyPresentWithNullValueReturnsNull() throws Exception {
        Map<String, String> localMap = new HashMap<>() {

            {
                put("k", null);
            }
        };
        Object result = MapUtilities.getOrThrow(localMap, "k", new IllegalArgumentException("should not be thrown"));
        assertNull(result);
    }

    /**
     * Group: Key Absent Throws Provided Throwable
     */
    @Test
    void testKeyAbsentThrowsProvidedThrowable() {
        Map<String, Integer> localMap = new HashMap<>() {

            {
                put("a", 1);
            }
        };
        IllegalArgumentException iae = new IllegalArgumentException("key not found");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapUtilities.getOrThrow(localMap, "missing", iae));
        assertSame(iae, ex, "The exact throwable instance must be re‑thrown");
        assertEquals("key not found", ex.getMessage());
    }

    /**
     * Group: Checked Exception Propagation
     */
    @Test
    void testCheckedExceptionPropagation() {
        Map<String, String> localMap = new HashMap<>() {

            {
                put("x", "y");
            }
        };
        Exception checked = new Exception("checked exception");
        Exception ex = assertThrows(Exception.class, () -> MapUtilities.getOrThrow(localMap, "z", checked));
        assertSame(checked, ex, "Checked exception instance must be propagated unchanged");
        assertEquals("checked exception", ex.getMessage());
    }

    /**
     * Group: Empty Map Throws Throwable
     */
    @Test
    void testEmptyMapThrowsThrowable() {
        Map<String, String> emptyMap = new HashMap<>();
        IllegalStateException ise = new IllegalStateException("empty map");
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> MapUtilities.getOrThrow(emptyMap, "any", ise));
        assertSame(ise, ex);
        assertEquals("empty map", ex.getMessage());
    }

    /**
     * Group: Map Contains Null Key and Null Key Parameter Returns Value
     */
    @Test
    void testMapContainsNullKeyReturnsValue() throws Exception {
        Map<Object, String> localMap = new HashMap<>() {

            {
                put(null, "nullKeyValue");
            }
        };
        Object result = MapUtilities.getOrThrow(localMap, null, new IllegalArgumentException("should not be thrown"));
        assertEquals("nullKeyValue", result);
    }

    /**
     * Group: Null Key Parameter Not Present Throws Throwable
     */
    @Test
    void testNullKeyParameterNotPresentThrowsThrowable() {
        Map<String, Integer> localMap = new HashMap<>() {

            {
                put("a", 1);
            }
        };
        IllegalArgumentException iae = new IllegalArgumentException("null key missing");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapUtilities.getOrThrow(localMap, null, iae));
        assertSame(iae, ex);
        assertEquals("null key missing", ex.getMessage());
    }

    /**
     * Group: Different Map Implementations Preserve Behavior
     */
    @Test
    void testLinkedHashMapBehaviorIsIdentical() throws Exception {
        Map<String, String> linkedMap = new LinkedHashMap<>() {

            {
                put("k1", "v1");
            }
        };
        Object result = MapUtilities.getOrThrow(linkedMap, "k1", new IllegalStateException("should not be thrown"));
        assertEquals("v1", result);
    }

    /**
     * Group: Throwable Instance Identity
     */
    @Test
    void testThrowableInstanceIdentity() {
        Map<String, Integer> localMap = new HashMap<>() {

            {
                put("a", 1);
            }
        };
        IllegalArgumentException supplied = new IllegalArgumentException("identical instance");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapUtilities.getOrThrow(localMap, "b", supplied));
        assertSame(supplied, ex, "The method must re‑throw the exact throwable instance supplied");
    }

    /**
     * Group: Both Map and Throwable Null – map null should win
     */
    @Test
    void testBothMapAndThrowableNull() {
        NullPointerException npe = assertThrows(NullPointerException.class, () -> MapUtilities.getOrThrow(null, "anyKey", null));
        assertEquals("Map parameter cannot be null", npe.getMessage(), "Map‑null validation should be performed before throwable‑null validation");
    }

    @ParameterizedTest(name = "[{index}] map={0}, key={1}, throwable={2}")
    @MethodSource("provideKeyPresentScenarios")
    void testKeyPresentParameterized(Map<String, Object> testMap, Object key, Object expected) throws Exception {
        Object result = MapUtilities.getOrThrow(testMap, key, new RuntimeException("should not be thrown"));
        assertEquals(expected, result);
    }
}
