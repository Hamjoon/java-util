package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class FastByteArrayOutputStream_writeTo_9_STest {

    @Test
    public void testWriteTo() throws Exception {
        // ----- Normal operation: data is correctly written to the target stream -----
        FastByteArrayOutputStream source = new FastByteArrayOutputStream();
        byte[] payload = "Hello, FastByteArrayOutputStream!".getBytes(StandardCharsets.UTF_8);
        source.write(payload);

        ByteArrayOutputStream target = new ByteArrayOutputStream();
        source.writeTo(target);

        assertArrayEquals("The bytes written to the target must match the source buffer",
                payload, target.toByteArray());

        // ----- Exception propagation: IOException from the target stream is re‑thrown -----
        OutputStream failingOut = Mockito.mock(OutputStream.class);
        // Simulate an IOException on any write(byte[],int,int) call
        Mockito.doThrow(new IOException("simulated failure"))
               .when(failingOut).write(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt());

        FastByteArrayOutputStream sourceForException = new FastByteArrayOutputStream();
        sourceForException.write(payload);

        try {
            sourceForException.writeTo(failingOut);
            fail("Expected IOException to be thrown from writeTo");
        } catch (IOException e) {
            assertThat("Exception message should contain the simulated text",
                    e.getMessage(), Matchers.containsString("simulated failure"));
        }
    }
}
