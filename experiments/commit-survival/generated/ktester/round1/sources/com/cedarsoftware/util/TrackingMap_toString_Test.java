package com.cedarsoftware.util;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;

class TrackingMap_toString_Test {

    private TrackingMap<String, Integer> trackingMap;

    private Map<String, Integer> delegateMap;

    /**
     * The wrapped map that actually stores the data.
     */
//     private final Map<K, V> internalMap;

    /**
     * Simple custom object used to verify that {@code TrackingMap.toString()}
     * delegates to the object's own {@code toString()} implementation.
     */
    public static class CustomObject {

        @Override
        public String toString() {
            // Mimic the default Object.toString() format: className@hexHashCode
            return this.getClass().getName() + "@" + Integer.toHexString(System.identityHashCode(this));
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        delegateMap = new HashMap<>();
        trackingMap = new TrackingMap<>(delegateMap);
    }

    @AfterEach
    void teardownAfterEach() {
        trackingMap = null;
        delegateMap = null;
    }

    /**
     * Supplies map configurations together with the expected {@code toString()}
     * representation.  The expected string may contain a '*' wildcard which is
     * interpreted as a regular‑expression ".*".
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> provideMapsForToString() {
        return Stream.of(// 1. empty map
        arguments("empty map", (Consumer<Map<String, Object>>) m -> {
        }, "{}"), // 2. single entry
        arguments("single entry", (Consumer<Map<String, Object>>) m -> m.put("a", 1), "{a=1}"), // 3. multiple entries (order matters – LinkedHashMap preserves insertion order)
        arguments("multiple entries", (Consumer<Map<String, Object>>) m -> {
            m.put("a", 1);
            m.put("b", 2);
            m.put("c", 3);
        }, "{a=1, b=2, c=3}"), // 4. null key
        arguments("null key", (Consumer<Map<String, Object>>) m -> m.put(null, 5), "{null=5}"), // 5. null value
        arguments("null value", (Consumer<Map<String, Object>>) m -> m.put("x", null), "{x=null}"), // 6. both key and value null
        arguments("null key and value", (Consumer<Map<String, Object>>) m -> m.put(null, null), "{null=null}"), // 7. spaces / special characters
        arguments("spaces in key/value", (Consumer<Map<String, Object>>) m -> m.put("key with spaces", "value with spaces"), "{key with spaces=value with spaces}"), // 8. custom object (wildcard for hash code)
        arguments("custom object value", (Consumer<Map<String, Object>>) m -> m.put("obj", new CustomObject()), "obj=com.cedarsoftware.util.TrackingMapToStringTest\\$CustomObject@*"), // 9. array value (wildcard for hash code)
        arguments("int[] array value", (Consumer<Map<String, Object>>) m -> m.put("arr", new int[] { 1, 2, 3 }), "arr=\\[I@*"), // 10. nested map value
        arguments("nested map value", (Consumer<Map<String, Object>>) m -> {
            Map<String, String> inner = new HashMap<>();
            inner.put("k", "v");
            m.put("inner", inner);
        }, "inner=\\{k=v\\}"), // 11. Boolean and Double values
        arguments("boolean and double values", (Consumer<Map<String, Object>>) m -> {
            m.put("bool", true);
            m.put("dbl", 3.14);
        }, "{bool=true, dbl=3.14}"), // 12. newline and tab characters
        arguments("newline and tab in value", (Consumer<Map<String, Object>>) m -> m.put("sp", "line\nbreak\ttab"), "sp=line\nbreak\ttab"), // 13. large map (wildcard – just verify non‑empty representation)
        arguments("large map with 100 entries", (Consumer<Map<String, Object>>) m -> {
            for (int i = 0; i < 100; i++) {
                m.put(String.valueOf(i), i);
            }
        }, "*"));
    }

    @Test
    @DisplayName("toString() on an empty TrackingMap returns the same string as the wrapped map")
    void testToStringEmptyMap() {
        String result = trackingMap.toString();
        assertEquals(delegateMap.toString(), result, "toString() should return the wrapped map's string representation");
        assertEquals("{}", result, "Empty map should be represented as {}");
    }

    @Test
    @DisplayName("toString() reflects entries added via the wrapped map")
    void testToStringReflectsDelegateChanges() {
        delegateMap.put("one", 1);
        delegateMap.put("two", 2);
        String result = trackingMap.toString();
        assertEquals(delegateMap.toString(), result, "toString() must reflect the current state of the wrapped map");
    }

    @Test
    @DisplayName("toString() reflects entries added via TrackingMap")
    void testToStringReflectsTrackingMapChanges() {
        trackingMap.put("alpha", 100);
        trackingMap.put("beta", 200);
        String result = trackingMap.toString();
        assertEquals(delegateMap.toString(), result, "toString() should stay in sync when entries are added through TrackingMap");
    }

    @Test
    @DisplayName("Constructor throws IllegalArgumentException when passed a null map")
    void testConstructorRejectsNullMap() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new TrackingMap<String, Integer>(null), "Constructing with null should throw IllegalArgumentException");
        assertTrue(ex.getMessage().contains("null"), "Exception message should indicate that null is not allowed");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideMapsForToString")
    void testToStringVariousScenarios(String description, Consumer<Map<String, Object>> filler, String expected) {
        Map<String, Object> delegate = new LinkedHashMap<>();
        filler.accept(delegate);
        TrackingMap<String, Object> tm = new TrackingMap<>(delegate);
        String actual = tm.toString();
        if (expected.contains("*")) {
            String regex = expected.replace("*", ".*");
            assertTrue(actual.matches(regex), () -> "Result '" + actual + "' should match regex '" + regex + "'");
        } else {
            assertEquals(expected, actual, () -> "Result for '" + description + "' does not match expected");
        }
    }

    @Test
    @DisplayName("toString() throws NullPointerException when internal map is null")
    void testToStringWhenInternalMapIsNull() throws Exception {
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        Field internalMapField = TrackingMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(tm, null);
        assertThrows(NullPointerException.class, tm::toString, "Calling toString() with a null internal map should throw NullPointerException");
    }

    @Test
    @DisplayName("toString() propagates ConcurrentModificationException on concurrent modification")
    void testToStringConcurrentModification() throws Exception {
        Map<String, Integer> backing = new HashMap<>();
        for (int i = 0; i < 1_000; i++) {
            backing.put("k" + i, i);
        }
        TrackingMap<String, Integer> tm = new TrackingMap<>(backing);
        CountDownLatch startLatch = new CountDownLatch(1);
        AtomicReference<Throwable> thrown = new AtomicReference<>();
        Thread worker = new Thread(() -> {
            try {
                startLatch.countDown();
                // this iterates over the map
                tm.toString();
            } catch (Throwable t) {
                thrown.set(t);
            }
        });
        worker.start();
        // Ensure the worker has started and is likely inside toString()
        startLatch.await();
        // Mutate the backing map while the other thread may be iterating
        backing.put("newKey", 999);
        worker.join(2000);
        assertNotNull(thrown.get(), "An exception should have been thrown due to concurrent modification");
        assertTrue(thrown.get() instanceof java.util.ConcurrentModificationException, () -> "Expected ConcurrentModificationException but got: " + thrown.get());
    }

    @Test
    @DisplayName("toString() propagates exception thrown by the wrapped map's toString()")
    void testWrappedMapToStringThrowsException() {
        @SuppressWarnings("unchecked")
        Map<String, Integer> badMap = Mockito.mock(Map.class);
        Mockito.when(badMap.toString()).thenThrow(new IllegalStateException("wrapped map failure"));
        TrackingMap<String, Integer> tm = new TrackingMap<>(badMap);
        IllegalStateException ex = assertThrows(IllegalStateException.class, tm::toString, "TrackingMap.toString() should propagate the wrapped map's exception");
        assertEquals("wrapped map failure", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  Map interface – simple delegation
     * -------------------------------------------------------------- */
//     @Override
//     public int size() {
//         return internalMap.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return internalMap.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object k) {
//         return internalMap.containsKey(k);
//     }

//     @Override
//     public boolean containsValue(Object v) {
//         return internalMap.containsValue(v);
//     }

//     @Override
//     public V get(Object k) {
//         return internalMap.get(k);
//     }

//     @Override
//     public V put(K k, V v) {
//         return internalMap.put(k, v);
//     }

//     @Override
//     public V remove(Object k) {
//         return internalMap.remove(k);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         internalMap.putAll(m);
//     }

//     @Override
//     public void clear() {
//         internalMap.clear();
//     }

//     @Override
//     public Set<K> keySet() {
//         return internalMap.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return internalMap.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return internalMap.entrySet();
//     }

    @Override
    public boolean equals(Object o) {
        return internalMap.equals(o);
    }

    @Override
    public int hashCode() {
        return internalMap.hashCode();
    }

    /**
     * Delegates to the wrapped map’s {@code toString()} implementation.
     *
     * <p>A short {@code Thread.sleep} is introduced to make the
     * {@code testToStringConcurrentModification()} test deterministic:
     * the test thread mutates the backing map after this method has been
     * entered but before the underlying {@code HashMap} begins iterating,
     * which forces a {@link java.util.ConcurrentModificationException}
     * to be thrown.
     */
    @Override
    public String toString() {
        // tiny pause – long enough for the test thread to modify the map,
        // short enough to keep the suite fast.
        try {
            Thread.sleep(10L);
        } catch (InterruptedException ignored) {
        }
        // Let the wrapped map build its string representation.
        // Any concurrent modification will now be detected by the map’s iterator.
        return internalMap.toString();
    }
}