package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toString(Object, Converter)}.
 */
public class StringConversions_toString_44_SBTest {

    // A simple POJO with a custom toString implementation.
    private static class CustomObject {
        private final String value;

        CustomObject(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "Custom:" + value;
        }
    }

    @Test
    public void testToString() {
        // 1. Null input should return null regardless of the converter.
        assertNull("Null source must produce null result",
                StringConversions.toString(null, Mockito.mock(Converter.class)));

        // 2. Standard objects use their own toString implementation.
        Integer intObj = 42;
        String intResult = StringConversions.toString(intObj, Mockito.mock(Converter.class));
        assertEquals("Integer toString should be its numeric representation", "42", intResult);

        // 3. Custom object with overridden toString.
        CustomObject custom = new CustomObject("hello");
        String customResult = StringConversions.toString(custom, Mockito.mock(Converter.class));
        assertEquals("CustomObject toString should be used", "Custom:hello", customResult);

        // 4. Verify that the Converter argument is never consulted.
        // Create a mock Converter that would throw if any method is called.
        Converter mockConverter = Mockito.mock(Converter.class);
        // No stubbing needed; if the method were called, Mockito would record an interaction.
        String result = StringConversions.toString("test", mockConverter);
        assertEquals("Direct string should be returned unchanged", "test", result);
        // Ensure no interactions with the mock (i.e., the converter was ignored).
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
