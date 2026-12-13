package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class StringConversions_toByteBuffer_43_STest {

    @Test
    public void testToByteBuffer() {
        // 1. Convert a byte[] to ByteBuffer
        byte[] raw = new byte[] { 10, 20, 30, 40 };
        ByteBuffer fromArray = StringConversions.toByteBuffer(raw, (Converter) null);
        assertNotNull("ByteBuffer from byte[] should not be null", fromArray);
        byte[] roundTrip = new byte[fromArray.remaining()];
        fromArray.get(roundTrip);
        assertArrayEquals("ByteBuffer content must match original byte[]", raw, roundTrip);

        // 2. Pass an existing ByteBuffer – should be returned unchanged (same instance)
        ByteBuffer original = ByteBuffer.wrap(raw);
        ByteBuffer same = StringConversions.toByteBuffer(original, (Converter) null);
        assertSame("Passing a ByteBuffer should return the same instance", original, same);

        // 3. Convert a String (UTF‑8) to ByteBuffer
        String text = "hello world";
        ByteBuffer fromString = StringConversions.toByteBuffer(text, (Converter) null);
        assertNotNull("ByteBuffer from String should not be null", fromString);
        byte[] expected = text.getBytes(StandardCharsets.UTF_8);
        byte[] actual = new byte[fromString.remaining()];
        fromString.get(actual);
        assertArrayEquals("ByteBuffer content must match UTF‑8 bytes of the String", expected, actual);

        // 4. Null input should yield null output
        assertNull("Null input must produce null output", StringConversions.toByteBuffer(null, (Converter) null));
    }
}
