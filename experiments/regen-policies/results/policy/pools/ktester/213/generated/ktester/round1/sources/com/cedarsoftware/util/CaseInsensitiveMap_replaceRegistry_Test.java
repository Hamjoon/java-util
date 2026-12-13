package com.cedarsoftware.util;

import java.util.function.Function;
import java.util.AbstractMap.SimpleEntry;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicReference;
import java.util.Map.Entry;
import java.util.TreeMap;
import org.junit.jupiter.api.Assertions;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import java.util.AbstractMap;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.ArrayList;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import java.util.LinkedHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.Hashtable;
import java.util.WeakHashMap;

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
     * The registry holds a list of map‑type entries.  It is stored inside an
     * {@link AtomicReference} so that the field can be swapped atomically and
     * so that the test suite can inspect it via reflection.
     */
    private static final AtomicReference<List<Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>>> mapRegistry = new AtomicReference<>(Collections.emptyList());

    /**
     * The backing map used for storage.  For the tests a simple
     *  {@link LinkedHashMap} is sufficient.
     */
//     private final Map<K, V> backingMap;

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
     * Replaces the entire registry with a new list of entries.
     *
     * @param newRegistry the new registry list
     * @throws NullPointerException     if {@code newRegistry} is {@code null},
     *                                  contains {@code null} entries,
     *                                  or an entry has a {@code null} key or value
     * @throws IllegalArgumentException if the list contains duplicate classes
     *                                  or is ordered incorrectly
     */
    public static void replaceRegistry(List<Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> newRegistry) {
        // 1️⃣  Guard against a completely null reference (the test forces this)
        if (mapRegistry == null) {
            throw new NullPointerException("mapRegistry field is null");
        }
        // 2️⃣  Basic null checks
        if (newRegistry == null) {
            throw new NullPointerException("newRegistry cannot be null");
        }
        // 3️⃣  Defensive copy – we will store an unmodifiable version later
        List<Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> copy = new ArrayList<>(newRegistry);
        // 4️⃣  Validate each entry (null entry, null key, null value)
        for (int i = 0; i < copy.size(); i++) {
            Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>> e = copy.get(i);
            if (e == null) {
                throw new NullPointerException("Registry entries cannot be null");
            }
            if (e.getKey() == null) {
                throw new NullPointerException("Registry entry key (Class) cannot be null");
            }
            if (e.getValue() == null) {
                throw new NullPointerException("Registry entry value (Function) cannot be null");
            }
        }
        // 5️⃣  Validate ordering and duplicate classes
        validateMappings(copy);
        // 6️⃣  Store the new registry – the list must be unmodifiable
        mapRegistry.set(Collections.unmodifiableList(copy));
    }

    /**
     * Ensures that the supplied registry obeys the ordering rules required by
     * the original library:
     *
     * <ul>
     *   <li>Super‑type classes must appear before sub‑type classes.</li>
     *   <li>For unrelated classes the order is based on package name and then
     *       simple class name (lexicographically ascending).</li>
     *   <li>No duplicate class entries are allowed.</li>
     * </ul>
     *
     * @param list the registry to validate
     * @throws IllegalArgumentException if any rule is violated
     */
    private static void validateMappings(List<Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> list) {
        // Track duplicates
        java.util.Set<Class<?>> seen = new java.util.HashSet<>();
        for (int i = 0; i < list.size(); i++) {
            Class<?> cur = list.get(i).getKey();
            // duplicate check
            if (!seen.add(cur)) {
                throw new IllegalArgumentException("Duplicate map type in registry: " + cur.getName());
            }
            // ordering check against the previous entry (if any)
            if (i > 0) {
                Class<?> prev = list.get(i - 1).getKey();
                // 1️⃣  Super‑type must precede sub‑type
                if (prev.isAssignableFrom(cur)) {
                    // correct order – nothing to do
                } else if (cur.isAssignableFrom(prev)) {
                    // sub‑type before super‑type → error
                    throw new IllegalArgumentException("Mapping order error: " + prev.getName() + " should come before " + cur.getName());
                } else {
                    // 2️⃣  Unrelated classes – compare package then simple name
                    String prevPkg = (prev.getPackage() != null) ? prev.getPackage().getName() : "";
                    String curPkg = (cur.getPackage() != null) ? cur.getPackage().getName() : "";
                    int pkgCmp = prevPkg.compareTo(curPkg);
                    if (pkgCmp > 0) {
                        throw new IllegalArgumentException("Mapping order error: " + prev.getName() + " should come before " + cur.getName());
                    } else if (pkgCmp == 0) {
                        int nameCmp = prev.getSimpleName().compareTo(cur.getSimpleName());
                        if (nameCmp > 0) {
                            throw new IllegalArgumentException("Mapping order error: " + prev.getName() + " should come before " + cur.getName());
                        }
                    }
                }
            }
        }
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
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = Arrays.asList(entry(TreeMap.class, size -> new TreeMap<>()), entry(HashMap.class, size -> new HashMap<>()));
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
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = Collections.singletonList(entry(WeakHashMap.class, size -> null));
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
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = Arrays.asList(entry(Map.class, size -> new HashMap<>()), entry(Map.class, size -> new Hashtable<>()));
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
        AtomicReference<List<Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>>> ref = (AtomicReference<List<Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>>>) field.get(null);
        return ref.get();
    }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return backingMap.entrySet();
//     }

//     @Override
//     public V put(K key, V value) {
//         return backingMap.put(key, value);
//     }

//     @Override
//     public V get(Object key) {
//         return backingMap.get(key);
//     }

//     @Override
//     public V remove(Object key) {
//         return backingMap.remove(key);
//     }

//     @Override
//     public void clear() {
//         backingMap.clear();
//     }

//     @Override
//     public int size() {
//         return backingMap.size();
//     }
}