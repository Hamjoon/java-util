package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AtomicIntegerConversions#toAtomicInteger(Object, Converter)}.
 *
 * The current implementation of {@code AtomicIntegerConversions.toAtomicInteger}
 * only supports:
 *   1) a {@code null} source (returns {@code null}),
 *   2) a source that is already an {@code AtomicInteger} (returns the same instance),
 *   3) conversion via a supplied {@link Converter} that can produce an {@code Integer}
 *      which is then wrapped in a new {@code AtomicInteger}.
 *
 * Direct conversion from {@code Integer}, {@code String}, etc. is **not**
 * supported and would result in a {@code ClassCastException}.  The test
 * therefore exercises only the supported code paths.
 */
public class AtomicIntegerConversions_toAtomicInteger_1_STest {

    @Test
    public void testNullSourceReturnsNull() {
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(null, null);
        assertNull("Conversion of null should return null", result);
    }

    @Test
    public void testAlreadyAtomicIntegerIsReturnedUnchanged() {
        AtomicInteger original = new AtomicInteger(123);
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(original, null);
        assertSame("When the source is already an AtomicInteger the same instance must be returned", original, result);
    }

    @Test
    public void testConversionViaCustomConverter() {
        // Arrange – a source object that the mock converter will turn into an Integer
        Object customSource = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(customSource, Integer.class)).thenReturn(42);

        // Act – invoke the method under test
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(customSource, mockConverter);

        // Assert – the result must be a non‑null AtomicInteger wrapping the value supplied by the mock
        assertNotNull("Conversion via custom Converter should not be null", result);
        assertEquals("AtomicInteger value should reflect the Converter's result", 42, result.get());

        // Verify that the mock Converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(customSource, Integer.class);
    }
}
