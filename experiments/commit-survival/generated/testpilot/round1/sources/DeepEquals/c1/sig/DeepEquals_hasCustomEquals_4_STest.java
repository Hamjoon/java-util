package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeepEquals_hasCustomEquals_4_STest {

    // A class that does NOT override equals()
    static class PlainClass {
        int x;
        PlainClass(int x) { this.x = x; }
    }

    // A class that DOES override equals()
    static class CustomEqualsClass {
        int id;
        CustomEqualsClass(int id) { this.id = id; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CustomEqualsClass)) return false;
            CustomEqualsClass that = (CustomEqualsClass) o;
            return this.id == that.id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }
    }

    // A subclass that inherits the custom equals() from its superclass
    static class SubCustomEqualsClass extends CustomEqualsClass {
        SubCustomEqualsClass(int id) { super(id); }
    }

    @Test
    public void testHasCustomEquals() {
        // Object itself does not have a "custom" equals (it is the default implementation)
        assertFalse("Object should not be considered to have a custom equals",
                DeepEquals.hasCustomEquals(Object.class));

        // PlainClass does not declare its own equals()
        assertFalse("PlainClass should not have a custom equals",
                DeepEquals.hasCustomEquals(PlainClass.class));

        // CustomEqualsClass declares its own equals()
        assertTrue("CustomEqualsClass should be detected as having a custom equals",
                DeepEquals.hasCustomEquals(CustomEqualsClass.class));

        // SubCustomEqualsClass inherits a custom equals from its superclass
        assertTrue("SubCustomEqualsClass should be detected as having a custom equals (inherited)",
                DeepEquals.hasCustomEquals(SubCustomEqualsClass.class));
    }
}
