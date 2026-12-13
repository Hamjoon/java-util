package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ThrowableConversions#toMap(Object, Converter)}.
 */
public class ThrowableConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Create a throwable with a cause to exercise the recursive conversion.
        IllegalArgumentException cause = new IllegalArgumentException("inner cause");
        RuntimeException top = new RuntimeException("top level message", cause);

        // A very small Converter implementation that simply returns the supplied object
        // when the target type is assignable from the object's class. This is enough for
        // the internal recursive call that converts the cause to a map.
        Converter identityConverter = new Converter() {
            @Override
            @SuppressWarnings("unchecked")
            public <T> T convert(Object from, Class<T> toClass) {
                if (toClass.isInstance(from)) {
                    return (T) from;
                }
                // For the purpose of this test we let the conversion fall back to the
                // default implementation inside ThrowableConversions (which will be
                // invoked when the object is a Throwable).
                return null;
            }
        };

        // Invoke the method under test.
        Object result = ThrowableConversions.toMap(top, identityConverter);

        // Verify the result is a CompactLinkedMap.
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);
        CompactLinkedMap map = (CompactLinkedMap) result;

        // Basic fields for the top‑level exception.
        assertEquals("Class name should match", top.getClass().getName(), map.get("class"));
        assertEquals("Message should match", "top level message", map.get("message"));
        assertThat("Stack trace should be an array", map.get("stackTrace"), Matchers.instanceOf(Object[].class));

        // The cause should itself be represented as a map.
        Object causeObj = map.get("cause");
        assertTrue("Cause should be a CompactLinkedMap", causeObj instanceof CompactLinkedMap);
        CompactLinkedMap causeMap = (CompactLinkedMap) causeObj;

        // Verify fields of the cause map.
        assertEquals("Cause class name should match", cause.getClass().getName(), causeMap.get("class"));
        assertEquals("Cause message should match", "inner cause", causeMap.get("message"));
        assertThat("Cause stack trace should be an array", causeMap.get("stackTrace"), Matchers.instanceOf(Object[].class));
    }
}
