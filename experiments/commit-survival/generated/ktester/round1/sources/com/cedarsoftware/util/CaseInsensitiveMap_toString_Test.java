package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
// <-- added import for Mockito
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_toString_Test {

    /**
     * Instance of the class under test.
     */
    private CaseInsensitiveMap<String, Integer> ciMap;

    /**
     * Reference map used to build the expected {@code toString()} value.
     */
    private Map<String, Integer> referenceMap;

    /**
     * Holds the current test instance so that static {@code MethodSource} lambdas can access it.
     */
    private static final ThreadLocal<CaseInsensitiveMap_toString_Test> CURRENT = new ThreadLocal<>();

    @BeforeEach
    void setupBeforeEach() {
        ciMap = new CaseInsensitiveMap<>();
        referenceMap = new LinkedHashMap<>();
        CURRENT.set(this);
    }

    @AfterEach
    void teardownAfterEach() {
        ciMap = null;
        referenceMap = null;
        CURRENT.remove();
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// 1. empty map
        Arguments.of("empty map", (Runnable) () -> {
            // nothing to add – maps are already empty
        }, "{}", true), // 2. single entry
        Arguments.of("single entry", (Runnable) () -> {
            CaseInsensitiveMap_toString_Test test = CURRENT.get();
            test.ciMap.put("Key", 0);
            test.referenceMap.put("Key", 0);
        }, "{Key=0}", true), // 3. three ordered entries preserving insertion order
        Arguments.of("three ordered entries", (Runnable) () -> {
            CaseInsensitiveMap_toString_Test test = CURRENT.get();
            test.ciMap.put("a", 1);
            test.ciMap.put("b", 2);
            test.ciMap.put("c", 3);
            test.referenceMap.put("a", 1);
            test.referenceMap.put("b", 2);
            test.referenceMap.put("c", 3);
        }, "{a=1, b=2, c=3}", true), // 4. null key and null value
        Arguments.of("null key and null value", (Runnable) () -> {
            CaseInsensitiveMap_toString_Test test = CURRENT.get();
            test.ciMap.put(null, null);
            test.referenceMap.put(null, null);
        }, "{null=null}", true), // 5. ConcurrentHashMap unordered entries
        Arguments.of("unordered ConcurrentHashMap entries", (Runnable) () -> {
            CaseInsensitiveMap_toString_Test test = CURRENT.get();
            Map<String, Integer> concurrent = new ConcurrentHashMap<>();
            concurrent.put("alpha", 1);
            concurrent.put("beta", 2);
            setInternalMap(test.ciMap, concurrent);
        }, "alpha=1 and beta=2", false), // 6. removal scenario
        Arguments.of("remove one entry", (Runnable) () -> {
            CaseInsensitiveMap_toString_Test test = CURRENT.get();
            test.ciMap.put("first", 1);
            test.ciMap.put("second", 2);
            test.ciMap.remove("second");
            test.referenceMap.put("first", 1);
        }, "{first=1}", true));
    }

    /**
     * Replaces the private {@code map} field of {@code ciMap} with {@code newMap}.
     */
    private static void setInternalMap(CaseInsensitiveMap<?, ?> ciMap, Map<?, ?> newMap) {
        try {
            Field field = CaseInsensitiveMap.class.getDeclaredField("map");
            field.setAccessible(true);
            field.set(ciMap, newMap);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to set internal map via reflection", e);
        }
    }

    private static Stream<Arguments> dynamicBasicCases() {
        return basicFunctionalityProvider();
    }

    @Test
    void toString_EmptyMap_ReturnsEmptyBraces() {
        assertEquals(referenceMap.toString(), ciMap.toString(), "toString() of an empty CaseInsensitiveMap should match an empty LinkedHashMap");
    }

    @Test
    void toString_WithEntries_ReturnsWrappedMapString() {
        ciMap.put("One", 1);
        ciMap.put("Two", 2);
        ciMap.put("Three", 3);
        referenceMap.put("One", 1);
        referenceMap.put("Two", 2);
        referenceMap.put("Three", 3);
        assertEquals(referenceMap.toString(), ciMap.toString(), "toString() should delegate to the wrapped map's toString()");
    }

    @Test
    void toString_WithCaseInsensitiveKeys_ReflectsStoredKeyCase() {
        // first insertion with capital “K”
        ciMap.put("Key", 10);
        // second insertion with lower‑case “k” overwrites the value but the
        // original key case is retained by the map implementation.
        ciMap.put("key", 20);
        // The reference map must use the same key that the map retains.
        referenceMap.put("Key", 20);
        assertEquals(referenceMap.toString(), ciMap.toString(), "toString() should reflect the final stored key (case‑insensitive replacement)");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("basicFunctionalityProvider")
    void toString_BasicFunctionality(String description, Runnable setup, String expected, boolean orderSensitive) {
        setup.run();
        String actual = ciMap.toString();
        if (orderSensitive) {
            assertEquals(expected, actual, () -> "Unexpected toString() for case: " + description);
        } else {
            for (String fragment : expected.split(" and ")) {
                assertTrue(actual.contains(fragment.trim()), () -> "Expected fragment '" + fragment + "' not found in: " + actual);
            }
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("dynamicBasicCases")
    void toString_BasicFunctionality_Dynamic(String description, Runnable setup, String expected, boolean orderSensitive) {
        setup.run();
        String actual = ciMap.toString();
        if (orderSensitive) {
            assertEquals(expected, actual, () -> "Unexpected toString() for case: " + description);
        } else {
            for (String fragment : expected.split(" and ")) {
                assertTrue(actual.contains(fragment.trim()), () -> "Expected fragment '" + fragment + "' not found in: " + actual);
            }
        }
    }

    @Test
    void toString_SingleEntry() {
        ciMap.put("Key", 0);
        referenceMap.put("Key", 0);
        assertEquals(referenceMap.toString(), ciMap.toString(), "Single entry should be rendered as {Key=0}");
    }

    @Test
    void toString_ThreeOrderedEntries() {
        ciMap.put("a", 1);
        ciMap.put("b", 2);
        ciMap.put("c", 3);
        referenceMap.put("a", 1);
        referenceMap.put("b", 2);
        referenceMap.put("c", 3);
        assertEquals(referenceMap.toString(), ciMap.toString(), "Ordered insertion should be preserved");
    }

    @Test
    void toString_NullKeyAndValue() {
        ciMap.put(null, null);
        referenceMap.put(null, null);
        assertEquals(referenceMap.toString(), ciMap.toString(), "Map with null key/value should render as {null=null}");
    }

    @Test
    void toString_UnorderedConcurrentHashMapEntries() {
        Map<String, Integer> concurrent = new ConcurrentHashMap<>();
        concurrent.put("alpha", 1);
        concurrent.put("beta", 2);
        setInternalMap(ciMap, concurrent);
        String actual = ciMap.toString();
        assertAll(() -> assertTrue(actual.contains("alpha=1"), "Should contain alpha=1"), () -> assertTrue(actual.contains("beta=2"), "Should contain beta=2"));
    }

    @Test
    void toString_RemoveOneEntry() {
        ciMap.put("first", 1);
        ciMap.put("second", 2);
        ciMap.remove("second");
        referenceMap.put("first", 1);
        assertEquals(referenceMap.toString(), ciMap.toString(), "After removal, only remaining entry should be shown");
    }

    @Test
    void toString_TreeMapOrdering() {
        TreeMap<String, Integer> tree = new TreeMap<>();
        tree.put("b", 2);
        tree.put("a", 1);
        tree.put("c", 3);
        setInternalMap(ciMap, tree);
        assertEquals("{a=1, b=2, c=3}", ciMap.toString(), "TreeMap should produce a sorted string representation");
    }

    @Test
    void toString_NullWrappedMap_ThrowsNPE() throws Exception {
        setInternalMap(ciMap, null);
        assertThrows(NullPointerException.class, ciMap::toString, "Calling toString() on a CaseInsensitiveMap with a null internal map should throw NPE");
    }

    @Test
    void toString_WrappedMapThrowsUncheckedException_Propagates() {
        Map<String, Integer> evilMap = Mockito.mock(Map.class);
        Mockito.when(evilMap.toString()).thenThrow(new IllegalStateException("evil toString"));
        setInternalMap(ciMap, evilMap);
        IllegalStateException ex = assertThrows(IllegalStateException.class, ciMap::toString, "Exception from wrapped map should be propagated");
        assertEquals("evil toString", ex.getMessage());
    }
}
