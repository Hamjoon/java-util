package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link Converter#addConversion(Class, Class, Convert)}.
 */
public class Converter_addConversion_10_SBDUTest {

    /**
     * Verifies that a conversion can be added, that the previous conversion (if any) is returned,
     * and that the newly added conversion is used by {@link Converter#convert(Object, Class)}.
     */
    @Test
    public void testAddConversion() throws Exception {
        // -----------------------------------------------------------------
        // 1. Define a simple target type used only by this test.
        // -----------------------------------------------------------------
        class MyType {
            final String value;
            MyType(String v) { this.value = v; }
        }

        // -----------------------------------------------------------------
        // 2. Add the first conversion (String -> MyType) and verify it is stored.
        // -----------------------------------------------------------------
        Converter.Convert<String, MyType> firstConversion = (src, conv) -> new MyType("first:" + src);
        Converter.Convert<?, ?> previous1 = Converter.addConversion(String.class, MyType.class, firstConversion);
        assertNull("No previous conversion should exist for this pair", previous1);

        MyType result1 = Converter.convert("abc", MyType.class);
        assertNotNull("Conversion result must not be null", result1);
        assertEquals("first:abc", result1.value);

        // -----------------------------------------------------------------
        // 3. Add a second conversion for the same source/target pair.
        //    The method should return the previously stored conversion.
        // -----------------------------------------------------------------
        Converter.Convert<String, MyType> secondConversion = (src, conv) -> new MyType("second");
        Converter.Convert<?, ?> previous2 = Converter.addConversion(String.class, MyType.class, secondConversion);
        assertNotNull("A previous conversion should be returned on overwrite", previous2);
        assertSame("Returned conversion must be the first one that was stored", firstConversion, previous2);

        MyType result2 = Converter.convert("ignored", MyType.class);
        assertNotNull("Conversion result after overwrite must not be null", result2);
        assertEquals("second", result2.value);

        // -----------------------------------------------------------------
        // 4. Clean up static state so other tests are not affected.
        // -----------------------------------------------------------------
        // The Converter class stores user‑defined conversions in a static map called USER_DB.
        // We clear that map via reflection.
        Field userDbField = Converter.class.getDeclaredField("USER_DB");
        userDbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<?, ?> userDb = (Map<?, ?>) userDbField.get(null);
        userDb.clear();
    }
}
