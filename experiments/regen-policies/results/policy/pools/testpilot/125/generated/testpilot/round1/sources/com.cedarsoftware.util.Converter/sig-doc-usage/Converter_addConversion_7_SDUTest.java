package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_addConversion_7_SDUTest {

    /** Simple target type used only for this test. */
    public static class CustomType {
        final String value;
        CustomType(String v) { this.value = v; }
    }

    @Test
    public void testAddConversion() {
        // -----------------------------------------------------------------
        // 1. Add a conversion from String -> CustomType and verify that the
        //    previous conversion is null (i.e., this is the first registration).
        // -----------------------------------------------------------------
        Convert<String, CustomType> firstConversion = (src, conv) -> new CustomType(src);
        @SuppressWarnings("unchecked")
        Convert<?, ?> previous = Converter.addConversion(String.class, CustomType.class, firstConversion);
        assertNull("No previous conversion should exist for String->CustomType", previous);

        // -----------------------------------------------------------------
        // 2. Verify that the newly added conversion is actually used by the
        //    Converter.convert(...) method.
        // -----------------------------------------------------------------
        CustomType result = Converter.convert("hello", CustomType.class);
        assertNotNull("Conversion result must not be null", result);
        assertEquals("hello", result.value);

        // -----------------------------------------------------------------
        // 3. Add a second conversion for the same source/target pair. The
        //    method should return the previously registered conversion.
        // -----------------------------------------------------------------
        Convert<String, CustomType> secondConversion = (src, conv) -> new CustomType("overridden");
        @SuppressWarnings("unchecked")
        Convert<?, ?> returnedPrevious = Converter.addConversion(String.class, CustomType.class, secondConversion);
        assertSame("addConversion should return the previously registered conversion",
                firstConversion, returnedPrevious);

        // -----------------------------------------------------------------
        // 4. Verify that the new conversion now takes effect.
        // -----------------------------------------------------------------
        CustomType overriddenResult = Converter.convert("any", CustomType.class);
        assertNotNull(overriddenResult);
        assertEquals("overridden", overriddenResult.value);
    }
}
