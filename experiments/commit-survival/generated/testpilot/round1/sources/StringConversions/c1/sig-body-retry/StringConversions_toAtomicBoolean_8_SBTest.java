package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link StringConversions#toAtomicBoolean(Object, Converter)}.
 */
public class StringConversions_toAtomicBoolean_8_SBTest {

    @Test
    public void testToAtomicBooleanWithStandardBooleanStrings() {
        // Act – invoke the method under test for a true‑like value
        AtomicBoolean trueResult = StringConversions.toAtomicBoolean("true", null);
        // Assert – the AtomicBoolean should contain true
        assertTrue("Expected true for input \"true\"", trueResult.get());

        // Act – invoke the method under test for a false‑like value
        AtomicBoolean falseResult = StringConversions.toAtomicBoolean("false", null);
        // Assert – the AtomicBoolean should contain false
        assertFalse("Expected false for input \"false\"", falseResult.get());
    }
}
