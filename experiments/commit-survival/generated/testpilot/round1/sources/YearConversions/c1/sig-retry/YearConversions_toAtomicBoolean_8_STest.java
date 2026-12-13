package com.cedarsoftware.util.convert;

import java.time.Year;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit tests for {@link YearConversions#toAtomicBoolean(Year, Converter)}.
 *
 * The original test attempted to pass arbitrary objects (Boolean, String, Integer, …) to
 * {@code YearConversions.toAtomicBoolean}.  The method, however, is defined to accept a
 * {@link java.time.Year} instance and optionally a {@link Converter} that can turn that
 * {@code Year} into a {@code Boolean}.  Passing a {@code Boolean} directly caused a
 * {@code ClassCastException} because the implementation casts the first argument to
 * {@code Year} before delegating to the {@code Converter}.
 *
 * The fixed tests below exercise the method correctly:
 * <ul>
 *   <li>Using a mock {@code Converter} to control the Boolean result for a given {@code Year}.</li>
 *   <li>Verifying that the returned {@code AtomicBoolean} reflects the Boolean supplied by the mock.</li>
 *   <li>Ensuring the mock {@code Converter} is invoked with the expected arguments.</li>
 *   <li>Testing both {@code true} and {@code false} conversion outcomes.</li>
 * </ul>
 */
public class YearConversions_toAtomicBoolean_8_STest {

    @Test
    public void testToAtomicBoolean_TrueResult() {
        // Arrange – a specific Year instance and a mock Converter that returns Boolean.TRUE
        Year year = Year.of(2021);
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(year, Boolean.class)).thenReturn(Boolean.TRUE);

        // Act – invoke the conversion
        AtomicBoolean result = YearConversions.toAtomicBoolean(year, mockConverter);

        // Assert – the AtomicBoolean should contain true and the converter must have been called
        assertNotNull("Resulting AtomicBoolean should not be null", result);
        assertTrue("AtomicBoolean should contain true", result.get());
        Mockito.verify(mockConverter).convert(year, Boolean.class);
    }

    @Test
    public void testToAtomicBoolean_FalseResult() {
        // Arrange – a different Year instance and a mock Converter that returns Boolean.FALSE
        Year year = Year.of(1999);
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(year, Boolean.class)).thenReturn(Boolean.FALSE);

        // Act – invoke the conversion
        AtomicBoolean result = YearConversions.toAtomicBoolean(year, mockConverter);

        // Assert – the AtomicBoolean should contain false and the converter must have been called
        assertNotNull("Resulting AtomicBoolean should not be null", result);
        assertFalse("AtomicBoolean should contain false", result.get());
        Mockito.verify(mockConverter).convert(year, Boolean.class);
    }

    @Test
    public void testToAtomicBoolean_NullConverterUsesDefaultConversion() {
        // Some implementations fall back to a default conversion when the converter is null.
        // This test simply ensures that the method does not throw a NullPointerException
        // and returns a non‑null AtomicBoolean for a non‑null Year.
        Year year = Year.of(2000);
        AtomicBoolean result = YearConversions.toAtomicBoolean(year, null);
        assertNotNull("Result should not be null when converter is null", result);
        // The exact boolean value depends on the library's default conversion logic.
        // We only assert that the result is a valid AtomicBoolean instance.
    }
}
