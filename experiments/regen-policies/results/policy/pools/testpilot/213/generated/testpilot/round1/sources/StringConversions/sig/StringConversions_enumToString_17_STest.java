package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#enumToString(Object, Converter)}.
 */
public class StringConversions_enumToString_17_STest {

    private enum TestEnum { ONE, TWO }

    @Test
    public void testEnumToString() {
        // Arrange – a mock Converter (not used by the implementation but required by the signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert an enum constant
        String enumResult = StringConversions.enumToString(TestEnum.ONE, mockConverter);

        // Assert – the enum name is returned
        assertEquals("ONE", enumResult);

        // Act & Assert – null source yields null result
        assertNull(StringConversions.enumToString(null, null));

        // Act & Assert – non‑enum source yields null result (the method is expected to ignore unsupported types)
        assertNull(StringConversions.enumToString("not an enum", null));
    }
}
