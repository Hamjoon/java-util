package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FastByteArrayOutputStream_toByteArray_5_SBTest {

    @Test
    public void testToByteArray() throws Exception {
        // Arrange: create a stream and write a known sequence of bytes
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] firstChunk = new byte[] {1, 2, 3, 4, 5};
        baos.write(firstChunk, 0, firstChunk.length);

        // Act: obtain a copy of the internal buffer
        byte[] copy1 = baos.toByteArray();

        // Assert: the returned array matches what was written
        assertArrayEquals("Initial toByteArray should match written data", firstChunk, copy1);

        // Modify the returned array and ensure it does NOT affect the stream's internal state
        copy1[0] = 99;
        byte[] copy2 = baos.toByteArray();
        assertEquals("Stream should remain unchanged after external modification of returned array",
                     1, copy2[0]);

        // Write additional bytes and verify the new snapshot reflects the added data
        byte[] secondChunk = new byte[] {6, 7};
        baos.write(secondChunk, 0, secondChunk.length);
        byte[] copy3 = baos.toByteArray();
        byte[] expected = new byte[] {1, 2, 3, 4, 5, 6, 7};
        assertArrayEquals("toByteArray after additional writes should include all data", expected, copy3);
    }
}
