package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ThrowableConversionsTest {

    /**
     * List of public (or package‑visible) methods in {@link ThrowableConversions}.
     *
     * <pre>
     * static Map<String, Object> toMap(Object from, Converter converter)
     * </pre>
     *
     * The method converts a {@link Throwable} into a {@link Map} containing
     * the class name, message and, when present, the cause class name and cause message.
     */

    // ----------------------------------------------------------------------
    // Basic functional tests
    // ----------------------------------------------------------------------

    @Test
    public void testToMap_WithMessageOnly() {
        // Arrange
        Exception ex = new Exception("simple message");
        Converter conv = new Converter(new ConverterOptions());

        // Act
        Map<String, Object> map = ThrowableConversions.toMap(ex, conv);

        // Assert
        assertNotNull(map);
        assertEquals(2, map.size());
        assertThat(map, hasKey(MapConversions.CLASS));
        assertThat(map, hasKey(MapConversions.MESSAGE));
        assertEquals(Exception.class.getName(), map.get(MapConversions.CLASS));
        assertEquals("simple message", map.get(MapConversions.MESSAGE));
        assertFalse(map.containsKey(MapConversions.CAUSE));
        assertFalse(map.containsKey(MapConversions.CAUSE_MESSAGE));
    }

    @Test
    public void testToMap_WithCauseAndCauseMessage() {
        // Arrange
        IllegalArgumentException cause = new IllegalArgumentException("cause msg");
        RuntimeException ex = new RuntimeException("wrapper", cause);
        Converter conv = new Converter(new ConverterOptions());

        // Act
        Map<String, Object> map = ThrowableConversions.toMap(ex, conv);

        // Assert
        assertNotNull(map);
        assertEquals(4, map.size());
        assertEquals(RuntimeException.class.getName(), map.get(MapConversions.CLASS));
        assertEquals("wrapper", map.get(MapConversions.MESSAGE));
        assertEquals(IllegalArgumentException.class.getName(), map.get(MapConversions.CAUSE));
        assertEquals("cause msg", map.get(MapConversions.CAUSE_MESSAGE));
    }

    @Test
    public void testToMap_WithCauseButNullCauseMessage() {
        // Arrange
        NullPointerException cause = new NullPointerException(); // message is null
        Exception ex = new Exception("top level", cause);
        Converter conv = new Converter(new ConverterOptions());

        // Act
        Map<String, Object> map = ThrowableConversions.toMap(ex, conv);

        // Assert
        assertNotNull(map);
        assertEquals(4, map.size());
        assertEquals(Exception.class.getName(), map.get(MapConversions.CLASS));
        assertEquals("top level", map.get(MapConversions.MESSAGE));
        assertEquals(NullPointerException.class.getName(), map.get(MapConversions.CAUSE));
        assertNull(map.get(MapConversions.CAUSE_MESSAGE));
    }

    @Test
    public void testToMap_WithNullMessage() {
        // Arrange
        Exception ex = new Exception((String) null);
        Converter conv = new Converter(new ConverterOptions());

        // Act
        Map<String, Object> map = ThrowableConversions.toMap(ex, conv);

        // Assert
        assertNotNull(map);
        assertEquals(2, map.size());
        assertEquals(Exception.class.getName(), map.get(MapConversions.CLASS));
        assertNull(map.get(MapConversions.MESSAGE));
    }

    // ----------------------------------------------------------------------
    // Edge‑case / exception handling tests
    // ----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToMap_NullThrowableThrowsNPE() {
        // Arrange
        Converter conv = new Converter(new ConverterOptions());

        // Act
        ThrowableConversions.toMap(null, conv);
        // Expect NPE because the method dereferences the casted Throwable
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_NonThrowableObjectThrowsClassCastException() {
        // Arrange
        Object notThrowable = new Object();
        Converter conv = new Converter(new ConverterOptions());

        // Act
        ThrowableConversions.toMap(notThrowable, conv);
        // Expect ClassCastException from the explicit cast inside the method
    }

    @Test
    public void testToMap_ConverterArgumentIsIgnored() {
        // Arrange
        Exception ex = new Exception("msg");
        // Pass a null converter – method does not use it
        Converter nullConv = null;

        // Act
        Map<String, Object> map = ThrowableConversions.toMap(ex, nullConv);

        // Assert
        assertNotNull(map);
        assertEquals(2, map.size());
        assertEquals(Exception.class.getName(), map.get(MapConversions.CLASS));
        assertEquals("msg", map.get(MapConversions.MESSAGE));
    }
}
