package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * Tests for {@link Converter#convertToString(Object)}.
 */
public class Converter_convertToString_7_SBTest {

    @Test
    public void testConvertToString() {
        // null should be converted to null (no NPE)
        assertNull("Converting null should return null", Converter.convertToString(null));

        // Simple scalar types
        assertEquals("Integer conversion failed", "123", Converter.convertToString(123));
        assertEquals("Boolean conversion failed", "true", Converter.convertToString(Boolean.TRUE));

        // Date conversion – supported by Converter
        Date now = new Date(0L); // epoch
        String expected = now.toString(); // Converter uses Date's toString()
        assertEquals("Date conversion failed", expected, Converter.convertToString(now));

        // Collection conversion – should use the collection's default toString()
        List<Integer> list = Arrays.asList(1, 2, 3);
        assertEquals("List conversion failed", "[1, 2, 3]", Converter.convertToString(list));
    }
}
