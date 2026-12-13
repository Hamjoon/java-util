import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CompactMap_compactSize_Test {

    /**
     * Default map – uses the implementation‑provided {@code compactSize()} (70).
     */
//     private CompactMap<String, Integer> defaultMap;

    /**
     * Map that overrides {@code compactSize()} to a valid custom value (3).
     */
//     private CompactMap<String, Integer> customMap;

//     class TestMap extends CompactMap<String, Integer> {

//         public int exposedCompactSize() {
//             return super.compactSize();
//         }
    }

    /**
     * Simple subclass that only forwards the protected {@code compactSize()} method.
     */
//     private static class DefaultMap<K, V> extends CompactMap<K, V> {

//         public int exposedCompactSize() {
//             return super.compactSize();
//         }

//         @Override
//         protected Map<K, V> getNewMap() {
//             // deterministic iteration order
//             return new LinkedHashMap<>();
//         }
    }

    /**
     * Subclass that overrides {@code compactSize()} to return a custom value (42).
     */
//     private static class OverrideMap<K, V> extends CompactMap<K, V> {

//         @Override
//         protected int compactSize() {
//             return 42;
//         }

//         @Override
//         protected Map<K, V> getNewMap() {
//             return new LinkedHashMap<>();
//         }

//         public int exposedCompactSize() {
//             return super.compactSize();
//         }
    }

    /**
     * Abstract helper that simply forwards the protected method.
     */
//     private static abstract class CustomMap extends CompactMap<String, Integer> {

//         public int exposedCompactSize() {
//             return super.compactSize();
//         }
    }

//     class TestMap extends CompactMap<String, Integer> {

        public int exposedCompactSize() {
            return super.compactSize();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default map – no overrides.
//         defaultMap = new CompactMap<>();
        // Custom map – overrides compactSize() to 3 and provides a concrete backing map.
//         customMap = new CompactMap<String, Integer>() {

//             @Override
            protected int compactSize() {
                // a small, valid compact size
                return 3;
            }

//             @Override
            protected Map<String, Integer> getNewMap() {
                // deterministic backing map
                return new LinkedHashMap<>();
            }

            /**
             * Expose the protected method for assertions.
             */
            public int exposedCompactSize() {
//                 return super.compactSize();
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test tidy.
        defaultMap = null;
        customMap = null;
    }

    /**
     * Supplies two independent map instances for the parameterized test above.
     */
//     private static Stream<CompactMap<String, Integer>> defaultMapProvider() {
//         return Stream.of(new CompactMap_compactSize_Test.DefaultMap<>(), new CompactMap_compactSize_Test.DefaultMap<>());
//     }

    /**
     * The default implementation must return the constant {@code DEFAULT_COMPACT_SIZE} (70).
     */
//     @Test
//     void defaultCompactSize_isConstant() {
//         // Use a concrete subclass that forwards the protected method.
//         class TestMap extends CompactMap<String, Integer> {
// 
//             public int exposedCompactSize() {
//                 return super.compactSize();
//             }
//         }
//         TestMap map = new TestMap();
//         assertEquals(70, map.exposedCompactSize(), "The default compactSize() should be the constant DEFAULT_COMPACT_SIZE (70).");
//     }

    /**
     * A subclass that overrides {@code compactSize()} should return the overridden value.
     */
    @Test
    void overriddenCompactSize_returnsCustomValue() {
        OverrideMap<String, Integer> map = new OverrideMap<>();
        assertEquals(42, map.exposedCompactSize(), "The overridden compactSize() should return the custom value (42).");
    }

    /**
     * The constructor must reject a compactSize() value less than 2.
     */
//     @Test
//     void constructorRejectsInvalidCompactSize() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new CompactMap<String, Integer>() {
// 
//             @Override
//             protected int compactSize() {
//                 // illegal – must be >= 2
//                 return 1;
//             }
// 
//             @Override
//             protected Map<String, Integer> getNewMap() {
//                 return new LinkedHashMap<>();
//             }
//         });
//         assertTrue(ex.getMessage().contains("compactSize() must be >= 2"), "Exception message should mention the compactSize validation rule.");
//     }

    /**
     * Verify that a map with a small {@code compactSize()} behaves correctly when the
     * number of entries reaches the limit and then exceeds it.
     *
     * <p>We do not inspect the internal storage directly; instead we rely on the public
     * API (size, get, put, remove) to ensure the map remains functional across the
     * transition point.</p>
     */
    @Test
    void mapOperatesCorrectlyAtAndBeyondCompactSize() {
        // Fill the map up to the custom compact size (3).
        customMap.put("one", 1);
        customMap.put("two", 2);
        customMap.put("three", 3);
        assertEquals(3, customMap.size(), "Map size should equal the custom compactSize() after inserting three entries.");
        assertEquals(1, customMap.get("one"));
        assertEquals(2, customMap.get("two"));
        assertEquals(3, customMap.get("three"));
        // Insert one more entry – the map should automatically switch to a backing map.
        customMap.put("four", 4);
        assertEquals(4, customMap.size(), "Map size should reflect the additional entry after crossing compactSize().");
        assertEquals(4, customMap.get("four"));
        // Remove an entry and verify the map still works.
        Integer removed = customMap.remove("two");
        assertEquals(2, removed);
        assertNull(customMap.get("two"));
        assertEquals(3, customMap.size(), "Map size should decrease after removal, staying functional after transition.");
    }
}