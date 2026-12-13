package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.time.Year;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toAtomicBoolean(Year, Converter)}.
 *
 * The original test attempted to convert unrelated types (Boolean, String, Integer) which caused a
 * {@code ClassCastException} because {@code YearConversions} only supports conversion from
 * {@link java.time.Year}. This fixed version validates the intended behavior:
 *
 * <ul>
 *   <li>Conversion of a non‑zero {@code Year} yields {@code true}.</li>
 *   <li>Conversion of {@code Year.of(0)} yields {@code false}.</li>
 *   <li>Null input returns {@code null}.</li>
 *   <li>When the source object is not a {@code Year}, the supplied {@link Converter}
 *       is invoked and its result is returned.</li>
 * </ul>
 */
public class YearConversions_toAtomicBoolean_8_STest {

    @Test
    public void testToAtomicBoolean_FromYear() {
        // non‑zero year should map to true
        AtomicBoolean fromYear = YearConversions.toAtomicBoolean(Year.of(2021), null);
        assertNotNull("Conversion of a non‑zero Year should not be null", fromYear);
        assertTrue("AtomicBoolean should be true for a non‑zero Year", fromYear.get());

        // zero year should map to false
        AtomicBoolean fromZeroYear = YearConversions.toAtomicBoolean(Year.of(0), null);
        assertNotNull("Conversion of Year.of(0) should not be null", fromZeroYear);
        assertFalse("AtomicBoolean should be false for Year.of(0)", fromZeroYear.get());

        // null input yields null output
        assertNull("Conversion of null should return null", YearConversions.toAtomicBoolean(null, null));
    }

    @Test
    public void testToAtomicBoolean_DelegatesToConverter() {
        // Prepare a mock Converter that will be called for non‑Year inputs
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean mockedResult = new AtomicBoolean(true);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(AtomicBoolean.class)))
               .thenReturn(mockedResult);

        Object unknownObject = new Object(); // not a Year, so conversion should be delegated
        AtomicBoolean fromConverter = YearConversions.toAtomicBoolean(unknownObject, mockConverter);
        assertSame("Result should be the instance returned by the mock Converter",
                   mockedResult, fromConverter);

        // Verify that the mock was invoked with the correct arguments
        Mockito.verify(mockConverter).convert(Mockito.eq(unknownObject), Mockito.eq(AtomicBoolean.class));
    }
}
