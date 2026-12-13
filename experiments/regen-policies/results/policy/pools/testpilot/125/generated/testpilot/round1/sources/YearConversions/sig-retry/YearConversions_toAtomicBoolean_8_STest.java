package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import org.junit.Test;

import java.time.Year;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class YearConversions_toAtomicBoolean_8_STest {

    @Test
    public void testToAtomicBoolean() {
        // A leap year should become an AtomicBoolean with true
        AtomicBoolean abLeap = YearConversions.toAtomicBoolean(Year.of(2020), null);
        assertNotNull("Conversion of a leap Year returned null", abLeap);
        assertTrue("AtomicBoolean should be true for a leap year (2020)", abLeap.get());

        // A non‑leap year should become an AtomicBoolean with false
        AtomicBoolean abNonLeap = YearConversions.toAtomicBoolean(Year.of(2019), null);
        assertNotNull("Conversion of a non‑leap Year returned null", abNonLeap);
        assertFalse("AtomicBoolean should be false for a non‑leap year (2019)", abNonLeap.get());

        // Passing an existing AtomicBoolean should return the same instance
        AtomicBoolean original = new AtomicBoolean(true);
        AtomicBoolean abSame = YearConversions.toAtomicBoolean(original, null);
        assertSame("Conversion of an AtomicBoolean should return the same instance", original, abSame);

        // Null input should result in null output
        AtomicBoolean abNull = YearConversions.toAtomicBoolean(null, null);
        assertNull("Conversion of null should return null", abNull);
    }
}
