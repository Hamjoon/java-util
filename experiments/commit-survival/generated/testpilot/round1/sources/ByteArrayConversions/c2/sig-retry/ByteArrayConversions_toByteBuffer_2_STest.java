package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ByteArrayConversions_toByteBuffer_2_STest {

    // A simple POJO used to force the fallback conversion path that relies on the supplied Converter.
    private static class Dummy { }

    @Test
    public void testToByteBuffer() {
        // --------------------------------------------------------------------
        // 1) Direct conversion from a byte[] – should return a ByteBuffer that
        //    wraps the original array (no copy).
        // --------------------------------------------------------------------
        byte[] raw = new byte[] { 10, 20, 30, 40 };
        ByteBuffer fromBytes = ByteArrayConversions.toByteBuffer(raw, null);
        assertNotNull("ByteBuffer from byte[] must not be null", fromBytes);
        assertEquals("ByteBuffer capacity must match source array length", raw.length, fromBytes.remaining());
        // Verify content
        for (byte b : raw) {
            assertEquals(b, fromBytes.get());
        }
        // Reset position for later reuse in assertions
        fromBytes.rewind();

        // --------------------------------------------------------------------
        // 2) Conversion from a String – should use StringUtilities.getBytes()
        //    (UTF‑8) and wrap the resulting byte array.
        // --------------------------------------------------------------------
        String text = "Hello, ByteArray!";
        ByteBuffer fromString = ByteArrayConversions.toByteBuffer(text, null);
        assertNotNull("ByteBuffer from String must not be null", fromString);
        // StringUtilities.getBytes requires the charset name as the second argument.
        byte[] expectedStringBytes = StringUtilities.getBytes(text, "UTF-8");
        assertArrayEquals("ByteBuffer content must equal String bytes",
                expectedStringBytes,
                toByteArray(fromString));

        // --------------------------------------------------------------------
        // 3) Conversion of an unsupported type – the method should delegate to
        //    the supplied Converter. We mock a Converter that returns a known
        //    ByteBuffer for our Dummy instance.
        // --------------------------------------------------------------------
        Dummy dummy = new Dummy();
        ByteBuffer dummyResult = ByteBuffer.wrap(new byte[] { 99, 88 });
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(dummy, ByteBuffer.class)).thenReturn(dummyResult);

        ByteBuffer fromDummy = ByteArrayConversions.toByteBuffer(dummy, mockConverter);
        assertNotNull("ByteBuffer from Dummy must not be null", fromDummy);
        assertSame("Converter's result must be returned unchanged", dummyResult, fromDummy);
    }

    // Helper to extract the remaining bytes from a ByteBuffer without altering its position.
    private static byte[] toByteArray(ByteBuffer buffer) {
        ByteBuffer dup = buffer.duplicate(); // keep original position intact
        byte[] arr = new byte[dup.remaining()];
        dup.get(arr);
        return arr;
    }
}
