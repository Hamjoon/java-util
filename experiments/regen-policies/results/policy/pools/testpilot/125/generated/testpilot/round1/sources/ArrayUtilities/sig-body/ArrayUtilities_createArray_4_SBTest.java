package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ArrayUtilities_createArray_4_SBTest {

    @Test
    public void testCreateArray() {
        // ----- non‑empty varargs -----
        String[] strings = ArrayUtilities.createArray("one", "two", "three");
        assertNotNull("Resulting array should not be null", strings);
        assertEquals("Array length should match number of arguments", 3, strings.length);
        assertArrayEquals("Array contents should match the supplied elements",
                new String[]{"one", "two", "three"}, strings);
        assertSame("Array class should be String[]", String[].class, strings.getClass());
        // Hamcrest style check
        assertThat(strings, Matchers.arrayContaining("one", "two", "three"));

        // ----- empty varargs -----
        Integer[] empty = ArrayUtilities.createArray();
        assertNotNull("Empty array should not be null", empty);
        assertEquals("Empty array should have length 0", 0, empty.length);
        assertSame("Empty array class should be Integer[]", Integer[].class, empty.getClass());

        // ----- varargs containing null -----
        Object[] withNull = ArrayUtilities.createArray((Object) null, "test");
        assertEquals("Array length should be 2 when a null element is supplied", 2, withNull.length);
        assertNull("First element should be null", withNull[0]);
        assertEquals("Second element should be the supplied non‑null value", "test", withNull[1]);

        // ----- generic type inference -----
        // Using a custom class to ensure generic type is preserved
        class Foo {}
        Foo foo1 = new Foo();
        Foo foo2 = new Foo();
        Foo[] foos = ArrayUtilities.createArray(foo1, foo2);
        assertNotNull("Generic array should not be null", foos);
        assertEquals("Generic array length should be 2", 2, foos.length);
        assertSame("First element should be foo1", foo1, foos[0]);
        assertSame("Second element should be foo2", foo2, foos[1]);
        assertSame("Array class should be Foo[]", Foo[].class, foos.getClass());
    }
}
