package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.regex.Pattern;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toPattern(Object, Converter)}.
 */
public class StringConversions_toPattern_48_STest {

    @Test
    public void testToPattern() {
        // Create a mock Converter – the implementation of toPattern should not need to call it
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should throw a NullPointerException (the method does not accept null)
        assertThrows("Null source must throw NPE", NullPointerException.class,
                () -> StringConversions.toPattern(null, mockConverter));

        // 2. Input already a Pattern should be returned unchanged
        Pattern original = Pattern.compile("abc.*");
        Pattern fromPattern = StringConversions.toPattern(original, mockConverter);
        assertSame("When source is a Pattern the same instance must be returned", original, fromPattern);

        // 3. Convert a plain String to a Pattern
        String regex = "^\\d{3}-\\d{2}-\\d{4}$";
        Pattern fromString = StringConversions.toPattern(regex, mockConverter);
        assertNotNull("Pattern created from String must not be null", fromString);
        assertEquals("Pattern source string must match the original", regex, fromString.pattern());

        // 4. Convert a CharSequence (StringBuilder) to a Pattern
        StringBuilder sb = new StringBuilder("[a-z]+");
        Pattern fromCharSeq = StringConversions.toPattern(sb, mockConverter);
        assertNotNull("Pattern created from CharSequence must not be null", fromCharSeq);
        assertEquals("Pattern source must equal CharSequence content", sb.toString(), fromCharSeq.pattern());

        // Verify that the mock converter was never used – toPattern should handle these types itself
        Mockito.verifyNoInteractions(mockConverter);
    }
}
