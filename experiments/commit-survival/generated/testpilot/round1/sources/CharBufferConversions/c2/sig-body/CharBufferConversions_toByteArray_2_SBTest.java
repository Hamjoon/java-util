package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import org.junit.Test;
import org.mockito.ArgumentMatcher;
import org.mockito.Mockito;

import java.nio.ByteBuffer;

import static org.junit.Assert.assertArrayEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests the {@code CharBufferConversions.toByteArray(Object, Converter)} method.
 * The method delegates to {@code ByteBufferConversions.toByteArray(ByteBuffer, Converter)}.
 * By mocking the {@code Converter} we can verify that the delegation occurs correctly
 * and that the returned byte array is exactly what the mock supplies.
 */
public class CharBufferConversions_toByteArray_2_SBTest {

    @Test
    public void testToByteArray() {
        // Arrange: a mock Converter that returns a known byte array for any ByteBuffer conversion.
        Converter mockConverter = Mockito.mock(Converter.class);
        byte[] expected = new byte[] { 10, 20, 30, 40 };
        Mockito.when(mockConverter.convert(any(), eq(byte[].class))).thenReturn(expected);

        // Act: invoke the method under test with a simple CharSequence.
        Object input = "sample text";
        byte[] actual = CharBufferConversions.toByteArray(input, mockConverter);

        // Assert: the result must be the exact array supplied by the mock.
        assertArrayEquals("The byte array returned by toByteArray should match the mock's output",
                expected, actual);

        // Verify that the mock's convert method was called with a ByteBuffer argument.
        Mockito.verify(mockConverter).convert(Mockito.argThat(new ArgumentMatcher<Object>() {
            @Override
            public boolean matches(Object argument) {
                return argument instanceof ByteBuffer;
            }

            @Override
            public String toString() {
                return "ByteBuffer argument";
            }
        }), eq(byte[].class));
    }
}
