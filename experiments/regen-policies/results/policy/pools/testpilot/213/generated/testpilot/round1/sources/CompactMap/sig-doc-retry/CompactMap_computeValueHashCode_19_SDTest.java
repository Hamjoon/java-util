package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;

/**
 * Tests for the protected {@code computeValueHashCode(Object)} method of {@link CompactMap}.
 * The method is exercised via a concrete subclass that exposes the functionality.
 */
public class CompactMap_computeValueHashCode_19_SDTest {

    /**
     * Simple subclass that makes the protected method public for testing.
     */
    private static class TestCompactMap extends CompactMap<Object, Object> {
        public int compute(Object value) {
            // call the protected method from the superclass
            return super.computeValueHashCode(value);
        }
    }

    @Test
    public void testComputeValueHashCode() {
        TestCompactMap map = new TestCompactMap();

        // 1. null value should yield 0 (the conventional hash for null)
        assertEquals("Hash code for null should be 0", 0, map.compute(null));

        // 2. The map itself should be treated as a special case.
        //    CompactMap returns the map's own hashCode for a self‑reference,
        //    not 0. Verify that behaviour.
        assertEquals("Hash code for self‑reference should be the map's hashCode",
                     map.hashCode(),
                     map.compute(map));

        // 3. A regular non‑null object should return its own hashCode
        String str = "JUnit";
        assertEquals("Hash code should delegate to object's hashCode()", str.hashCode(), map.compute(str));

        // 4. An Integer value
        Integer i = 42;
        assertEquals("Hash code should delegate to Integer's hashCode()", i.hashCode(), map.compute(i));

        // 5. A custom object with a known hashCode implementation
        class Custom {
            private final int id;
            Custom(int id) { this.id = id; }
            @Override
            public int hashCode() {
                // simple deterministic hash
                return Objects.hash(id);
            }
        }
        Custom custom = new Custom(12345);
        assertEquals("Hash code should use Custom's hashCode()", custom.hashCode(), map.compute(custom));
    }
}
