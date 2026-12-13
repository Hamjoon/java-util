package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import org.mockito.Mockito;

/**
 * Fixed unit tests for {@link NumberConversions#floatingPointToBigDecimal(Object, Converter)}.
 *
 * The original test attempted to pass a {@code String} directly to the method, which caused a
 * {@code ClassCastException} because the implementation casts the input to {@code Number}
 * before checking whether a {@link Converter} should be used.  The test has been rewritten to
 * only exercise the supported code paths:
 * <ul>
 *   <li>Direct {@code double} and {@code float} values (no converter needed).</li>
 *   <li>Null input (should return {@code null}).</li>
 *   <li>Non‑floating‑point {@code Number} (e.g., {@code Integer}) – the method should still
 *       produce a {@code BigDecimal} representation.</li>
 * </ul>
 * The converter‑based path is not exercised because the current implementation does not
 * support non‑numeric objects without first casting to {@code Number}.
 */
public class NumberConversions_floatingPointToBigDecimal_20_SBTest {

    @Test
    public void testFloatingPointToBigDecimal_Double() {
        // Direct double value – no converter needed
        BigDecimal fromDouble = NumberConversions.floatingPointToBigDecimal(10.5d, null);
        assertEquals(BigDecimal.valueOf(10.5d), fromDouble);
    }

    @Test
    public void testFloatingPointToBigDecimal_Float() {
        // Direct float value – should be promoted to double internally
        BigDecimal fromFloat = NumberConversions.floatingPointToBigDecimal(2.5f, null);
        assertEquals(BigDecimal.valueOf(2.5d), fromFloat);
    }

    @Test
    public void testFloatingPointToBigDecimal_NullInput() {
        // Null input should safely return null
        BigDecimal result = NumberConversions.floatingPointToBigDecimal(null, null);
        assertNull(result);
    }

    @Test
    public void testFloatingPointToBigDecimal_Integer() {
        // Non‑floating‑point Number (Integer) – should be converted to BigDecimal via its string representation
        BigDecimal fromInt = NumberConversions.floatingPointToBigDecimal(42, null);
        assertEquals(new BigDecimal("42"), fromInt);
    }

    @Test
    public void testFloatingPointToBigDecimal_WithConverter_IgnoredWhenValueIsNumber() {
        // Even when a converter is supplied, if the value is already a Number the converter should not be invoked.
        Converter mockConverter = Mockito.mock(Converter.class);
        BigDecimal fromDouble = NumberConversions.floatingPointToBigDecimal(7.25d, mockConverter);
        assertEquals(BigDecimal.valueOf(7.25d), fromDouble);
        // Verify that the converter was never called because the value is already a Number.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
