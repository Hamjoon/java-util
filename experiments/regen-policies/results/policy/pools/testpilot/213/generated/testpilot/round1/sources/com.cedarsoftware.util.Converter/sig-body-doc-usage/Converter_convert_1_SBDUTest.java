package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert_1_SBDUTest {

    // Simple enum for conversion testing
    private enum Day { MONDAY, TUESDAY }

    @Test
    public void testConvert() {
        // 1. String → Long (wrapper)
        Long longResult = Converter.convert("35", Long.class);
        assertEquals(Long.valueOf(35L), longResult);

        // 2. Double → int (primitive)
        int intResult = Converter.convert(45.0, int.class);
        assertEquals(45, intResult);

        // 3. Null → wrapper type (should be null)
        Integer nullWrapper = Converter.convert(null, Integer.class);
        assertNull(nullWrapper);

        // 4. Null → primitive int (should be default 0)
        int nullPrimitiveInt = Converter.convert(null, int.class);
        assertEquals(0, nullPrimitiveInt);

        // 5. Null → primitive boolean (should be default false)
        boolean nullPrimitiveBool = Converter.convert(null, boolean.class);
        assertFalse(nullPrimitiveBool);

        // 6. Null → Boolean wrapper (should be null)
        Boolean nullWrapperBool = Converter.convert(null, Boolean.class);
        assertNull(nullWrapperBool);

        // 7. Enum → String (uses enum name)
        String enumToString = Converter.convert(Day.MONDAY, String.class);
        assertEquals("MONDAY", enumToString);
    }
}
