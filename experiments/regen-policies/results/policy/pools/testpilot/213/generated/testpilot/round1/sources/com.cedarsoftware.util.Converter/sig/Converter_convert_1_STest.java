// Use this package and copy the imports your test needs.
package com.cedarsoftware.util;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Converter_convert_1_STest {

    // Simple enum used to verify enum conversion support
    enum SampleEnum { RED, GREEN, BLUE }

    @Test
    public void testConvert() {
        // String → Integer
        Integer intVal = Converter.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), intVal);

        // Integer → String
        String strVal = Converter.convert(456, String.class);
        assertEquals("456", strVal);

        // String → Boolean
        Boolean boolVal = Converter.convert("true", Boolean.class);
        assertTrue(boolVal);

        // String → Enum
        SampleEnum enumVal = Converter.convert("GREEN", SampleEnum.class);
        assertEquals(SampleEnum.GREEN, enumVal);

        // Enum → String
        String enumStr = Converter.convert(SampleEnum.BLUE, String.class);
        assertEquals("BLUE", enumStr);

        // Null handling (should return null, not throw)
        Object nullResult = Converter.convert(null, Object.class);
        assertNull(nullResult);
    }
}
