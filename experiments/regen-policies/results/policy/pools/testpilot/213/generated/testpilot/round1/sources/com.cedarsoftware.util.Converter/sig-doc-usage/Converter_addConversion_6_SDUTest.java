package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_addConversion_6_SDUTest {

    /** Simple target type used only for this test. */
    public static class MyType {
        public final String value;
        public MyType(String value) { this.value = value; }
    }

    @Test
    public void testAddConversion() {
        // -----------------------------------------------------------------
        // 1) Add a brand‑new conversion from String → MyType.
        //    The method should return null because no conversion existed yet.
        // -----------------------------------------------------------------
        Convert<?, ?> firstPrev = Converter.addConversion(
                String.class,
                MyType.class,
                (from, conv) -> new MyType((String) from));

        assertNull("First addConversion should return null (no previous conversion)", firstPrev);

        // Verify that the newly added conversion is actually used.
        MyType result1 = Converter.convert("hello", MyType.class);
        assertNotNull("Conversion result must not be null", result1);
        assertEquals("hello", result1.value);

        // -----------------------------------------------------------------
        // 2) Add a second conversion for the same source/target pair.
        //    This should overwrite the previous conversion and return the
        //    conversion that was just added.
        // -----------------------------------------------------------------
        Convert<?, ?> secondPrev = Converter.addConversion(
                String.class,
                MyType.class,
                (from, conv) -> new MyType(((String) from).toUpperCase()));

        assertNotNull("Second addConversion should return the previous conversion", secondPrev);
        // The previous conversion should produce the original (lower‑case) value.
        MyType previousResult = (MyType) secondPrev.convert("test", null);
        assertEquals("test", previousResult.value);

        // Verify that the new conversion is now in effect.
        MyType result2 = Converter.convert("hello", MyType.class);
        assertNotNull("Conversion result after overwrite must not be null", result2);
        assertEquals("HELLO", result2.value);

        // -----------------------------------------------------------------
        // 3) Clean‑up: restore the original state (remove our test conversion).
        //    The library does not expose a direct remove method, so we
        //    overwrite it with a conversion that simply throws – this keeps
        //    other tests from accidentally using our test conversion.
        // -----------------------------------------------------------------
        Converter.addConversion(
                String.class,
                MyType.class,
                (from, conv) -> {
                    throw new IllegalStateException("Test conversion removed");
                });
    }
}
