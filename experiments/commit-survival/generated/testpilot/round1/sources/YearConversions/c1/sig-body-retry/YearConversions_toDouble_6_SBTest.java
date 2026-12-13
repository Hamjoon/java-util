package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Year;

import static org.junit.Assert.*;

/**
 * Tests for {@link YearConversions#toDouble(Object, Converter)}.
 *
 * The original test attempted to pass raw numeric and String values which caused a
 * {@code ClassCastException} because {@code YearConversions.toDouble} expects a
 * {@link java.time.Year} instance (or {@code null}). This fixed version supplies
 * proper {@code Year} objects and verifies the expected behaviour, including that
 * a supplied {@link Converter} is not used.
 */
public class YearConversions_toDouble_6_SBTest {

    @Test
    public void testToDouble_WithYearInstance() {
        // 1. Direct Year input
        double yearResult = YearConversions.toDouble(Year.of(1999), null);
        assertEquals(1999.0, yearResult, 0.0);
    }

    @Test
    public void testToDouble_WithAnotherYearInstance() {
        // 2. Another Year instance
        double yearResult = YearConversions.toDouble(Year.of(2021), null);
        assertEquals(2021.0, yearResult, 0.0);
    }

    @Test
    public void testToDouble_WithNull() {
        // 3. Null input – expected to be treated as zero
        double nullResult = YearConversions.toDouble(null, null);
        assertEquals(0.0, nullResult, 0.0);
    }

    @Test
    public void testToDouble_DoesNotUseProvidedConverter() {
        // 4. Verify that a provided Converter is *not* used (toDouble delegates to toInt which does not need it)
        Converter mockConverter = Mockito.mock(Converter.class);
        double result = YearConversions.toDouble(Year.of(1980), mockConverter);
        assertEquals(1980.0, result, 0.0);
        Mockito.verifyNoInteractions(mockConverter);
    }
}
