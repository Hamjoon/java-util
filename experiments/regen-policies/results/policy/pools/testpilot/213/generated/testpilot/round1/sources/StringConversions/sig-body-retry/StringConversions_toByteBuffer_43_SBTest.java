package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class StringConversions_toByteBuffer_43_SBTest {

    @Test
    public void testToByteBuffer() {
        // Arrange – a simple String that will be converted to a ByteBuffer
        String input = "Hello, World!";

        // Act – invoke the method under test using a non‑null Converter.
        // The Converter implementation only needs to provide getOptions(); the
        // conversion logic in StringConversions does not depend on any other
        // behaviour for this test.
        Converter dummyConverter = new Converter() {
            @Override
            public Map<String, Object> getOptions() {
                return Collections.emptyMap();
            }

            // The remaining methods of the Converter interface are not required
            // for this particular test, so they are given default (no‑op) implementations.
            @Override public Object convert(Object source, Class<?> targetClass) { return null; }
            @Override public <T> T convert(Object source, Class<T> targetClass, Map<String, Object> options) { return null; }
            @Override public void register(Class<?> sourceClass, Class<?> targetClass, ConverterFunction function) {}
            @Override public void unregister(Class<?> sourceClass, Class<?> targetClass) {}
        };

        ByteBuffer buffer = StringConversions.toByteBuffer(input, dummyConverter);

        // Assert – the buffer must not be null
        assertNotNull("ByteBuffer should not be null", buffer);

        // The expected byte representation of the input string (UTF‑8)
        byte[] expected = input.getBytes(StandardCharsets.UTF_8);

        // The buffer returned by toByteBuffer is a wrapper around the byte array,
        // therefore its backing array must be exactly the expected array.
        assertArrayEquals("ByteBuffer backing array should match expected bytes", expected, buffer.array());

        // The buffer's position should start at 0 and its limit should equal the length of the array.
        assertEquals("Buffer position should be 0", 0, buffer.position());
        assertEquals("Buffer limit should equal the length of the byte array", expected.length, buffer.limit());

        // Consuming the buffer should yield the same bytes.
        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);
        assertArrayEquals("Consumed bytes should match expected bytes", expected, actual);
    }
}
