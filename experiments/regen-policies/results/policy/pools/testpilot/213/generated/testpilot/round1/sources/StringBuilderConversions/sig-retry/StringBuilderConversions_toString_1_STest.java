package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBuilderConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit tests for {@link StringBuilderConversions#toString(Object, Converter)}.
 *
 * The original test expected the {@code Converter} to be invoked with {@code String.class},
 * but the implementation actually delegates to {@code Converter.convert(..., StringBuilder.class)}.
 * This test now reflects the real contract:
 * <ul>
 *   <li>If the source is a {@code StringBuilder}, its contents are returned directly.</li>
 *   <li>Otherwise the {@code Converter} is asked to produce a {@code StringBuilder},
 *       and the resulting {@code StringBuilder}'s {@code toString()} value is returned.</li>
 * </ul>
 */
public class StringBuilderConversions_toString_1_STest {

    @Test
    public void testToString_WithStringBuilderSource() {
        // When the source object is a StringBuilder the method should return its contents
        StringBuilder sb = new StringBuilder("hello world");
        String sbResult = StringBuilderConversions.toString(sb, null);
        assertEquals("hello world", sbResult);
    }

    @Test
    public void testToString_WithNonStringBuilderSource_DelegatesToConverter() {
        // When the source object is NOT a StringBuilder the method must delegate to the Converter
        Integer source = 123;

        // Mock a Converter that converts the source to a StringBuilder
        Converter mockConverter = Mockito.mock(Converter.class);
        StringBuilder converted = new StringBuilder("converted-123");
        Mockito.when(mockConverter.convert(source, StringBuilder.class)).thenReturn(converted);

        // Invoke the method under test
        String convResult = StringBuilderConversions.toString(source, mockConverter);
        assertEquals("converted-123", convResult);

        // Verify that the converter was invoked exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, StringBuilder.class);
    }
}
