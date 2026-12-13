package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

import static org.junit.Assert.*;

public class ByteBufferConversions_toMap_8_SBTest {

    @Test
    public void testToMap() {
        // ---------- Array‑backed ByteBuffer ----------
        byte[] data = "Hello World".getBytes(StandardCharsets.UTF_8);
        ByteBuffer arrayBuf = ByteBuffer.wrap(data);
        // create a slice: position 2, limit length‑2  (bytes "llo Wor")
        arrayBuf.position(2);
        arrayBuf.limit(data.length - 2);

        // expected Base64 of the slice
        int offset = arrayBuf.arrayOffset() + arrayBuf.position();
        int length = arrayBuf.remaining();
        byte[] slice = new byte[length];
        System.arraycopy(data, offset, slice, 0, length);
        String expectedArrayEncoded = Base64.getEncoder().encodeToString(slice);

        // invoke the method under test
        Map<?, ?> arrayMap = ByteBufferConversions.toMap(arrayBuf, null);

        // assertions
        assertEquals(1, arrayMap.size());
        assertEquals(expectedArrayEncoded, arrayMap.get(ByteBufferConversions.VALUE));

        // ---------- Direct (non‑array) ByteBuffer ----------
        ByteBuffer directBuf = ByteBuffer.allocateDirect(data.length);
        directBuf.put(data);
        directBuf.flip();               // position = 0, limit = data.length
        directBuf.position(3);          // create a different slice
        directBuf.limit(data.length - 1);

        // capture expected encoding *before* the call (method must not alter position)
        int originalPos = directBuf.position();
        int remaining = directBuf.remaining();
        byte[] tmp = new byte[remaining];
        ByteBuffer dup = directBuf.duplicate(); // duplicate so we can read without side‑effects
        dup.get(tmp);
        String expectedDirectEncoded = Base64.getEncoder().encodeToString(tmp);

        // invoke the method under test
        Map<?, ?> directMap = ByteBufferConversions.toMap(directBuf, null);

        // assertions
        assertEquals(1, directMap.size());
        assertEquals(expectedDirectEncoded, directMap.get(ByteBufferConversions.VALUE));
        // ensure the original position was restored
        assertEquals(originalPos, directBuf.position());
    }
}
