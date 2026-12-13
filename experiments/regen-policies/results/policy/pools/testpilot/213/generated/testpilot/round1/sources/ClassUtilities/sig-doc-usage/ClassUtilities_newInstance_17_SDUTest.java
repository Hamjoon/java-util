package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import static org.junit.Assert.*;

import static org.mockito.Mockito.*;

public class ClassUtilities_newInstance_17_SDUTest {

    // Simple class with multiple constructors to exercise ClassUtilities.newInstance
    public static class Sample {
        String text;
        int number;

        public Sample() {
            this("no-arg", -1);
        }

        public Sample(String text, int number) {
            this.text = text;
            this.number = number;
        }
    }

    @Test
    public void testNewInstance() {
        // -------------------------------------------------
        // 1) Instantiate using the two‑argument constructor
        // -------------------------------------------------
        Converter mockConverter = mock(Converter.class); // not used for this path
        List<Object> args = Arrays.asList("hello", 42);
        Object created = ClassUtilities.newInstance(mockConverter, Sample.class, args);
        assertNotNull("Instance should not be null", created);
        assertTrue("Instance should be of type Sample", created instanceof Sample);
        Sample sample = (Sample) created;
        assertEquals("hello", sample.text);
        assertEquals(42, sample.number);

        // -------------------------------------------------
        // 2) Instantiate with null argument collection → default ctor
        // -------------------------------------------------
        Object createdDefault = ClassUtilities.newInstance(mockConverter, Sample.class, (Collection<?>) null);
        assertNotNull("Default instance should not be null", createdDefault);
        assertTrue("Default instance should be of type Sample", createdDefault instanceof Sample);
        Sample defaultSample = (Sample) createdDefault;
        assertEquals("no-arg", defaultSample.text);
        assertEquals(-1, defaultSample.number);
    }
}
