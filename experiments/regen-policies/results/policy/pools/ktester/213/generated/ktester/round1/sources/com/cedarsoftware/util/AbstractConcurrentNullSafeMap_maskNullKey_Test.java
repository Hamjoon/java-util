import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class AbstractConcurrentNullSafeMap_maskNullKey_Test {

//     private TestMap map;

    class CustomPojo {

        final String name = "instance";
    }

    /**
     * Simple POJO used for identity‑equality tests.
     */
//     class CustomPojo {

        final String name = "instance";
    }

    /**
     * Simple concrete implementation used only for testing the protected methods.
     */
//     private static class TestMap extends AbstractConcurrentNullSafeMap<Object, Object> {

        TestMap(ConcurrentMap<Object, Object> backing) {
            super(backing);
        }
    }

//     class CustomPojo {

        final String name = "instance";
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a fresh ConcurrentHashMap for each test to avoid cross‑test contamination.
        ConcurrentMap<Object, Object> backing = new ConcurrentHashMap<>();
        map = new TestMap(backing);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure the reference is cleared between tests.
        map = null;
    }

    /**
     * Supplies the test data for {@link #maskNullKey_VariousInputs_ShouldBehaveAsExpected}.
     *
     * The data mirrors the JSON cases:
     * <ul>
     *   <li>null → {@code NullSentinel.NULL_KEY}</li>
     *   <li>String "testKey" → same String instance</li>
     *   <li>Integer 123 → equal value</li>
     *   <li>new Object() → same object reference</li>
     *   <li>Boolean.TRUE → equal value (Boolean is immutable, identity not required)</li>
     *   <li>Long 1234567890123L → equal value</li>
     *   <li>int[] {1,2,3} → same array reference</li>
     *   <li>NullSentinel.NULL_KEY → same sentinel (no double‑masking)</li>
     *   <li>custom POJO → same object reference</li>
     * </ul>
     *
     * @return a stream of arguments for the parameterized test
     */
//     private static Stream<Arguments> maskNullKeyProvider() {
//         // Custom object used for identity‑equality tests
//         Object customObject = new Object();
//         // Simple POJO for the “custom object (represented as JSON object)” case
//         class CustomPojo {
// 
//             final String name = "instance";
//         }
//         CustomPojo pojo = new CustomPojo();
//         // Array instance
//         int[] intArray = new int[] { 1, 2, 3 };
//         return Stream.of(Arguments.of(null, NullSentinel.NULL_KEY, true, "null key should be masked with NULL_KEY sentinel"), Arguments.of("testKey", "testKey", true, "non‑null String should be returned unchanged (same reference)"), Arguments.of(123, 123, false, "non‑null Integer should be returned unchanged (value equality)"), Arguments.of(customObject, customObject, true, "non‑null custom Object should be returned unchanged (same reference)"), Arguments.of(Boolean.TRUE, Boolean.TRUE, false, "non‑null Boolean should be returned unchanged (value equality)"), Arguments.of(1234567890123L, 1234567890123L, false, "non‑null Long should be returned unchanged (value equality)"), Arguments.of(intArray, intArray, true, "non‑null int[] array should be returned unchanged (same reference)"), Arguments.of(NullSentinel.NULL_KEY, NullSentinel.NULL_KEY, true, "sentinel NULL_KEY passed in should be returned unchanged (no double‑masking)"), Arguments.of(pojo, pojo, true, "custom POJO should be returned unchanged (same reference)"));
//     }

//     @Test
//     void maskNullKey_ShouldReturnNullKeySentinel_WhenKeyIsNull() {
//         // GIVEN
//         Object key = null;
//         // WHEN
//         Object masked = map.maskNullKey(key);
//         // THEN
//         assertSame(NullSentinel.NULL_KEY, masked, "maskNullKey should return the NULL_KEY sentinel for a null key");
//     }

    @Test
    void maskNullKey_ShouldReturnSameObject_WhenKeyIsNonNull() {
        // GIVEN
        Object key = "nonNullKey";
        // WHEN
        Object masked = map.maskNullKey(key);
        // THEN
        assertSame(key, masked, "maskNullKey should return the original key object when it is not null");
    }

    /**
     * Parameterized test that verifies {@code maskNullKey} behaviour for a variety of key
     * types and values, based on the JSON test cases supplied in the task description.
     *
     * @param key
     * 		the key supplied to {@code maskNullKey}
     * @param expected
     * 		the expected result (either a sentinel, the original key, or a value)
     * @param sameRef
     * 		when {@code true} the test asserts that the returned object is
     * 		the exact same instance as {@code key} (identity equality)
     * @param description
     * 		a short description used as the display name of the test case
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("maskNullKeyProvider")
    void maskNullKey_VariousInputs_ShouldBehaveAsExpected(Object key, Object expected, boolean sameRef, String description) {
        // WHEN
        Object masked = map.maskNullKey(key);
        // THEN
        if (sameRef) {
            // Identity equality is required (e.g., sentinel, custom objects, arrays)
            assertSame(key, masked, () -> "Expected the same reference for key: " + description);
        } else {
            // For value‑based expectations we compare using equals()
            assertEquals(expected, masked, () -> "Unexpected masked value for key: " + description);
        }
    }
}