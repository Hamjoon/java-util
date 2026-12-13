package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.ArrayUtilities;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toString(Object, Converter)}.
 */
public class CharBufferConversions_toString_4_SUTest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter that will be used for non‑char‑buffer types
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObj = new Object();
        Mockito.when(mockConverter.convert(customObj, String.class)).thenReturn("converted");

        // 1. Null input – the current implementation throws NPE, so we assert that.
        try {
            CharBufferConversions.toString(null, mockConverter);
            fail("Expected NullPointerException for null source");
        } catch (NullPointerException ignored) {
            // expected behaviour
        }

        // 2. A plain String should be returned unchanged (no conversion)
        String plain = "plain string";
        assertSame("String input should be returned unchanged",
                plain,
                CharBufferConversions.toString(plain, mockConverter));

        // 3. A CharSequence implementation (StringBuilder) should be converted via toString()
        StringBuilder sb = new StringBuilder("builder content");
        assertEquals("StringBuilder should be converted via its toString()",
                "builder content",
                CharBufferConversions.toString(sb, mockConverter));

        // 4. A char[] should be turned into a String (uses ArrayUtilities internally)
        char[] chars = new char[] {'J', 'U', 'N', 'I', 'T'};
        assertEquals("char[] should be converted to a String",
                "JUNIT",
                CharBufferConversions.toString(chars, mockConverter));

        // 5. Any other object should be delegated to the supplied Converter
        assertEquals("Custom object should be delegated to the Converter",
                "converted",
                CharBufferConversions.toString(customObj, mockConverter));

        // Verify that the mock Converter was only invoked for the custom object
        Mockito.verify(mockConverter, Mockito.times(1)).convert(customObj, String.class);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
