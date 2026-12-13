package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toClass_20_SBTest {

    @Test
    public void testToClass() {
        // Arrange – create a mock Converter that returns null Options (so the method falls back to the thread context ClassLoader)
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(null);

        // Positive case – a known class name should be resolved to the correct Class object
        Class<?> result = StringConversions.toClass("java.lang.String", converter);
        assertEquals(String.class, result);

        // Negative case – an unknown class name must cause IllegalArgumentException
        try {
            StringConversions.toClass("com.this.does.not.Exist", converter);
            fail("Expected IllegalArgumentException for unknown class name");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot convert String"));
            assertTrue(e.getMessage().contains("com.this.does.not.Exist"));
        }
    }
}
