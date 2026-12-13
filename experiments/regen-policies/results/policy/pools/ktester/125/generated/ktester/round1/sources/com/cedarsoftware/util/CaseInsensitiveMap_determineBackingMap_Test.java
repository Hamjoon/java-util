import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.function.Function;
import static org.junit.jupiter.api.Assertions.*;

// @ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_determineBackingMap_Test {

    /**
     * Hold the original registry so we can restore it after the whole suite runs.
     */
    private static List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> originalRegistry;

    class MyHashMap<K, V> extends HashMap<K, V> {
    }

    /**
     * Simple subclass that makes the protected method visible for testing.
     */
//     private static class TestableCaseInsensitiveMap<K, V> extends CaseInsensitiveMap<K, V> {

//         Map<K, V> exposeDetermineBackingMap(Map<K, V> source) {
//             return determineBackingMap(source);
//         }
    }

//     class MyHashMap<K, V> extends HashMap<K, V> {
    }

    // This class is not used directly in the tests but kept for completeness.
    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Grab the current (possibly null) registry via reflection.
//         Field f = CaseInsensitiveMap.class.getDeclaredField("mapRegistry");
        f.setAccessible(true);
        // noinspection unchecked
        originalRegistry = (List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>>) (f.get(null));
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure each test starts with a clean registry.
//         CaseInsensitiveMap.replaceRegistry(new ArrayList<>());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original registry (or null) so other tests are not affected.
//         CaseInsensitiveMap.replaceRegistry(originalRegistry);
    }

    @Test
    void determineBackingMap_throwsOnIdentityHashMap() {
        Map<String, String> source = new IdentityHashMap<>();
        source.put("Key", "Value");
        TestableCaseInsensitiveMap<String, String> map = new TestableCaseInsensitiveMap<>();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> map.exposeDetermineBackingMap(source));
        assertTrue(ex.getMessage().contains("IdentityHashMap"));
    }

//     @Test
//     void determineBackingMap_usesRegisteredTreeMapFactory() {
//         // Build a registry that knows how to handle TreeMap.
//         List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = new ArrayList<>();
//         registry.add(new AbstractMap.SimpleEntry<>(TreeMap.class, (Integer size) -> new TreeMap<>()));
//         CaseInsensitiveMap.replaceRegistry(registry);
//         Map<String, String> source = new TreeMap<>();
//         source.put("b", "2");
//         source.put("a", "1");
//         TestableCaseInsensitiveMap<String, String> map = new TestableCaseInsensitiveMap<>();
//         Map<String, String> backing = map.exposeDetermineBackingMap(source);
//         assertTrue(backing instanceof TreeMap, "Backing map should be a TreeMap");
//         assertEquals(source, backing, "Backing map must contain the same entries as the source");
//     }

//     @Test
//     void determineBackingMap_fallsBackToLinkedHashMapWhenNoMatch() {
//         // Empty registry – nothing matches the source type.
//         CaseInsensitiveMap.replaceRegistry(new ArrayList<>());
//         Map<String, String> source = new HashMap<>();
//         source.put("x", "X");
//         source.put("y", "Y");
//         TestableCaseInsensitiveMap<String, String> map = new TestableCaseInsensitiveMap<>();
//         Map<String, String> backing = map.exposeDetermineBackingMap(source);
//         assertTrue(backing instanceof LinkedHashMap, "Default backing map should be LinkedHashMap");
//         assertEquals(source, backing, "Backing map must contain the same entries as the source");
//         // Verify order preservation – LinkedHashMap preserves insertion order.
//         Iterator<String> it = backing.keySet().iterator();
//         assertEquals("x", it.next());
//         assertEquals("y", it.next());
//     }

//     @Test
//     void determineBackingMap_registryMatchesHashMap() {
//         // Registry contains an entry for HashMap.
//         List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = List.of(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>(size)));
//         CaseInsensitiveMap.replaceRegistry(registry);
//         Map<String, Integer> src = new HashMap<>();
//         src.put("One", 1);
//         src.put("Two", 2);
//         TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
//         Map<String, Integer> backing = map.exposeDetermineBackingMap(src);
//         assertTrue(backing instanceof HashMap, "Backing map should be a HashMap");
//         assertEquals(src, backing, "Backing map must contain the same entries as the source");
//         assertEquals(2, backing.size());
//     }

//     @Test
//     void determineBackingMap_registryMatchesConcurrentHashMap() {
//         // Registry contains an entry for ConcurrentHashMap.
//         List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = List.of(new AbstractMap.SimpleEntry<>(ConcurrentHashMap.class, size -> new ConcurrentHashMap<>(size)));
//         CaseInsensitiveMap.replaceRegistry(registry);
//         Map<String, Integer> src = new ConcurrentHashMap<>();
//         src.put("A", 10);
//         TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
//         Map<String, Integer> backing = map.exposeDetermineBackingMap(src);
//         assertTrue(backing instanceof ConcurrentHashMap, "Backing map should be a ConcurrentHashMap");
//         assertEquals(src, backing, "Backing map must contain the same entries as the source");
//     }

