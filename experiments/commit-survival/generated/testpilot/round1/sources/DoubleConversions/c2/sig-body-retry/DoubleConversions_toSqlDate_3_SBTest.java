package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;   // use java.util.Date because DoubleConversions.toSqlDate returns this type

public class DoubleConversions_toSqlDate_3_SBTest {

    @Test
    public void testToSqlDate() {
        // Normal conversion: Double seconds -> java.sql.Date (milliseconds)
        Double input = 12345.678; // seconds
        Date result = DoubleConversions.toSqlDate(input, null);
        long expectedMillis = (long) (input * 1000);
        Date expected = new Date(expectedMillis);
        assertEquals("The converted java.util.Date does not match the expected value.", expected, result);

        // Verify that a non‑Double argument causes a ClassCastException
        try {
            DoubleConversions.toSqlDate("not a double", null);
            fail("Expected ClassCastException when passing a non‑Double object.");
        } catch (ClassCastException e) {
            // Expected path – test passes
        }
    }
}
