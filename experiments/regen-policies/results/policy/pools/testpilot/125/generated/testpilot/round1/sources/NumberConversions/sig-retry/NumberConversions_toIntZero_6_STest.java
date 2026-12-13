package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toIntZero(Object, Converter)}.
 */
public class NumberConversions_toIntZero_6_STest {

    @Test
    public void testToIntZero() {
        // 1. Null input should return 0
        assertThat(NumberConversions.toIntZero(null, null), is(0));

        // 2. Direct numeric types
        assertThat(NumberConversions.toIntZero(123, null), is(123));
        assertThat(NumberConversions.toIntZero(456L, null), is(456));
        assertThat(NumberConversions.toIntZero(78.9, null), is(78)); // double truncated

        // 3. String representations of numbers
        assertThat(NumberConversions.toIntZero("55", null), is(55));
        assertThat(NumberConversions.toIntZero("-12", null), is(-12));

        // 4. Non‑numeric string should fall back to 0
        assertThat(NumberConversions.toIntZero("not a number", null), is(0));

        // 5. Boolean values – true => 1, false => 0 (as per typical conversion rules)
        assertThat(NumberConversions.toIntZero(Boolean.TRUE, null), is(1));
        assertThat(NumberConversions.toIntZero(Boolean.FALSE, null), is(0));

        // 6. Use a custom Converter for an unknown type
        class CustomType { }
        CustomType custom = new CustomType();

        // Mock a Converter that knows how to turn CustomType into Integer 42
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(custom, Integer.class)).thenReturn(42);

        // The method should delegate to the converter and return the converted value
        assertThat(NumberConversions.toIntZero(custom, mockConverter), is(42));

        // Verify that the mock was actually called
        Mockito.verify(mockConverter).convert(custom, Integer.class);

        // 7. If the converter returns null, the method should still return 0
        Mockito.when(mockConverter.convert(custom, Integer.class)).thenReturn(null);
        assertThat(NumberConversions.toIntZero(custom, mockConverter), is(0));
    }
}
