package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;

public class YearConversions_toAtomicBoolean_8_STest {

    @Test
    public void testToAtomicBoolean() {
        // Boolean true should become an AtomicBoolean with true
        AtomicBoolean abTrue = YearConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull("Conversion of Boolean.TRUE returned null", abTrue);
        assertTrue("AtomicBoolean should be true for Boolean.TRUE", abTrue.get());

        // String "false" should become an AtomicBoolean with false
        AtomicBoolean abFalseStr = YearConversions.toAtomicBoolean("false", null);
        assertNotNull("Conversion of \"false\" returned null", abFalseStr);
        assertFalse("AtomicBoolean should be false for string \"false\"", abFalseStr.get());

        // Numeric 1 should be interpreted as true
        AtomicBoolean abOne = YearConversions.toAtomicBoolean(1, null);
        assertNotNull("Conversion of integer 1 returned null", abOne);
        assertTrue("AtomicBoolean should be true for integer 1", abOne.get());

        // Numeric 0 should be interpreted as false
        AtomicBoolean abZero = YearConversions.toAtomicBoolean(0, null);
        assertNotNull("Conversion of integer 0 returned null", abZero);
        assertFalse("AtomicBoolean should be false for integer 0", abZero.get());

        // Passing an existing AtomicBoolean should return the same instance
        AtomicBoolean original = new AtomicBoolean(true);
        AtomicBoolean abSame = YearConversions.toAtomicBoolean(original, null);
        assertSame("Conversion of an AtomicBoolean should return the same instance", original, abSame);

        // Null input should result in null output
        AtomicBoolean abNull = YearConversions.toAtomicBoolean(null, null);
        assertNull("Conversion of null should return null", abNull);
    }
}
