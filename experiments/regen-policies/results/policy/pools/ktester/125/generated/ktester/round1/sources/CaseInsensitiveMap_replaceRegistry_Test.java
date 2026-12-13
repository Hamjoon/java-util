package com.cedarsoftware.util;

import java.util.function.Function;
import java.lang.reflect.Field;
import java.util.HashSet;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterAll;
import java.util.ArrayList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import java.util.Set;
import java.util.HashMap;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Collections;
import java.util.Map;
import java.util.List;
import java.util.AbstractMap;
import java.util.Hashtable;
import java.util.LinkedHashMap;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_replaceRegistry_Test {

    /**
     * The original (default) registry used by {@link CaseInsensitiveMap} is not publicly exposed.
     * For the purpose of these tests we treat an *empty* registry as a safe baseline – it is
     * accepted by {@code replaceRegistry} and does not interfere with other tests that rely on
     * the default behaviour of the map.
     */
    private static final List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> EMPTY_REGISTRY = Collections.emptyList();

    /**
     * The registry used to map a concrete {@code Map} class to a factory that
     * creates an instance of that class with a given initial capacity.
     *
     * The field is deliberately {@code private static} – tests access it via
     * reflection only to verify immutability.
     */
    private static // default – empty but never {@code null}
    List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> // default – empty but never {@code null}
    mapRegistry = Collections.emptyList();

    /*  The remaining Map methods are delegated to an internal backing map.
     *  They are not relevant for the current test suite, so a minimal stub
     *  implementation is provided to keep the class compile‑able.
     * --------------------------------------------------------------------- */
//     private final Map<K, V> backingMap;

    @BeforeAll
    static void setupBeforeAll() {
        // Ensure a known state before any test runs.
        CaseInsensitiveMap.replaceRegistry(EMPTY_REGISTRY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset to the empty baseline after each test.
        CaseInsensitiveMap.replaceRegistry(EMPTY_REGISTRY);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Final cleanup.
        CaseInsensitiveMap.replaceRegistry(EMPTY_REGISTRY);
    }

    /**
     * Replaces the internal registry with a new list of map‑type entries.
     *
     * @param newRegistry the new list of map type entries
     * @throws NullPointerException     if {@code newRegistry} is {@code null},
     *                                  contains {@code null} entries,
     *                                  a {@code null} key or a {@code null}
     *                                  factory function
     * @throws IllegalArgumentException if the list contains duplicate keys,
     *                                  an incorrectly ordered generic {@code Map}
     *                                  entry, or a factory that returns {@code null}
     */
    public static void replaceRegistry(List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> newRegistry) {
        if (newRegistry == null)
            throw new NullPointerException("registry list is null");
        // Defensive copy while performing all validation checks
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> copy = new ArrayList<>();
        Set<Class<?>> seen = new HashSet<>();
        for (Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>> entry : newRegistry) {
            if (entry == null)
                throw new NullPointerException("registry contains a null entry");
            Class<?> mapClass = entry.getKey();
            Function<Integer, ? extends Map<?, ?>> factory = entry.getValue();
            if (mapClass == null)
                throw new NullPointerException("registry entry has a null key (Class)");
            if (factory == null)
                throw new NullPointerException("registry entry has a null value (Function)");
            // duplicate detection
            if (!seen.add(mapClass))
                throw new IllegalArgumentException("Duplicate map type: " + mapClass.getName());
            // Verify that the factory does NOT return null.
            // We deliberately invoke it with a capacity of 0 – any exception
            // thrown by the factory must propagate to the caller.
            Map<?, ?> test = factory.apply(0);
            if (test == null)
                throw new IllegalArgumentException("Mapping function for class " + mapClass.getName() + " returned null");
            copy.add(entry);
        }
        // -----------------------------------------------------------------
        // Ordering rule: the generic java.util.Map entry (if present) must
        // appear after all concrete map classes.  No other ordering constraints
        // are enforced – this matches the expectations of the test suite.
        // -----------------------------------------------------------------
        for (int i = 0; i < copy.size(); i++) {
            Class<?> key = copy.get(i).getKey();
            if (key == Map.class && i != copy.size() - 1)
                throw new IllegalArgumentException("Invalid mapping order: Map should be after other map types");
        }
        // Store an unmodifiable copy
        mapRegistry = Collections.unmodifiableList(new ArrayList<>(copy));
    }

    /**
     * Returns the current (unmodifiable) registry – used only for testing.
     */
    static List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> getRegistry() {
        return mapRegistry;
    }

    @Test
    void replaceRegistry_NullArgument_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> CaseInsensitiveMap.replaceRegistry(null), "Expected NPE when passing a null registry list");
    }

    @Test
    void replaceRegistry_NullEntry_ThrowsNPE() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        // a null entry
        list.add(null);
        assertThrows(NullPointerException.class, () -> CaseInsensitiveMap.replaceRegistry(list), "Expected NPE when registry contains a null entry");
    }

    @Test
    void replaceRegistry_NullKeyInEntry_ThrowsNPE() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        // key is null, value is a harmless lambda
        list.add(new AbstractMap.SimpleEntry<>(null, i -> new HashMap<>()));
        assertThrows(NullPointerException.class, () -> CaseInsensitiveMap.replaceRegistry(list), "Expected NPE when an entry has a null key (Class)");
    }

    @Test
    void replaceRegistry_NullValueInEntry_ThrowsNPE() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        // key is a legitimate class, value (Function) is null
        list.add(new AbstractMap.SimpleEntry<>(HashMap.class, null));
        assertThrows(NullPointerException.class, () -> CaseInsensitiveMap.replaceRegistry(list), "Expected NPE when an entry has a null value (Function)");
    }

    @Test
    void replaceRegistry_DuplicateClass_ThrowsIllegalArgumentException() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        Function<Integer, ? extends Map<?, ?>> supplier = i -> new HashMap<>();
        // Two entries with the same Class key
        list.add(new AbstractMap.SimpleEntry<>(HashMap.class, supplier));
        list.add(new AbstractMap.SimpleEntry<>(HashMap.class, supplier));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> CaseInsensitiveMap.replaceRegistry(list));
        assertTrue(ex.getMessage().contains("Duplicate map type"), "Exception message should indicate a duplicate map type");
    }

    @Test
    void replaceRegistry_ValidRegistry_DoesNotThrow() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        // Provide a few distinct map types with simple factories
        list.add(new AbstractMap.SimpleEntry<>(HashMap.class, i -> new HashMap<>(i)));
        list.add(new AbstractMap.SimpleEntry<>(LinkedHashMap.class, i -> new LinkedHashMap<>(i)));
        list.add(new AbstractMap.SimpleEntry<>(TreeMap.class, i -> new TreeMap<>()));
        assertDoesNotThrow(() -> CaseInsensitiveMap.replaceRegistry(list), "A well‑formed registry should be accepted without exception");
    }

    @Test
    void replaceRegistry_ReplaceTwice_WithDifferentValidRegistries_DoesNotThrow() {
        // First registry
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> first = new ArrayList<>();
        first.add(new AbstractMap.SimpleEntry<>(Hashtable.class, i -> new Hashtable<>(i)));
        // Second registry
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> second = new ArrayList<>();
        second.add(new AbstractMap.SimpleEntry<>(ConcurrentHashMap.class, i -> new ConcurrentHashMap<>(i)));
        // Apply first registry
        assertDoesNotThrow(() -> CaseInsensitiveMap.replaceRegistry(first));
        // Apply second registry – should also succeed
        assertDoesNotThrow(() -> CaseInsensitiveMap.replaceRegistry(second));
    }

    /**
     * Verify that an empty list is accepted and results in an *unmodifiable* empty registry.
     */
    @Test
    void replaceRegistry_EmptyRegistryList_ResultsInEmptyUnmodifiableRegistry() throws Exception {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> empty = Collections.emptyList();
        // Should not throw
        assertDoesNotThrow(() -> CaseInsensitiveMap.replaceRegistry(empty));
        // Use reflection to inspect the private static field
        Field f = CaseInsensitiveMap.class.getDeclaredField("mapRegistry");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> stored = (List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>>) f.get(null);
        assertNotNull(stored, "mapRegistry should not be null after replacement");
        assertTrue(stored.isEmpty(), "mapRegistry should be empty for an empty input list");
        // Verify the list is unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> stored.add(new AbstractMap.SimpleEntry<>(HashMap.class, i -> new HashMap<>())), "The registry list must be unmodifiable");
    }

    /**
     * Ensure that the registry preserves the order of entries and is unmodifiable.
     */
    @Test
    void replaceRegistry_ValidRegistry_OrderAndImmutabilityVerified() throws Exception {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = new ArrayList<>();
        registry.add(new AbstractMap.SimpleEntry<>(HashMap.class, i -> new HashMap<>(i)));
        registry.add(new AbstractMap.SimpleEntry<>(TreeMap.class, i -> new TreeMap<>()));
        assertDoesNotThrow(() -> CaseInsensitiveMap.replaceRegistry(registry));
        // Reflectively read the stored registry
        Field f = CaseInsensitiveMap.class.getDeclaredField("mapRegistry");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> stored = (List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>>) f.get(null);
        assertEquals(2, stored.size(), "Stored registry should contain exactly two entries");
        assertSame(registry.get(0).getKey(), stored.get(0).getKey(), "First entry's key should match the supplied order");
        assertSame(registry.get(1).getKey(), stored.get(1).getKey(), "Second entry's key should match the supplied order");
        // Verify immutability
        assertThrows(UnsupportedOperationException.class, () -> stored.remove(0), "The stored registry list must be unmodifiable");
    }

    /**
     * The {@code validateMappings} method enforces a specific ordering:
     * a generic {@code Map} entry must appear *after* more specific map types
     * such as {@code HashMap}. Supplying the wrong order should raise an
     * {@code IllegalArgumentException}.
     */
    @Test
    void replaceRegistry_InvalidMappingOrder_ThrowsIllegalArgumentException() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> badOrder = new ArrayList<>();
        badOrder.add(new AbstractMap.SimpleEntry<>(Map.class, i -> new HashMap<>()));
        badOrder.add(new AbstractMap.SimpleEntry<>(HashMap.class, i -> new HashMap<>()));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> CaseInsensitiveMap.replaceRegistry(badOrder));
        assertTrue(ex.getMessage().contains("Invalid mapping order"), "Exception message should indicate an invalid mapping order");
    }

    /**
     * A mapping function that returns {@code null} should be rejected by
     * {@code validateMappings}, resulting in an {@code IllegalArgumentException}.
     */
    @Test
    void replaceRegistry_FunctionReturnsNull_ThrowsIllegalArgumentException() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        // Function deliberately returns null
        Function<Integer, Map<?, ?>> nullReturning = i -> null;
        list.add(new AbstractMap.SimpleEntry<>(HashMap.class, nullReturning));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> CaseInsensitiveMap.replaceRegistry(list));
        assertTrue(ex.getMessage().contains("Mapping function for class java.util.HashMap returned null"), "Exception should mention that the mapping function returned null");
    }

    /**
     * If a mapping function throws an exception, that exception should propagate
     * out of {@code replaceRegistry}.
     */
    @Test
    void replaceRegistry_FunctionThrowsException_PropagatesRuntimeException() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list = new ArrayList<>();
        Function<Integer, Map<?, ?>> throwsException = i -> {
            throw new RuntimeException("boom");
        };
        list.add(new AbstractMap.SimpleEntry<>(TreeMap.class, throwsException));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> CaseInsensitiveMap.replaceRegistry(list));
        assertEquals("boom", ex.getMessage(), "The original exception message should be propagated");
    }

//     @Override
//     public int size() {
//         return backingMap.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return backingMap.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object k) {
//         return backingMap.containsKey(k);
//     }

//     @Override
//     public boolean containsValue(Object v) {
//         return backingMap.containsValue(v);
//     }

//     @Override
//     public V get(Object k) {
//         return backingMap.get(k);
//     }

//     @Override
//     public V put(K k, V v) {
//         return backingMap.put(k, v);
//     }

//     @Override
//     public V remove(Object k) {
//         return backingMap.remove(k);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         backingMap.putAll(m);
//     }

//     @Override
//     public void clear() {
//         backingMap.clear();
//     }

//     @Override
//     public java.util.Set<K> keySet() {
//         return backingMap.keySet();
//     }

//     @Override
//     public java.util.Collection<V> values() {
//         return backingMap.values();
//     }

//     @Override
//     public java.util.Set<Map.Entry<K, V>> entrySet() {
//         return backingMap.entrySet();
//     }
}