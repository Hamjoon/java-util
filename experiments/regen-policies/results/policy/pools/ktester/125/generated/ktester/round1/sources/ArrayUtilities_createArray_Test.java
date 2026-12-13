package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

// No mocks are used but kept for template consistency
@ExtendWith(MockitoExtension.class)
class ArrayUtilities_createArray_Test {

    @Test
    void testCreateArrayWithElementsReturnsSameReference() {
        String[] source = new String[] { "alpha", "beta", "gamma" };
        String[] result = ArrayUtilities.createArray(source);
        // The method should return the exact same array instance that was passed in
        assertSame(source, result, "createArray should return the same array reference");
        assertArrayEquals(source, result, "Returned array contents should match the source");
    }

    @Test
    void testCreateArrayEmptyVarargs() {
        // Calling with no arguments – the compiler creates an empty Object[] varargs array
        Object[] result = ArrayUtilities.createArray();
        assertNotNull(result, "Result should never be null");
        assertEquals(0, result.length, "Resulting array should be empty");
        // The returned array should be of type Object[]
        assertTrue(result.getClass().isArray(), "Result should be an array");
        assertEquals(Object.class, result.getClass().getComponentType(), "Empty varargs should produce an Object[]");
    }

    @Test
    void testCreateArrayWithNullElements() {
        String[] source = new String[] { null, "delta" };
        String[] result = ArrayUtilities.createArray(source);
        assertSame(source, result, "Returned array should be the same instance");
        assertNull(result[0], "First element should be null");
        assertEquals("delta", result[1], "Second element should be preserved");
    }

    @Test
    void testCreateArrayWithExplicitGenericType() {
        // Explicit generic type to ensure proper inference
        Integer[] result = ArrayUtilities.<Integer>createArray(10, 20, 30);
        assertNotNull(result);
        assertEquals(3, result.length);
        assertArrayEquals(new Integer[] { 10, 20, 30 }, result);
    }

    @Test
    void testCreateArrayWithPrimitiveWrapperTypes() {
        // Using a mix of primitive wrapper types
        Number[] source = new Number[] { Byte.valueOf((byte) 1), Short.valueOf((short) 2), Integer.valueOf(3), Long.valueOf(4L) };
        Number[] result = ArrayUtilities.createArray(source);
        assertSame(source, result, "Returned array should be the same reference");
        assertArrayEquals(source, result);
    }

    /**
     * Group: Mixed generic types via explicit cast
     *
     * By casting each argument to a common supertype (Object), the method should produce an
     * Object[] containing the mixed values.
     */
    @Test
    void testCreateArrayMixedGenericTypesViaExplicitCast() {
        // Explicitly cast each argument to Object to force a common generic type
        Object[] result = ArrayUtilities.createArray((Object) "string", (Object) 123, (Object) null);
        // Verify the component type is Object and the contents match the expected order
        assertEquals(Object.class, result.getClass().getComponentType(), "Array component type should be Object when casting to a common supertype");
        assertEquals(3, result.length, "Array length should match the number of supplied elements");
        assertArrayEquals(new Object[] { "string", 123, null }, result, "Array contents should preserve the mixed values in order");
    }

    /**
     * Group: Empty varargs without explicit type
     *
     * Calling createArray() with no arguments should return an empty Object[] because the
     * compiler infers T as Object.
     */
    @Test
    void testCreateArrayEmptyVarargsWithoutExplicitType() {
        // Directly invoke the varargs method with no arguments
        Object[] result = ArrayUtilities.createArray();
        // Expectations are identical to testCreateArrayEmptyVarargs; this method exists to
        // satisfy the JSON‑defined test group explicitly.
        assertNotNull(result, "Result should never be null");
        assertEquals(0, result.length, "Resulting array should be empty");
        assertTrue(result.getClass().isArray(), "Result should be an array");
        assertEquals(Object.class, result.getClass().getComponentType(), "Empty varargs without explicit type should produce an Object[]");
    }
}
