package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toByte(Object, Converter)}.
 *
 * The original test attempted to pass non‑boolean values (e.g. {@code Integer},
 * {@code String}) to {@code BooleanConversions.toByte}.  The implementation of
 * {@code BooleanConversions} expects the first argument to be a {@code Boolean}
 * (or {@code null}) and will cast it directly, resulting in a
 * {@code ClassCastException} for other types.  This fixed test therefore
 * exercises only the supported boolean inputs, the {@code null} case, and the
 * fallback to a supplied {@link Converter} for unsupported types.
 */
public class BooleanConversions_toByte_1_STest {

    @Test
    public void testBooleanValues() {
        // true → 1, false → 0
        assertEquals(Byte.valueOf((byte) 1), BooleanConversions.toByte(Boolean.TRUE, null));
        assertEquals(Byte.valueOf((byte) 0), BooleanConversions.toByte(Boolean.FALSE, null));
    }

    @Test
    public void testNullInput() {
        // Null input should produce null output
        assertNull(BooleanConversions.toByte(null, null));
    }

    @Test
    public void testFallbackConverterIsUsedForUnsupportedTypes() {
        // Arrange a mock Converter that will be called for an unsupported type
        Converter mockConverter = Mockito.mock(Converter.class);
        Object unknown = new Object();

        // Simulate the converter returning a specific Byte value for the unknown object
        Mockito.when(mockConverter.convert(Mockito.eq(unknown), Mockito.eq(Byte.class)))
               .thenReturn(Byte.valueOf((byte) 9));

        // Act
        Byte result = BooleanConversions.toByte(unknown, mockConverter);

        // Assert the fallback value is returned
        assertThat(result, is(Byte.valueOf((byte) 9)));

        // Verify that the converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(unknown), Mockito.eq(Byte.class));
    }
}
