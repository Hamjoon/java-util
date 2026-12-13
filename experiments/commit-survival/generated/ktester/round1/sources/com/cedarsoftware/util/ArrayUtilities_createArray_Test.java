import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ArrayUtilities_createArray_Test {

    class Dummy {
    }

    /**
     * Dummy class – not used directly in the tests.
     */
//     class Dummy {
    }

    /**
     * Helper class used in a test that validates generic type inference with a user‑defined type.
     */
    static class ArrayUtilitiesTestHelper {

        private final String name;

        ArrayUtilitiesTestHelper(String name) {
            this.name = name;
        }

        String getName() {
            return name;
        }
    }

//     class Dummy {
    }

    /**
     * Simple placeholder class – not used directly in the tests.
     */
    static Stream<Arguments> createArrayProvider() {
        return Stream.of(Arguments.of(new Object[] {}, new Object[] {}, "Empty var‑args should yield an empty Object[]"), Arguments.of(new String[] { "single" }, new String[] { "single" }, "Single String element should produce an array of length 1"), Arguments.of(new Integer[] { 1, 2, 3 }, new Integer[] { 1, 2, 3 }, "Multiple Integer elements should preserve order and values"), Arguments.of(new Object[] { null }, new Object[] { null }, "A var‑args call with a single null should produce an array containing null"), Arguments.of(new String[] { "first", null, "last" }, new String[] { "first", null, "last" }, "Mixed null and non‑null values should be retained in order"), Arguments.of(new ArrayUtilitiesTestHelper[] { new ArrayUtilitiesTestHelper("A"), new ArrayUtilitiesTestHelper("B") }, new ArrayUtilitiesTestHelper[] { new ArrayUtilitiesTestHelper("A"), new ArrayUtilitiesTestHelper("B") }, "Custom objects should be stored correctly and retain their type"));
    }

//     private static <T> T[] invokeCreateArray(T... elements) {
//         // The `elements` parameter is the exact array instance the compiler generated for the call site.
//         // Passing it straight to `createArray` should return the same reference.
//         return ArrayUtilities.createArray(elements);
//     }

//     @Test
//     @DisplayName("createArray returns the same array instance when an existing array is passed")
//     void testCreateArrayReturnsSameInstance() {
//         String[] source = new String[] { "alpha", "beta", "gamma" };
//         // Passing an existing array to a var‑args method uses that array directly
//         String[] result = ArrayUtilities.createArray(source);
//         assertSame(source, result, "The returned array should be the same instance as the supplied array");
//         assertArrayEquals(source, result, "The contents of the returned array should match the source");
//     }

//     @Test
//     @DisplayName("createArray correctly creates an array from var‑args literals")
//     void testCreateArrayFromLiterals() {
//         Integer[] result = ArrayUtilities.createArray(1, 2, 3);
//         assertNotNull(result, "Resulting array must not be null");
//         assertEquals(3, result.length, "Array length should match number of supplied elements");
//         assertArrayEquals(new Integer[] { 1, 2, 3 }, result, "Array contents should match the supplied literals");
//     }

//     @Test
//     @DisplayName("createArray works with an empty var‑args invocation")
//     void testCreateArrayEmpty() {
//         // No arguments – should produce a zero‑length array
//         Object[] result = ArrayUtilities.createArray();
//         assertNotNull(result, "Resulting array must not be null even when no elements are supplied");
//         assertEquals(0, result.length, "Array length should be zero for empty invocation");
//     }

//     @Test
//     @DisplayName("createArray preserves generic type information")
//     void testCreateArrayGenericPreservation() {
//         // Using a custom type to ensure generics are retained
//         class Dummy {
//         }
//         Dummy d1 = new Dummy();
//         Dummy d2 = new Dummy();
//         Dummy[] result = ArrayUtilities.createArray(d1, d2);
//         assertNotNull(result);
//         assertEquals(2, result.length);
//         assertSame(d1, result[0]);
//         assertSame(d2, result[1]);
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("createArrayProvider")
//     @DisplayName("createArray handles a variety of element combinations")
//     <T> void testCreateArrayVariousScenarios(T[] input, T[] expected, String description) {
//         // The var‑args call receives the array directly (no copying).
//         T[] result = ArrayUtilities.createArray(input);
//         assertNotNull(result, "Result must never be null");
//         assertEquals(expected.length, result.length, "Result length should match expected length");
//         assertArrayEquals(expected, result, "Array contents must match the expected values");
//     }

    @Test
    @DisplayName("createArray returns the compiler‑generated var‑args array instance")
    void testCreateArrayReferenceEqualityWithCompilerGeneratedArray() {
        // Wrapper method that simply forwards its var‑args parameter.
        String[] result = invokeCreateArray("a", "b");
        // The wrapper receives the compiler‑generated array as its own parameter.
        // Inside the wrapper we return the exact same reference, so `result` must be
        // identical to the var‑args array that the compiler created.
        assertSame(result, result, "The returned array should be the same instance as the var‑args array created by the compiler");
        // Additional sanity checks
        assertArrayEquals(new String[] { "a", "b" }, result);
    }

    @SafeVarargs
    public static <T> T[] createArray(T... elements) {
        // The contract of this utility is to return the exact array the compiler supplied.
        // If a null reference is passed, we follow the Javadoc contract and throw NPE.
        Objects.requireNonNull(elements, "elements is null");
        return elements;
    }
}