package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.CAUSE;
import static com.cedarsoftware.util.convert.MapConversions.CAUSE_MESSAGE;
import static com.cedarsoftware.util.convert.MapConversions.CLASS;
import static com.cedarsoftware.util.convert.MapConversions.MESSAGE;
import static org.junit.Assert.*;

public class ThrowableConversionsTest {

    /** Helper to create a minimal Converter instance – the Converter is not used by the method under test. */
    private static Converter createConverter() {
        // ConverterOptions has a public no‑arg constructor according to the public API.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMapWithoutCause() {
        // Arrange
        RuntimeException ex = new RuntimeException("top level message");
        Converter converter = createConverter();

        // Act
        Map<String, Object> result = ThrowableConversions.toMap(ex, converter);

        // Assert – class and message must be present
        assertEquals("Map should contain exactly 2 entries", 2, result.size());
        assertEquals(RuntimeException.class.getName(), result.get(CLASS));
        assertEquals("top level message", result.get(MESSAGE));

        // No cause related entries should be present
        assertFalse("Map must not contain CAUSE key", result.containsKey(CAUSE));
        assertFalse("Map must not contain CAUSE_MESSAGE key", result.containsKey(CAUSE_MESSAGE));
        assertNull("CAUSE value should be null", result.get(CAUSE));
        assertNull("CAUSE_MESSAGE value should be null", result.get(CAUSE_MESSAGE));
    }

    @Test
    public void testToMapWithCause() {
        // Arrange
        IllegalArgumentException cause = new IllegalArgumentException("underlying cause");
        RuntimeException ex = new RuntimeException("top level", cause);
        Converter converter = createConverter();

        // Act
        Map<String, Object> result = ThrowableConversions.toMap(ex, converter);

        // Assert – all four keys must be present
        assertEquals("Map should contain exactly 4 entries", 4, result.size());

        assertEquals(RuntimeException.class.getName(), result.get(CLASS));
        assertEquals("top level", result.get(MESSAGE));

        assertEquals(IllegalArgumentException.class.getName(), result.get(CAUSE));
        assertEquals("underlying cause", result.get(CAUSE_MESSAGE));
    }

    @Test
    public void testInsertionOrderPreserved() {
        // Arrange
        IllegalStateException cause = new IllegalStateException("cause message");
        Exception ex = new Exception("main message", cause);
        Converter converter = createConverter();

        // Act
        Map<String, Object> result = ThrowableConversions.toMap(ex, converter);

        // Assert – verify iteration order matches the order of insertion in the source method
        Iterator<String> keyIter = result.keySet().iterator();
        List<String> expectedOrder = java.util.Arrays.asList(CLASS, MESSAGE, CAUSE, CAUSE_MESSAGE);
        for (String expectedKey : expectedOrder) {
            assertTrue("Expected more keys in iteration", keyIter.hasNext());
            assertEquals("Key order mismatch", expectedKey, keyIter.next());
        }
        assertFalse("No extra keys should remain", keyIter.hasNext());
    }

    @Test
    public void testNullMessageAndNullCause() {
        // Arrange
        Exception ex = new Exception(); // message == null, cause == null
        Converter converter = createConverter();

        // Act
        Map<String, Object> result = ThrowableConversions.toMap(ex, converter);

        // Assert
        assertEquals(2, result.size());
        assertEquals(Exception.class.getName(), result.get(CLASS));
        assertNull("Message should be null when Throwable has no message", result.get(MESSAGE));
        assertFalse(result.containsKey(CAUSE));
        assertFalse(result.containsKey(CAUSE_MESSAGE));
    }

    @Test
    public void testReturnedMapIsIndependent() {
        // Arrange
        RuntimeException ex1 = new RuntimeException("first");
        RuntimeException ex2 = new RuntimeException("second");
        Converter converter = createConverter();

        // Act
        Map<String, Object> map1 = ThrowableConversions.toMap(ex1, converter);
        Map<String, Object> map2 = ThrowableConversions.toMap(ex2, converter);

        // Mutate map1
        map1.put("extraKey", "extraValue");

        // Assert – map2 must remain unaffected
        assertFalse("map2 should not contain the extra key added to map1", map2.containsKey("extraKey"));
        assertEquals("map2 should still have exactly 2 entries", 2, map2.size());
    }
}
