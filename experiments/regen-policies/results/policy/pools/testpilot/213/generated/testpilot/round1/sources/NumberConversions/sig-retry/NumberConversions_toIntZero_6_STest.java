package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toIntZero(Object, Converter)}.
 */
public class NumberConversions_toIntZero_6_STest {

    @Test
    public void testToIntZero() {
        // Arrange – a mock Converter that knows how to convert a few values
        Converter converter = Mockito.mock(Converter.class);

        // The implementation of NumberConversions.toIntZero may call convert(..., int.class)
        // as well as convert(..., Integer.class). Stub both signatures.
        Mockito.when(converter.convert("123", Integer.class)).thenReturn(123);
        Mockito.when(converter.convert("123", int.class)).thenReturn(123);

        Mockito.when(converter.convert(45.6, Integer.class)).thenReturn(45);
        Mockito.when(converter.convert(45.6, int.class)).thenReturn(45);

        Mockito.when(converter.convert("abc", Integer.class)).thenReturn(null);
        Mockito.when(converter.convert("abc", int.class)).thenReturn(null);

        // Act & Assert – normal numeric string conversion
        int fromString = NumberConversions.toIntZero("123", converter);
        assertThat("String \"123\" should be converted to 123", fromString, is(123));

        // Act & Assert – numeric object conversion (Double)
        int fromDouble = NumberConversions.toIntZero(45.6, converter);
        assertThat("Double 45.6 should be converted to 45 (truncated)", fromDouble, is(45));

        // Act & Assert – null input should always yield zero
        int fromNull = NumberConversions.toIntZero(null, converter);
        assertThat("null input should return 0", fromNull, is(0));

        // Act & Assert – non‑convertible string should yield zero
        int fromBadString = NumberConversions.toIntZero("abc", converter);
        assertThat("Non‑numeric string should return 0", fromBadString, is(0));
    }
}
