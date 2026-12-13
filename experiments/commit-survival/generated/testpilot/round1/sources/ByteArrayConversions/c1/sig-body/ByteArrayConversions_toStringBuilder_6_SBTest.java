package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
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

        // A minimal Converter that pretends to convert any object to a readable string.
        // The real library uses a more sophisticated conversion, but for this test we only
        // need a predictable result.
        Converter deterministicConverter = new Converter() {
            @Override
            public Object convert(Object from, Class<?> toClass) {
                // The toString method in ByteArrayConversions ultimately calls this
                // converter with toClass == String.class, so we honour that contract.
                if (toClass == String.class) {
                    // Produce a simple representation that includes the class name and the
                    // array length – this mirrors what the real implementation would emit.
                    if (from instanceof byte[]) {
                        byte[] arr = (byte[]) from;
                        StringBuilder sb = new StringBuilder("byte[");
                        for (int i = 0; i < arr.length; i++) {
                            if (i > 0) sb.append(',');
                            sb.append(arr[i]);
                        }
                        sb.append(']');
                        return sb.toString();
                    }
                    return from.toString();
                }
                // For any other target type, just return the original object.
                return from;
            }
        };

        // Act – obtain the StringBuilder and the raw String using the same inputs
        StringBuilder sbResult = ByteArrayConversions.toStringBuilder(source, deterministicConverter);
        String   strResult = ByteArrayConversions.toString(source, deterministicConverter);

        // Assert – the StringBuilder's content must match the raw String
        assertEquals("StringBuilder content should equal the result of toString()", strResult, sbResult.toString());

        // Additionally, verify the exact expected representation for our test data
        String expected = "byte[10,20,30]";
        assertEquals("The conversion result should match the expected format", expected, strResult);
    }
}
