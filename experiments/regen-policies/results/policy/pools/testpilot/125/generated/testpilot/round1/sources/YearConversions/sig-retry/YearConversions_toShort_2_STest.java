package com.cedarsoftware.util.convert;

import java.time.Year;
import org.junit.Test;
import static org.junit.Assert.*;

public class YearConversions_toShort_2_STest {

    @Test
    public void testToShort_ValidYear() {
        // conversion from java.time.Year should succeed
        Year year = Year.of(2021);
        short result = YearConversions.toShort(year, null);
        assertEquals((short) 2021, result);
    }

    @Test
    public void testToShort_UnsupportedTypes() {
        // the method only supports Year; any other type must throw IllegalArgumentException
        Object[] unsupported = { "1995", Integer.valueOf(2005), Boolean.TRUE };
        for (Object obj : unsupported) {
            try {
                YearConversions.toShort(obj, null);
                fail("Expected IllegalArgumentException for unsupported type: " + obj.getClass().getName());
            } catch (IllegalArgumentException e) {
                // expected – nothing to do
            }
        }
    }

    @Test(expected = NullPointerException.class)
    public void testToShort_NullInput() {
        // passing null should result in a NullPointerException as defined by the method contract
        YearConversions.toShort(null, null);
    }
}
