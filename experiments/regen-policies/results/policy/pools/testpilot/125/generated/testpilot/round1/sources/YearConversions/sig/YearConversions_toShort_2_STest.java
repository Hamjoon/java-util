package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Year;
import org.junit.Test;
import static org.junit.Assert.*;

public class YearConversions_toShort_2_STest {

    @Test
    public void testToShort() {
        // Test conversion from java.time.Year
        Year year = Year.of(2021);
        short fromYear = YearConversions.toShort(year, null);
        assertEquals((short) 2021, fromYear);

        // Test conversion from a numeric String
        short fromString = YearConversions.toShort("1995", null);
        assertEquals((short) 1995, fromString);

        // Test conversion from an Integer
        short fromInteger = YearConversions.toShort(Integer.valueOf(2005), null);
        assertEquals((short) 2005, fromInteger);

        // Test that an unsupported type throws an IllegalArgumentException
        try {
            YearConversions.toShort(Boolean.TRUE, null);
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Test that a null value throws a NullPointerException (behavior defined by the method)
        try {
            YearConversions.toShort(null, null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
