package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

/**
 * Tests for {@link MapConversions#toBigDecimal(Object, Converter)}.
 * The test verifies that the method correctly converts several common
 * input types to {@link BigDecimal}.  The {@code Converter} argument is
 * not required for the simple conversions exercised here, so we pass
 * {@code null}.
 */
public class MapConversions_toBigDecimal_9_SBTest {

    @Test
    public void testToBigDecimal() {
        // 1. Input is already a BigDecimal – should be returned unchanged.
        BigDecimal original = new BigDecimal("12345.6789");
        BigDecimal result = MapConversions.toBigDecimal(original, null);
        assertSame("When the source object is a BigDecimal the same instance should be returned",
                original, result);

        // 2. Input is a numeric String – should be parsed to a BigDecimal.
        String numericString = "9876.54321";
        result = MapConversions.toBigDecimal(numericString, null);
        assertEquals("String numeric value should be converted to BigDecimal",
                new BigDecimal(numericString), result);

        // 3. Input is an Integer – should be converted to a BigDecimal with the same value.
        Integer intValue = 42;
        result = MapConversions.toBigDecimal(intValue, null);
        assertEquals("Integer value should be converted to BigDecimal",
                BigDecimal.valueOf(intValue.longValue()), result);

        // 4. Input is a Double – should be converted preserving the exact decimal representation.
        Double doubleValue = 3.14159;
        result = MapConversions.toBigDecimal(doubleValue, null);
        assertEquals("Double value should be converted to BigDecimal",
                new BigDecimal(doubleValue.toString()), result);
    }
}
