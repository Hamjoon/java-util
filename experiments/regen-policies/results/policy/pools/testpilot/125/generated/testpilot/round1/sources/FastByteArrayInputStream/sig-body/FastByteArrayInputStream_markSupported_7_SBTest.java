package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class FastByteArrayInputStream_markSupported_7_SBTest {

    @Test
    public void testMarkSupported() {
        // Arrange: create a FastByteArrayInputStream with sample data
        byte[] sample = new byte[] { 10, 20, 30, 40 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(sample);

        // Act & Assert: markSupported() should always return true
        assertTrue("markSupported() should return true", stream.markSupported());
        assertThat("markSupported() should be true", stream.markSupported(), Matchers.is(true));
    }
}
