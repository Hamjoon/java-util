package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FastByteArrayInputStream_close_8_STest {

    @Test
    public void testClose() throws Exception {
        // arrange – a simple byte array source
        byte[] data = "hello".getBytes("UTF-8");
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        // act – read one byte to prove the stream works before closing
        assertEquals('h', in.read());

        // act – close the stream
        in.close();

        // assert – subsequent read operations must indicate end‑of‑stream (no IOException is thrown)
        assertEquals("Read after close should return -1 (EOF)", -1, in.read());

        // assert – subsequent available() should return 0 (no bytes available)
        assertEquals("Available after close should be 0", 0, in.available());

        // assert – internal buffer reference is cleared (implementation detail)
        Field bufField = FastByteArrayInputStream.class.getDeclaredField("buf");
        bufField.setAccessible(true);
        assertNull("Internal buffer should be cleared after close()", bufField.get(in));

        // assert – calling close again is safe and does not throw
        in.close(); // should be a no‑op / idempotent
    }
}
