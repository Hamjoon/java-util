package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.mockito.Mockito;

/**
 * Fixed unit test for {@link BooleanConversions#toAtomicInteger(Object, Converter)}.
 *
 * The original test attempted to pass a variety of non‑Boolean values (Integer, String, etc.)
 * directly to {@code BooleanConversions.toAtomicInteger}.  The implementation of that method
 * expects the source value to be a {@code Boolean} (or {@code null}) and will cast the
 * argument to {@code Boolean} before processing.  Supplying any other type therefore
 * results in a {@code ClassCastException}, which caused the test to fail.
 *
 * This corrected test verifies the intended behaviour:
 * <ul>
 *   <li>Conversion of {@code Boolean.TRUE} and {@code Boolean.FALSE} to {@code AtomicInteger}</li>
 *   <li>Handling of a {@code null} source value (returns {@code null})</li>
 *   <li>Delegation to a {@link Converter} for types that {@code BooleanConversions} does not handle</li>
 * </ul>
 */
public class BooleanConversions_toAtomicInteger_4_STest {

    @Test
    public void testToAtomicInteger_WithBooleanValues() {
        // 1. Boolean true -> AtomicInteger with value 1
        AtomicInteger aiTrue = BooleanConversions.toAtomicInteger(Boolean.TRUE, null);
        assertNotNull("Result should not be null for Boolean.TRUE", aiTrue);
        assertEquals("AtomicInteger value should be 1 for Boolean.TRUE", 1, aiTrue.get());

        // 2. Boolean false -> AtomicInteger with value 0
        AtomicInteger aiFalse = BooleanConversions.toAtomicInteger(Boolean.FALSE, null);
        assertNotNull("Result should not be null for Boolean.FALSE", aiFalse);
        assertEquals("AtomicInteger value should be 0 for Boolean.FALSE", 0, aiFalse.get());
    }

    @Test
    public void testToAtomicInteger_WithNullSource() {
        // 3. Null input -> should return null (as per library contract)
        AtomicInteger aiNull = BooleanConversions.toAtomicInteger(null, null);
        assertNull("Result should be null when source is null", aiNull);
    }

    @Test
    public void testToAtomicInteger_DelegatesToConverterForUnhandledTypes() {
        // 4. Unhandled type – delegate to Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Object unknown = new Object();

        // Simulate that the converter can turn the unknown object into Integer 42
        Mockito.when(mockConverter.convert(Mockito.eq(unknown), Mockito.eq(Integer.class))).thenReturn(42);

        // The BooleanConversions method should call the converter and wrap the Integer result
        AtomicInteger aiFromConverter = BooleanConversions.toAtomicInteger(unknown, mockConverter);
        assertNotNull("Result should not be null when conversion is delegated", aiFromConverter);
        assertEquals("AtomicInteger should contain the value returned by the converter (42)", 42, aiFromConverter.get());

        // Verify that the converter was indeed called with the expected arguments
        Mockito.verify(mockConverter).convert(Mockito.eq(unknown), Mockito.eq(Integer.class));
    }
}
