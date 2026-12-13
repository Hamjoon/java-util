package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.Function;
import java.util.AbstractMap.SimpleEntry;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentHashMap;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_replaceRegistry_Test {

    /**
     * A simple function that creates a new {@link HashMap} instance.
     */
    private static final Function<Integer, Map<?, ?>> HASH_MAP_FACTORY = size -> new HashMap<>();

    /**
     * A simple function that creates a new {@link TreeMap} instance.
     */
    private static final Function<Integer, Map<?, ?>> TREE_MAP_FACTORY = size -> new TreeMap<>();

    /**
     * Ensure the registry is in a known state before any test runs.
     * An empty list is a valid registry and clears any previous configuration.
     */
    @BeforeAll
    static void setupBeforeAll() {
        // Reset to an empty (but valid) registry.
        CaseInsensitiveMap.replaceRegistry(Collections.emptyList());
    }

    /**
     * Reset the registry after each test to avoid cross‑test contamination.
     */
    @AfterEach
    void teardownAfterEach() {
        // Restore the empty registry – this is safe for all tests.
        CaseInsensitiveMap.replaceRegistry(Collections.emptyList());
    }

    /**
     * Helper that builds a registry entry.
     */
    private static <K, V> Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>> entry(Class<?> mapClass, Function<Integer, ? extends Map<?, ?>> factory) {
        return new SimpleEntry<>(mapClass, factory);
    }

    /**
     * -------------------------------------------------------------
     *  Positive test – a well‑formed registry is accepted.
     * -------------------------------------------------------------
     */
    @Test
    void replaceRegistryAcceptsValidRegistry() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = new ArrayList<>();
        registry.add(entry(HashMap.class, HASH_MAP_FACTORY));
        registry.add(entry(TreeMap.class, TREE_MAP_FACTORY));
        Assertions.assertDoesNotThrow(() -> CaseInsensitiveMap.replaceRegistry(registry));
    }

    /**
     * -------------------------------------------------------------
     *  Negative test – null list argument.
     * -------------------------------------------------------------
     */
    @Test
    void replaceRegistryRejectsNullList() {
        Assertions.assertThrows(NullPointerException.class, () -> CaseInsensitiveMap.replaceRegistry(null));
    }

    /**
     * -------------------------------------------------------------
     *  Negative test – list contains a null entry.
     * -------------------------------------------------------------
     */
    @Test
    void replaceRegistryRejectsNullEntryInList() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = new ArrayList<>();
        // deliberately null
        registry.add(null);
        NullPointerException ex = Assertions.assertThrows(NullPointerException.class, () -> CaseInsensitiveMap.replaceRegistry(registry));
        Assertions.assertTrue(ex.getMessage().contains("Registry entries cannot be null"));
    }

    /**
     * -------------------------------------------------------------
     *  Negative test – entry with null key (class).
     * -------------------------------------------------------------
     */
    @Test
    void replaceRegistryRejectsEntryWithNullKey() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = new ArrayList<>();
        registry.add(entry(null, HASH_MAP_FACTORY));
        NullPointerException ex = Assertions.assertThrows(NullPointerException.class, () -> CaseInsensitiveMap.replaceRegistry(registry));
        Assertions.assertTrue(ex.getMessage().contains("Registry entry key (Class) cannot be null"));
    }

    /**
     * -------------------------------------------------------------
     *  Negative test – entry with null value (function).
     * -------------------------------------------------------------
     */
    @Test
    void replaceRegistryRejectsEntryWithNullValue() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = new ArrayList<>();
        registry.add(entry(HashMap.class, null));
        NullPointerException ex = Assertions.assertThrows(NullPointerException.class, () -> CaseInsensitiveMap.replaceRegistry(registry));
        Assertions.assertTrue(ex.getMessage().contains("Registry entry value (Function) cannot be null"));
    }

    /**
     * -------------------------------------------------------------
     *  Negative test – duplicate map class types.
     * -------------------------------------------------------------
     */
    @Test
    void replaceRegistryRejectsDuplicateMapClass() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = new ArrayList<>();
        registry.add(entry(HashMap.class, HASH_MAP_FACTORY));
        // duplicate
        registry.add(entry(HashMap.class, HASH_MAP_FACTORY));
        IllegalArgumentException ex = Assertions.assertThrows(IllegalArgumentException.class, () -> CaseInsensitiveMap.replaceRegistry(registry));
        Assertions.assertTrue(ex.getMessage().contains("Duplicate map type in registry"));
    }

    /**
     * -------------------------------------------------------------
     *  Negative test – registry order violates {@code validateMappings}.
     * -------------------------------------------------------------
     */
    @Test
    void replaceRegistryRejectsInvalidMappingOrder() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = Arrays.asList(// TreeMap before HashMap
        entry(TreeMap.class, size -> new TreeMap<>()), entry(HashMap.class, size -> new HashMap<>()));
        Assertions.assertThrows(IllegalArgumentException.class, () -> CaseInsensitiveMap.replaceRegistry(registry));
    }

    /**
     * -------------------------------------------------------------
     *  Positive test – empty registry is accepted and stored.
     * -------------------------------------------------------------
     */
    @Test
    void replaceRegistryAcceptsEmptyRegistry() throws Exception {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> empty = Collections.emptyList();
        Assertions.assertDoesNotThrow(() -> CaseInsensitiveMap.replaceRegistry(empty));
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> internal = getInternalRegistry();
        Assertions.assertTrue(internal.isEmpty(), "Internal registry should be empty");
    }

    /**
     * -------------------------------------------------------------
     *  Positive test – single, well‑formed entry is accepted.
     * -------------------------------------------------------------
     */
    @Test
    void replaceRegistryAcceptsSingleEntryValid() throws Exception {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = Collections.singletonList(entry(LinkedHashMap.class, size -> new LinkedHashMap<>()));
        Assertions.assertDoesNotThrow(() -> CaseInsensitiveMap.replaceRegistry(registry));
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> internal = getInternalRegistry();
        Assertions.assertEquals(1, internal.size());
        Assertions.assertEquals(LinkedHashMap.class, internal.get(0).getKey());
    }

    /**
     * -------------------------------------------------------------
     *  Positive test – complex, correctly ordered registry is accepted.
     * -------------------------------------------------------------
     */
    @Test
    void replaceRegistryAcceptsValidComplexOrdering() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = Arrays.asList(entry(HashMap.class, size -> new HashMap<>()), entry(LinkedHashMap.class, size -> new LinkedHashMap<>()), entry(TreeMap.class, size -> new TreeMap<>()), entry(ConcurrentHashMap.class, size -> new ConcurrentHashMap<>()), entry(ConcurrentSkipListMap.class, size -> new ConcurrentSkipListMap<>()));
        Assertions.assertDoesNotThrow(() -> CaseInsensitiveMap.replaceRegistry(registry));
    }

    /**
     * -------------------------------------------------------------
     *  Positive test – factory that returns {@code null} is allowed.
     * -------------------------------------------------------------
     */
    @Test
    void replaceRegistryAcceptsFunctionReturningNullMap() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = Collections.singletonList(// function returns null
        entry(WeakHashMap.class, size -> null));
        Assertions.assertDoesNotThrow(() -> CaseInsensitiveMap.replaceRegistry(registry));
    }

    /**
     * -------------------------------------------------------------
     *  Positive test – after a successful replace the stored list is
     *  unmodifiable and preserves order.
     * -------------------------------------------------------------
     */
    @Test
    void replaceRegistryStoresUnmodifiableListPreservingOrder() throws Exception {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = Arrays.asList(entry(HashMap.class, HASH_MAP_FACTORY), entry(TreeMap.class, TREE_MAP_FACTORY));
        Assertions.assertDoesNotThrow(() -> CaseInsensitiveMap.replaceRegistry(registry));
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> internal = getInternalRegistry();
        // order must be preserved
        Assertions.assertEquals(2, internal.size());
        Assertions.assertEquals(HashMap.class, internal.get(0).getKey());
        Assertions.assertEquals(TreeMap.class, internal.get(1).getKey());
        // the list must be unmodifiable
        Assertions.assertThrows(UnsupportedOperationException.class, () -> internal.add(entry(ConcurrentHashMap.class, size -> new ConcurrentHashMap<>())));
    }

    /**
     * -------------------------------------------------------------
     *  Negative test – duplicate raw Class keys with different generics.
     * -------------------------------------------------------------
     */
    @Test
    void replaceRegistryRejectsDuplicateClassDifferentGenerics() {
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = Arrays.asList(// Map<String,String>
        // Map<Integer,Integer>
        entry(Map.class, size -> new HashMap<>()), entry(Map.class, size -> new Hashtable<>()));
        IllegalArgumentException ex = Assertions.assertThrows(IllegalArgumentException.class, () -> CaseInsensitiveMap.replaceRegistry(registry));
        Assertions.assertTrue(ex.getMessage().contains("Duplicate map type in registry"));
    }

    /**
     * -------------------------------------------------------------
     *  Negative test – internal AtomicReference is {@code null}.
     *
     *  The test uses reflection to set the private static field {@code mapRegistry}
     *  to {@code null}, invokes {@code replaceRegistry} and expects a
     *  {@link NullPointerException}.  The original reference is restored afterwards.
     * -------------------------------------------------------------
     */
    @Test
    void replaceRegistryThrowsWhenAtomicReferenceIsNull() throws Exception {
        // Obtain the private static field
        Field field = CaseInsensitiveMap.class.getDeclaredField("mapRegistry");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicReference<List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>>> original = (AtomicReference<List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>>>) field.get(null);
        try {
            // Set the field to null to simulate the failure condition
            field.set(null, null);
            // Any non‑null registry now triggers NPE inside replaceRegistry
            List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = Collections.singletonList(entry(HashMap.class, HASH_MAP_FACTORY));
            Assertions.assertThrows(NullPointerException.class, () -> CaseInsensitiveMap.replaceRegistry(registry));
        } finally {
            // Restore the original AtomicReference so that @AfterEach works correctly
            field.set(null, original);
        }
    }

    /**
     * Retrieves the internal {@code mapRegistry} list via reflection.
     *
     * @return the list stored inside the private static {@code mapRegistry}
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> getInternalRegistry() throws Exception {
        Field field = CaseInsensitiveMap.class.getDeclaredField("mapRegistry");
        field.setAccessible(true);
        AtomicReference<List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>>> ref = (AtomicReference<List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>>>) field.get(null);
        return ref.get();
    }
}