//     @Test
//     void determineBackingMap_defaultToLinkedHashMapWhenNoMatchInRegistry() {
//         // Registry only knows about HashMap, source is a TreeMap → no match.
//         List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = List.of(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>(size)));
//         CaseInsensitiveMap.replaceRegistry(registry);
//         Map<String, Integer> src = new TreeMap<>();
//         src.put("x", 5);
//         src.put("y", 6);
//         TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
//         Map<String, Integer> backing = map.exposeDetermineBackingMap(src);
//         assertTrue(backing instanceof LinkedHashMap, "Should fall back to LinkedHashMap");
//         assertEquals(src, backing, "Entries must be copied correctly");
//         // LinkedHashMap preserves insertion order (TreeMap's iterator is sorted, but we inserted in order)
//         Iterator<String> it = backing.keySet().iterator();
//         assertEquals("x", it.next());
//         assertEquals("y", it.next());
//     }

//     @Test
//     void determineBackingMap_emptySourceMapReturnsEmptyLinkedHashMap() {
//         // Empty source map, empty registry → default LinkedHashMap of size 0.
//         CaseInsensitiveMap.replaceRegistry(new ArrayList<>());
//         Map<String, Integer> src = new HashMap<>();
//         TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
//         Map<String, Integer> backing = map.exposeDetermineBackingMap(src);
//         assertTrue(backing instanceof LinkedHashMap, "Empty source should still produce a LinkedHashMap");
//         assertTrue(backing.isEmpty(), "Backing map must be empty");
//         assertEquals(0, backing.size());
//     }

//     @Test
//     void determineBackingMap_nullSourceThrowsNPE() {
//         // The method dereferences source.size(), so a null source must NPE.
//         CaseInsensitiveMap.replaceRegistry(List.of(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>(size))));
//         TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
//         assertThrows(NullPointerException.class, () -> map.exposeDetermineBackingMap(null));
//     }

//     @Test
//     void determineBackingMap_interfaceRegistryEntryMatchesMap() {
//         // Registry entry for the Map interface; TreeMap implements Map.
//         List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = List.of(new AbstractMap.SimpleEntry<>(Map.class, size -> new HashMap<>(size)));
//         CaseInsensitiveMap.replaceRegistry(registry);
//         Map<String, Integer> src = new TreeMap<>();
//         src.put("a", 1);
//         src.put("b", 2);
//         TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
//         Map<String, Integer> backing = map.exposeDetermineBackingMap(src);
//         assertTrue(backing instanceof HashMap, "Registry entry for Map.class should produce a HashMap");
//         assertEquals(src, backing, "All entries must be copied");
//     }

//     @Test
//     void determineBackingMap_registryOrderFirstMatchWins() {
//         // Two entries: Map.class first (produces LinkedHashMap), HashMap.class second (produces TreeMap)
//         List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = List.of(new AbstractMap.SimpleEntry<>(Map.class, size -> new LinkedHashMap<>(size)), new AbstractMap.SimpleEntry<>(HashMap.class, size -> new TreeMap<>()));
//         CaseInsensitiveMap.replaceRegistry(registry);
//         Map<String, Integer> src = new HashMap<>();
//         src.put("x", 10);
//         TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
//         Map<String, Integer> backing = map.exposeDetermineBackingMap(src);
//         assertTrue(backing instanceof LinkedHashMap, "First matching entry (Map.class) should win");
//         assertEquals(src, backing);
//     }

//     @Test
//     void determineBackingMap_subclassMapMatchesSuperclassEntry() {
//         // Define a simple subclass of HashMap inside the test.
//         class MyHashMap<K, V> extends HashMap<K, V> {
//         }
//         List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = List.of(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>(size)));
//         CaseInsensitiveMap.replaceRegistry(registry);
//         Map<String, Integer> src = new MyHashMap<>();
//         src.put("k", 42);
//         TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
//         Map<String, Integer> backing = map.exposeDetermineBackingMap(src);
//         assertTrue(backing instanceof HashMap, "Superclass entry should match subclass source");
//         assertEquals(src, backing);
//     }

//     @Test
//     void determineBackingMap_concurrentSkipListMapMatchesConcurrentNavigableMap() {
//         // Registry entry for the ConcurrentNavigableMap interface.
//         List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = List.of(new AbstractMap.SimpleEntry<>(ConcurrentNavigableMap.class, size -> new ConcurrentSkipListMap<>()));
//         CaseInsensitiveMap.replaceRegistry(registry);
//         Map<String, Integer> src = new ConcurrentSkipListMap<>();
//         src.put("c", 3);
//         src.put("d", 4);
//         TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
//         Map<String, Integer> backing = map.exposeDetermineBackingMap(src);
//         assertTrue(backing instanceof ConcurrentSkipListMap, "Should create a ConcurrentSkipListMap");
//         assertEquals(src, backing);
//     }

//     @Test
//     void determineBackingMap_handlesNullKeysAndValues() {
//         // HashMap permits null keys/values; registry entry for HashMap.
//         List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> registry = List.of(new AbstractMap.SimpleEntry<>(HashMap.class, size -> new HashMap<>(size)));
//         CaseInsensitiveMap.replaceRegistry(registry);
//         Map<String, Integer> src = new HashMap<>();
//         src.put(null, 0);
//         src.put("n", null);
//         TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
//         Map<String, Integer> backing = map.exposeDetermineBackingMap(src);
//         assertTrue(backing instanceof HashMap, "Backing map should be a HashMap");
//         assertEquals(2, backing.size());
//         assertTrue(backing.containsKey(null));
//         assertTrue(backing.containsKey("n"));
//         assertEquals(0, backing.get(null));
//         assertNull(backing.get("n"));
//     }
}