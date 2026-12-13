package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.io.IOException;

public class FastByteArrayOutputStream_toByteArray_5_SBTest {

    @Test
    public void testToByteArray() throws IOException {
        // Arrange: create a stream and write a known byte sequence
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] firstChunk = new byte[] {1, 2, 3, 4, 5};
        baos.write(firstChunk, 0, firstChunk.length);

        // Act: obtain a copy of the internal buffer
        byte[] snapshot1 = baos.toByteArray();

        // Assert: the snapshot matches what was written
        assertArrayEquals("Initial toByteArray should match written data", firstChunk, snapshot1);

        // Mutate the returned array and verify it does NOT affect the stream's internal state
        snapshot1[0] = 99;
        byte[] snapshot2 = baos.toByteArray();
        assertEquals("Modification of returned array must not affect stream", 1, snapshot2[0]);

        // Write additional data and verify the new snapshot reflects the full content
        byte[] secondChunk = new byte[] {6, 7};
        baos.write(secondChunk);
        byte[] combined = baos.toByteArray();
        byte[] expected = new byte[] {1, 2, 3, 4, 5, 6, 7};
        assertArrayEquals("After additional write, toByteArray should contain all bytes", expected, combined);
    }
}
