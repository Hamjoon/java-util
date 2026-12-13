import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;
import java.util.stream.Stream;
import static com.cedarsoftware.util.CompactMap.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class CompactMap_getOrdering_Test {

    /**
     * Simple subclass that overrides {@code getOrdering()} and makes it visible for testing.
     */
//     private static class OverriddenCompactMap extends CompactMap<String, Integer> {

//         @Override
//         protected String getOrdering() {
//             return SORTED;
//         }

        String exposeOrdering() {
            return getOrdering();
        }
    }

    /**
     * Simple subclass that makes {@code getOrdering()} visible for testing.
     */
//     private static class ExposedCompactMap<K, V> extends CompactMap<K, V> {

        /**
         * Returns the ordering string used internally by {@link CompactMap}.
         */
//         String exposeOrdering() {
//             return getOrdering();
//         }
    }

    /**
     * Supplies the different state‑changing actions for the parameterised test.
     */
//     private static Stream<Arguments> provideStateVariations() {
//         return Stream.of(Arguments.of("Default newly constructed CompactMap instance", (Consumer<ExposedCompactMap<String, Integer>>) map -> {
//         }), Arguments.of("After inserting a key/value pair", (Consumer<ExposedCompactMap<String, Integer>>) map -> map.put("key", 1)), Arguments.of("After calling clear() on a populated CompactMap", (Consumer<ExposedCompactMap<String, Integer>>) map -> {
//             map.put("k", 1);
//             map.clear();
//         }), Arguments.of("Configuration map with ORDERING='sorted' applied via withConfig()", (Consumer<ExposedCompactMap<String, Integer>>) map -> {
//             Map<String, Object> cfg = new HashMap<>();
//             cfg.put(ORDERING, SORTED);
//             map.withConfig(cfg);
//         }), Arguments.of("After removing a key from the map", (Consumer<ExposedCompactMap<String, Integer>>) map -> {
//             map.put("a", 10);
//             map.remove("a");
//         }), Arguments.of("Internal map implementation switched to TreeMap via reflection", (Consumer<ExposedCompactMap<String, Integer>>) map -> {
//             try {
//                 Field valField = CompactMap.class.getDeclaredField("val");
//                 valField.setAccessible(true);
//                 valField.set(map, new TreeMap<String, Integer>());
//             } catch (Exception e) {
//                 throw new RuntimeException(e);
//             }
//         }));
//     }

    /**
     * Verifies that the default implementation of {@code getOrdering()} returns the
     * constant {@link CompactMap#UNORDERED}.
     */
    @Test
    void defaultOrderingIsUnordered() {
        ExposedCompactMap<String, Integer> map = new ExposedCompactMap<>();
        assertEquals(UNORDERED, map.exposeOrdering(), "CompactMap should report UNORDERED ordering by default");
    }

    /**
     * Demonstrates that a subclass can override {@code getOrdering()} and that the
     * overridden value is returned via the exposing method.
     */
    @Test
    void overriddenOrderingIsReturned() {
        OverriddenCompactMap map = new OverriddenCompactMap();
        assertEquals(SORTED, map.exposeOrdering(), "Overridden getOrdering() should return the custom ordering");
    }

    /**
     * Parameterised test that exercises a number of state variations.
     * In every case the ordering must remain {@code UNORDERED}.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideStateVariations")
    void orderingRemainsUnordered(String description, Consumer<ExposedCompactMap<String, Integer>> mutator) throws Exception {
        ExposedCompactMap<String, Integer> map = new ExposedCompactMap<>();
        // Apply the state‑changing lambda (if any)
        mutator.accept(map);
        // Verify ordering is still UNORDERED
        assertEquals(UNORDERED, map.exposeOrdering(), () -> "Ordering should stay UNORDERED after: " + description);
    }

    /**
     * Verifies that even when the static {@code newMap(options)} factory method
     * receives an {@code ORDERING='reverse'} option, the resulting map still
     * reports {@code UNORDERED}.
     */
//     @Test
//     void newMapWithReverseOrderingStillUnordered() throws Exception {
//         Map<String, Object> options = new HashMap<>();
//         // request reverse ordering
//         options.put(ORDERING, REVERSE);
//         // The factory method is package‑private but the test class lives in the same package,
//         // therefore we can call it directly.
//         CompactMap<String, Integer> map = CompactMap.newMap(options);
//         // Use reflection to call the protected getOrdering()
//         Method getOrdering = CompactMap.class.getDeclaredMethod("getOrdering");
//         getOrdering.setAccessible(true);
//         String ordering = (String) getOrdering.invoke(map);
//         assertEquals(UNORDERED, ordering, "CompactMap created via newMap(options) must ignore the ORDERING option and return UNORDERED");
//     }

    /**
     * Verifies that a map built with the {@code Builder} API and a custom ordering
     * (e.g. {@code sortedOrder()}) still reports {@code UNORDERED}.
     *
     * <p>The Builder class is not part of the public API surface we compile against,
     * therefore we interact with it via reflection.</p>
     */
//     @Test
//     void builderWithCustomOrderingStillUnordered() throws Exception {
//         // Obtain the builder instance (raw type)
//         Object builder = CompactMap.builder();
//         // Invoke sortedOrder()
//         Method sortedOrderMethod = builder.getClass().getMethod("sortedOrder");
//         sortedOrderMethod.invoke(builder);
//         // Build the map
//         Method buildMethod = builder.getClass().getMethod("build");
//         @SuppressWarnings("unchecked")
//         CompactMap<String, Integer> map = (CompactMap<String, Integer>) buildMethod.invoke(builder);
//         // Access the protected getOrdering()
//         Method getOrdering = CompactMap.class.getDeclaredMethod("getOrdering");
//         getOrdering.setAccessible(true);
//         String ordering = (String) getOrdering.invoke(map);
//         assertEquals(UNORDERED, ordering, "CompactMap built via Builder with a custom ordering must still return UNORDERED");
//     }
}