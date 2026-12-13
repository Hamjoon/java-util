package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toShort(Object, Converter)}.
 */
public class CharacterConversions_toShort_4_STest {

    @Test
    public void testToShort() {
        // Arrange – a mock Converter that will be used for types that CharacterConversions does not handle directly.
        Converter mockConverter = Mockito.mock(Converter.class);
        // For any conversion request that reaches the mock, return the sentinel value 555.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Short.class))).thenReturn((short) 555);

        // 1. Character – should be converted to its Unicode code point.
        short fromChar = CharacterConversions.toShort('A', mockConverter);
        assertThat("Character 'A' should become 65", fromChar, is((short) 65));

        // 2. Number (Integer) – should use Number.shortValue().
        short fromInt = CharacterConversions.toShort(Integer.valueOf(123), mockConverter);
        assertThat("Integer 123 should become 123", fromInt, is((short) 123));

        // 3. String that can be parsed as a number.
        short fromString = CharacterConversions.toShort("456", mockConverter);
        assertThat("String \"456\" should become 456", fromString, is((short) 456));

        // 4. Boolean true – conventionally maps to 1, false to 0.
        short fromTrue = CharacterConversions.toShort(Boolean.TRUE, mockConverter);
        assertThat("Boolean true should become 1", fromTrue, is((short) 1));

        short fromFalse = CharacterConversions.toShort(Boolean.FALSE, mockConverter);
        assertThat("Boolean false should become 0", fromFalse, is((short) 0));

        // 5. Null – should be treated as zero.
        short fromNull = CharacterConversions.toShort(null, mockConverter);
        assertThat("null should become 0", fromNull, is((short) 0));

        // 6. Unhandled type – the mock Converter should be invoked and its result returned.
        Object unknown = new Object();
        short fromUnknown = CharacterConversions.toShort(unknown, mockConverter);
        assertThat("Unrecognized type should be delegated to Converter", fromUnknown, is((short) 555));

        // Verify that the mock Converter was indeed called for the unhandled type.
        Mockito.verify(mockConverter).convert(unknown, Short.class);
    }
}
