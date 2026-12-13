package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConcurrentList_get_8_SUTest {

    @Test
    public void testGet() {
        // Create a ConcurrentList and populate it
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Verify normal retrieval
        assertEquals("alpha", list.get(0));
        assertEquals("beta",  list.get(1));
        assertEquals("gamma", list.get(2));

        // Verify that the list reflects updates made after initial adds
        list.add("delta");
        assertEquals("delta", list.get(3));

        // Verify that get throws IndexOutOfBoundsException for negative index
        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Verify that get throws IndexOutOfBoundsException for index equal to size
        try {
            list.get(list.size());
            fail("Expected IndexOutOfBoundsException for index equal to size");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Verify that get throws IndexOutOfBoundsException for index greater than size
        try {
            list.get(100);
            fail("Expected IndexOutOfBoundsException for index far beyond size");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Additional sanity check using Hamcrest matcher
        assertThat(list.get(1), Matchers.is("beta"));
    }
}
