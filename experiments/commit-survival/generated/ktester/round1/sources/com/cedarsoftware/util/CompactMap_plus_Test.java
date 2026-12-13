package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Proxy;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CompactMap_plus_Test {

    /**
     * Instance under test, created fresh for each test method.
     */
    private CompactMap<String, Integer> map;

    private static final String EXPECTED_MESSAGE = "Unsupported operation [plus] or [+] between Maps.  Use putAll() instead.";

    /**
     * Runs before each test – creates a new CompactMap instance.
     */
    @BeforeEach
    void setupBeforeEach() {
        map = new CompactMap<>();
        // Populate with a few entries to ensure the map is in a realistic state.
        map.put("one", 1);
        map.put("two", 2);
    }

    /**
     * Runs after each test – clears the reference for GC.
     */
    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    /**
     * Supplies test data for the parameterized plus test.
     */
    private static Stream<Arguments> providePlusArguments() {
        // Dynamic proxy implementing Map
        Object mapProxy = Proxy.newProxyInstance(CompactMap.class.getClassLoader(), new Class[] { Map.class }, (proxy, method, args) -> null);
        // Anonymous subclass of CompactMap with an entry
        CompactMap<String, String> anonCompactMap = new CompactMap<>() {

            {
                put("a", "b");
            }
        };
        // Populated HashMap with entries
        HashMap<String, String> populatedHashMap = new HashMap<>() {

            {
                put("x", "y");
                put("y", "z");
            }
        };
        return Stream.of(Arguments.of("HashMap (empty)", new HashMap<>()), Arguments.of("String argument", "someString"), Arguments.of("Another CompactMap instance (empty)", new CompactMap<>()), Arguments.of("TreeMap instance", new TreeMap<>()), Arguments.of("Collections.emptyMap()", Collections.emptyMap()), Arguments.of("ConcurrentHashMap instance", new ConcurrentHashMap<>()), Arguments.of("Plain Object", new Object()), Arguments.of("Primitive int array", new int[] { 1, 2, 3 }), Arguments.of("ArrayList (empty collection)", new ArrayList<>()), Arguments.of("Boxed Integer", Integer.valueOf(42)), Arguments.of("Dynamic proxy implementing Map", mapProxy), Arguments.of("Anonymous subclass of CompactMap with entry", anonCompactMap), Arguments.of("Populated HashMap with entries", populatedHashMap), Arguments.of("Unmodifiable view of a HashMap", Collections.unmodifiableMap(new HashMap<>())), Arguments.of("Synchronized wrapper around a HashMap", Collections.synchronizedMap(new HashMap<>())));
    }

    /**
     * Verifies that calling plus with a non‑null argument throws the expected exception.
     */
    @Test
    void plus_WithNonNullArgument_ThrowsUnsupportedOperationException() {
        Map<String, Integer> other = new HashMap<>();
        other.put("three", 3);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> map.plus(other));
        assertEquals("Unsupported operation [plus] or [+] between Maps.  Use putAll() instead.", ex.getMessage());
    }

    /**
     * Verifies that calling plus with a null argument also throws the expected exception.
     */
    @Test
    void plus_WithNullArgument_ThrowsUnsupportedOperationException() {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> map.plus(null));
        assertEquals("Unsupported operation [plus] or [+] between Maps.  Use putAll() instead.", ex.getMessage());
    }

    /**
     * Parameterized test that supplies a wide variety of argument types to {@code plus(Object)}.
     * All of them must result in {@link UnsupportedOperationException} with the same message.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("providePlusArguments")
    void plus_WithVariousArguments_ThrowsUnsupportedOperationException(String description, Object right) {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> map.plus(right), () -> "Expected UnsupportedOperationException for: " + description);
        assertEquals(EXPECTED_MESSAGE, ex.getMessage(), () -> "Incorrect message for: " + description);
    }
}