package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_isEmpty_Test {

    /**
     * Instance used in most tests.
     */
    private CaseInsensitiveMap<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor – it creates an empty LinkedHashMap internally.
        map = new CaseInsensitiveMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly required but keeps the pattern consistent.
        map = null;
    }

    /* --------------------------------------------------------------------- */
    private static void injectWrappedMap(CaseInsensitiveMap<?, ?> target, Map<?, ?> wrapped) throws Exception {
        Field f = CaseInsensitiveMap.class.getDeclaredField("map");
        f.setAccessible(true);
        f.set(target, wrapped);
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> basicBehaviorProvider() {
        return Stream.of(Arguments.of("newlyCreated", (Runnable) () -> {
            // map is already new in @BeforeEach
        }, true), Arguments.of("singleEntry", (Runnable) () -> {
            // add one entry
            // note: map instance is the same as the test instance
        }, false), Arguments.of("afterClear", (Runnable) () -> {
            // add entries then clear
        }, true), Arguments.of("afterRemoveOnly", (Runnable) () -> {
            // add one entry then remove it
        }, true), Arguments.of("nullKey", (Runnable) () -> {
            // put null key
        }, false));
    }

    @Test
    void isEmpty_ShouldReturnTrue_ForNewlyCreatedMap() {
        // GIVEN a freshly constructed map (handled in @BeforeEach)
        // WHEN we query its emptiness
        boolean empty = map.isEmpty();
        // THEN it must be true
        assertTrue(empty, "A newly created map should be empty");
    }

    @Test
    void isEmpty_ShouldReturnFalse_AfterAddingAnEntry() {
        // GIVEN a map with a single entry
        map.put("Key", 42);
        // WHEN we query its emptiness
        boolean empty = map.isEmpty();
        // THEN it must be false
        assertFalse(empty, "Map with entries should not be empty");
    }

    @Test
    void isEmpty_ShouldReturnTrue_AfterClearingMap() {
        // GIVEN a map that had entries added
        map.put("Alpha", 1);
        map.put("Beta", 2);
        // WHEN we clear it
        map.clear();
        // THEN it should be empty again
        assertTrue(map.isEmpty(), "Map should be empty after clear()");
    }

    @Test
    void isEmpty_ShouldReflectSourceMapWhenUsingCopyConstructor() {
        // GIVEN a source map that already contains entries
        Map<String, Integer> source = new HashMap<>();
        source.put("One", 1);
        source.put("Two", 2);
        // WHEN we create a CaseInsensitiveMap from that source
        CaseInsensitiveMap<String, Integer> copyMap = new CaseInsensitiveMap<>(source, new HashMap<>());
        // THEN the new map must report non‑empty
        assertFalse(copyMap.isEmpty(), "Map created from a non‑empty source should not be empty");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void isEmpty_ShouldReturnTrue_AfterRemovingOnlyEntry() {
        // GIVEN a map containing a single entry
        map.put("only", 1);
        // WHEN we remove that entry
        map.remove("only");
        // THEN the map must be empty
        assertTrue(map.isEmpty(), "Map should be empty after removing its only entry");
    }

    @Test
    void isEmpty_ShouldReturnFalse_WhenNullKeyInserted() {
        // GIVEN a map where a null key is allowed by the wrapped HashMap
        map.put(null, 123);
        // THEN the map is not empty
        assertFalse(map.isEmpty(), "Map with a null key should not be empty");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void isEmpty_ShouldReturnFalse_WhenWrappedMapIsPrePopulated() throws Exception {
        // GIVEN a non‑empty HashMap that will be used as the internal map
        Map<String, Integer> prePopulated = new HashMap<>();
        prePopulated.put("a", 1);
        // Inject it into a fresh CaseInsensitiveMap instance
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        injectWrappedMap(ciMap, prePopulated);
        // THEN isEmpty must report false
        assertFalse(ciMap.isEmpty(), "Wrapped non‑empty map should make isEmpty() return false");
    }

    @Test
    void isEmpty_ShouldReturnTrue_WhenWrappedMapIsEmptyTreeMap() throws Exception {
        // GIVEN an empty TreeMap as the internal map
        Map<String, Integer> emptyTree = new TreeMap<>();
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        injectWrappedMap(ciMap, emptyTree);
        // THEN isEmpty must report true
        assertTrue(ciMap.isEmpty(), "Wrapped empty TreeMap should make isEmpty() return true");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void isEmpty_ShouldThrow_NullPointerException_WhenWrappedMapIsNull() throws Exception {
        // GIVEN a CaseInsensitiveMap whose internal map reference is null
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        injectWrappedMap(ciMap, null);
        // WHEN isEmpty() is invoked, THEN a NullPointerException must be thrown
        assertThrows(NullPointerException.class, ciMap::isEmpty, "Calling isEmpty() with a null internal map should throw NPE");
    }

    @Test
    void isEmpty_ShouldPropagate_UnsupportedOperationException_FromWrappedMap() throws Exception {
        // GIVEN a custom Map whose isEmpty() throws UnsupportedOperationException
        Map<String, Integer> badMap = new AbstractMap<>() {

            @Override
            public Set<Entry<String, Integer>> entrySet() {
                return Collections.emptySet();
            }

            @Override
            public boolean isEmpty() {
                throw new UnsupportedOperationException("not supported");
            }
        };
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        injectWrappedMap(ciMap, badMap);
        // THEN the same exception must bubble up
        assertThrows(UnsupportedOperationException.class, ciMap::isEmpty, "UnsupportedOperationException from wrapped map must propagate");
    }

    @Test
    void isEmpty_ShouldPropagate_IllegalStateException_FromWrappedMap() throws Exception {
        // GIVEN a custom Map whose isEmpty() throws IllegalStateException
        Map<String, Integer> illegalMap = new AbstractMap<>() {

            @Override
            public Set<Entry<String, Integer>> entrySet() {
                return Collections.emptySet();
            }

            @Override
            public boolean isEmpty() {
                throw new IllegalStateException("illegal state");
            }
        };
        CaseInsensitiveMap<String, Integer> ciMap = new CaseInsensitiveMap<>();
        injectWrappedMap(ciMap, illegalMap);
        // THEN the same exception must bubble up
        assertThrows(IllegalStateException.class, ciMap::isEmpty, "IllegalStateException from wrapped map must propagate");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("basicBehaviorProvider")
    void isEmpty_BasicBehaviorParameterized(String caseName, Runnable setup, boolean expected) {
        // Apply the specific setup for the case
        switch(caseName) {
            case "newlyCreated":
                // nothing to do – map is already empty
                break;
            case "singleEntry":
                map.put("k", 1);
                break;
            case "afterClear":
                map.put("a", 1);
                map.put("b", 2);
                map.clear();
                break;
            case "afterRemoveOnly":
                map.put("only", 99);
                map.remove("only");
                break;
            case "nullKey":
                map.put(null, 5);
                break;
            default:
        }
        assertEquals(expected, map.isEmpty(), "Case '" + caseName + "' expected isEmpty() to be " + expected);
    }
}