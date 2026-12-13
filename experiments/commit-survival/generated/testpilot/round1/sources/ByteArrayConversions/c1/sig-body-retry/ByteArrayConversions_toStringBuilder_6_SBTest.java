package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayConversions_toStringBuilder_6_SBTest {

    /**
     * Verify that {@code ByteArrayConversions.toStringBuilder(Object, Converter)} returns a
     * {@link StringBuilder} whose content is exactly the same as the string produced by
     * {@code ByteArrayConversions.toString(Object, Converter)} for the same arguments.
     */
    @Test
    public void testToStringBuilder() {
        // Arrange – a simple byte array and a deterministic Converter implementation
        final byte[] source = new byte[] { 10, 20, 30 };

        // Use the library's default Converter (no custom behaviour required)
        Converter converter = new Converter();

        // Act – obtain the StringBuilder and the raw String using the same inputs
        StringBuilder sbResult = ByteArrayConversions.toStringBuilder(source, converter);
        String   strResult = ByteArrayConversions.toString(source, converter);

        // Assert – the StringBuilder's content must match the raw String
        assertEquals("StringBuilder content should equal the result of toString()", strResult, sbResult.toString());

        // Additionally, verify the exact expected representation for our test data
        String expected = "byte[10,20,30]";
        assertEquals("The conversion result should match the expected format", expected, strResult);
    }
}
