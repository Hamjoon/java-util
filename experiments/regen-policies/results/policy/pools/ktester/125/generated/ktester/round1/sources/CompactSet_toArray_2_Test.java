package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CompactSet_toArray_2_Test {

    /**
     * The CompactSet used in the tests.
     */
    private CompactSet<String> set;

    /**
     * Populate the set with a deterministic ordering (insertion order).
     */
    @BeforeEach
    void setupBeforeEach() {
        // Use the default builder – insertion order is the simplest deterministic order.
        set = CompactSet.<String>builder().insertionOrder().compactSize(// any value >=2 is fine
        4).build();
        // Add three distinct elements; the order of insertion will be preserved.
        set.add("alpha");
        set.add("beta");
        set.add("gamma");
    }

    /**
     * Ensure the set is cleared after each test to avoid cross‑test contamination.
     */
    @AfterEach
    void teardownAfterEach() {
        set.clear();
    }

    /**
     * Verify that when the supplied array is exactly the right size, the same array instance is returned.
     */
    @Test
    void testToArrayExactSizeArray() {
        String[] supplied = new String[3];
        String[] result = set.toArray(supplied);
        // The method should have returned the supplied array.
        assertSame(supplied, result, "Expected the same array instance to be returned when it fits exactly.");
        // The contents must match the insertion order.
        assertArrayEquals(new String[] { "alpha", "beta", "gamma" }, result);
    }

    /**
     * Verify that when the supplied array is larger than needed, the extra slot is set to null.
     */
    @Test
    void testToArrayLargerArray() {
        String[] supplied = new String[5];
        // Fill with a sentinel value to ensure it gets cleared.
        Arrays.fill(supplied, "sentinel");
        String[] result = set.toArray(supplied);
        // The same array instance should be returned.
        assertSame(supplied, result, "Expected the same array instance to be returned when it is larger than needed.");
        // Verify the first three elements are correct and the fourth element is null (per Collection contract).
        assertEquals("alpha", result[0]);
        assertEquals("beta", result[1]);
        assertEquals("gamma", result[2]);
        assertNull(result[3], "The element following the last populated entry must be null.");
        // The last element (index 4) should remain unchanged (sentinel) – the contract does not require clearing it.
        assertEquals("sentinel", result[4]);
    }

    /**
     * Verify that when the supplied array is too small, a new array of the correct runtime type is created.
     */
    @Test
    void testToArraySmallerArray() {
        // deliberately too small
        String[] supplied = new String[1];
        String[] result = set.toArray(supplied);
        // A new array must be created; it cannot be the same instance.
        assertNotSame(supplied, result, "Expected a new array to be allocated when the supplied one is too small.");
        // The new array must be of the same component type (String) and contain all elements.
        assertArrayEquals(new String[] { "alpha", "beta", "gamma" }, result);
        assertEquals(String.class, result.getClass().getComponentType(), "The returned array should have the same component type as the supplied array.");
    }

    /**
     * Verify the behavior when the set is empty.
     */
    @Test
    void testToArrayEmptySet() {
        Set<String> emptySet = new CompactSet<>();
        // Case 1: supplied array length == 0
        String[] zeroLength = new String[0];
        String[] resultZero = emptySet.toArray(zeroLength);
        assertSame(zeroLength, resultZero, "When the set is empty and the supplied array has length 0, it should be returned.");
        // Case 2: supplied array longer than needed
        String[] longer = new String[3];
        Arrays.fill(longer, "filled");
        String[] resultLonger = emptySet.toArray(longer);
        assertSame(longer, resultLonger, "When the set is empty and the supplied array is longer, the same array should be returned.");
        assertNull(resultLonger[0], "The first element must be set to null according to the contract.");
        // Remaining slots stay untouched.
        assertEquals("filled", resultLonger[1]);
        assertEquals("filled", resultLonger[2]);
    }

    /**
     * JSON test case: "toArray(T[]) - null array argument".
     * The Collection contract specifies that a {@code null} argument must
     * result in a {@link NullPointerException}.
     */
    @Test
    void testToArrayNullArray() {
        // Cast null to the expected array type to avoid ambiguity with the
        // toArray(IntFunction<T[]>) overload.
        assertThrows(NullPointerException.class, () -> set.toArray((String[]) null), "Passing a null array should throw NullPointerException.");
    }

    /**
     * JSON test case: "toArray(T[]) - incompatible array type".
     * The supplied array's runtime component type is not a supertype of the
     * set elements (String vs Integer), so an {@link ArrayStoreException}
     * must be thrown.
     */
    @Test
    void testToArrayIncompatibleArrayType() {
        Integer[] intArray = new Integer[3];
        assertThrows(ArrayStoreException.class, () -> set.toArray(intArray), "Supplying an Integer[] to a Set<String> should throw ArrayStoreException.");
    }
}
