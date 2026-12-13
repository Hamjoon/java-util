// Use this package and copy the imports your test needs.
package com.cedarsoftware.util;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FastByteArrayOutputStream_writeBytes_3_STest {

    @Test
    public void testWriteBytes() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();

        // Write an initial byte array and verify contents and size.
        byte[] first = new byte[] {1, 2, 3, 4, 5};
        baos.writeBytes(first);
        assertEquals("Size after first write", first.length, baos.size());
        assertArrayEquals("Content after first write", first, baos.toByteArray());

        // Append a second byte array and verify that the data is concatenated correctly.
        byte[] second = new byte[] {6, 7};
        baos.writeBytes(second);
        byte[] combined = new byte[] {1, 2, 3, 4, 5, 6, 7};
        assertEquals("Size after second write", combined.length, baos.size());
        assertArrayEquals("Content after second write", combined, baos.toByteArray());

        // Verify that passing a null argument results in a NullPointerException.
        try {
            baos.writeBytes(null);
            fail("Expected NullPointerException when writing null byte array");
        } catch (NullPointerException expected) {
            // Expected exception – test passes.
        }
    }
}
