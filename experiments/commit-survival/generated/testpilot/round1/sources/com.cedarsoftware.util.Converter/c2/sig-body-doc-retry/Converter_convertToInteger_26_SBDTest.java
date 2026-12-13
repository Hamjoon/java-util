package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Converter_convertToInteger_26_SBDTest {

    @Test
    public void testConvertToInteger() {
        // null input should return null
        assertNull("convertToInteger(null) should return null", Converter.convertToInteger(null));

        // Integer input should be returned unchanged (or an equal cached instance)
        Integer intVal = 42;
        assertSame("convertToInteger(Integer) should return the same instance", intVal,
                Converter.convertToInteger(intVal));

        // Long input should be converted to Integer (truncating if necessary)
        Long longVal = 99L;
        Integer expectedFromLong = 99;
        assertEquals("convertToInteger(Long) should convert to Integer", expectedFromLong,
                Converter.convertToInteger(longVal));

        // String numeric input should be parsed to Integer
        String numericString = "123";
        Integer expectedFromString = 123;
        assertEquals("convertToInteger(String) should parse numeric string", expectedFromString,
                Converter.convertToInteger(numericString));

        // Non‑numeric String should cause a conversion exception
        String badString = "abc";
        try {
            Converter.convertToInteger(badString);
            fail("convertToInteger(\"abc\") should have thrown an IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // Expected path – verify the message mentions the target type (or int)
            assertThat(e.getMessage(), anyOf(containsString("Integer"), containsString("int")));
        }

        // Boolean true should be converted to 1, false to 0 (as per typical conversion rules)
        assertEquals(Integer.valueOf(1), Converter.convertToInteger(Boolean.TRUE));
        assertEquals(Integer.valueOf(0), Converter.convertToInteger(Boolean.FALSE));
    }
}
