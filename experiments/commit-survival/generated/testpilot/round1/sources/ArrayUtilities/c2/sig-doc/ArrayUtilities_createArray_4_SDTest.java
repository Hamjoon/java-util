package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ArrayUtilities_createArray_4_SDTest {

    @Test
    public void testCreateArray() {
        // 1️⃣ Normal usage with Strings – verify order and content
        String[] strings = ArrayUtilities.createArray("Apple", "Banana", "Cherry");
        assertArrayEquals(new String[]{"Apple", "Banana", "Cherry"}, strings);

        // Mutability check – the returned array should be a normal mutable array
        strings[0] = "Apricot";
        assertEquals("Apricot", strings[0]);

        // 2️⃣ Include a null element – ensure nulls are preserved
        Integer[] integers = ArrayUtilities.createArray(1, null, 3);
        assertThat(integers, arrayContaining(1, nullValue(), 3));

        // 3️⃣ No arguments – should return a non‑null empty array
        Object[] empty = ArrayUtilities.createArray();
        assertNotNull(empty);
        assertEquals(0, empty.length);

        // 4️⃣ Explicit null varargs array – should throw NullPointerException
        try {
            ArrayUtilities.createArray((String[]) null);
            fail("Expected NullPointerException when the varargs array is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
