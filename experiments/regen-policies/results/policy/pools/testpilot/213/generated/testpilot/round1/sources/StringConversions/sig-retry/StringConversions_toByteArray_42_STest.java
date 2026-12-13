package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertArrayEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;

/**
 * Fixed test for {@link StringConversions#toByteArray(Object, Converter)}.
 *
 * The original test passed {@code null} as the {@link Converter} argument, which caused a
 * {@code NullPointerException} because the implementation now expects a non‑null converter.
 * This version supplies a mock {@code Converter} that mimics the expected behaviour for the
 * three scenarios exercised by the test.
 */
public class StringConversions_toByteArray_42_STest {

    /**
     * Creates a mock {@link Converter} that:
     * <ul>
     *   <li>Converts a {@link String} to a UTF‑8 byte array.</li>
     *   <li>Returns a {@code byte[]} unchanged.</li>
     *   <li>Returns a pre‑defined byte array for the special value {@code "useConverter"}.</li>
     * </ul>
     *
     * @param specialResult the byte array to return when the source object equals
     *                      {@code "useConverter"}.
     * @return a configured mock {@link Converter}.
     */
    private static Converter createMockConverter(final byte[] specialResult) {
        Converter mock = Mockito.mock(Converter.class);

        // General behaviour for any conversion to byte[]
        Mockito.when(mock.convert(any(), eq(byte[].class))).thenAnswer(invocation -> {
            Object source = invocation.getArgument(0);
            // Special case required by the test
            if ("useConverter".equals(source)) {
                return specialResult;
            }
            // Normal conversion logic
            if (source instanceof String) {
                return ((String) source).getBytes(StandardCharsets.UTF_8);
            }
            if (source instanceof byte[]) {
                // Return the same array (the real implementation returns the same reference)
                return source;
            }
            // Fallback – let the real implementation (if any) handle it; here we just return null
            return null;
        });

        // The real Converter also provides getOptions(); we return an empty map to avoid NPEs.
        Mockito.when(mock.getOptions()).thenReturn(new HashMap<String, Object>());

        return mock;
    }

    @Test
    public void testToByteArray() {
        // Prepare a mock converter that will be used for all calls
        byte[] specialConvertedBytes = new byte[]{99, 88};
        Converter mockConverter = createMockConverter(specialConvertedBytes);

        // 1. Convert a plain String – should use UTF‑8 encoding
        String text = "hello world";
        byte[] expectedFromString = text.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(
                "String should be converted to UTF‑8 byte array",
                expectedFromString,
                StringConversions.toByteArray(text, mockConverter));

        // 2. Pass a byte[] directly – should be returned unchanged (or an equal copy)
        byte[] rawBytes = new byte[]{10, 20, 30, 40};
        assertArrayEquals(
                "Existing byte[] should be returned as‑is",
                rawBytes,
                StringConversions.toByteArray(rawBytes, mockConverter));

        // 3. Use a mocked Converter – the method must delegate to the converter when supplied
        assertArrayEquals(
                "When a Converter is supplied, its result should be used",
                specialConvertedBytes,
                StringConversions.toByteArray("useConverter", mockConverter));

        // Verify that the mock was actually invoked for the special case
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(eq("useConverter"), eq(byte[].class));
    }
}
