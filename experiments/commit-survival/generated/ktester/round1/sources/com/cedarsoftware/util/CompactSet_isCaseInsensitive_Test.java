package com.cedarsoftware.util;

import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.ParameterizedTest;
import java.lang.reflect.InvocationTargetException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;

class CompactSet_isCaseInsensitive_Test {

    /**
     * Simple subclass that only exposes the protected {@code isCaseInsensitive} method.
     */
    private static class ExposedCompactSet<E> extends CompactSet<E> {

        boolean isCaseInsensitivePublic() {
            return super.isCaseInsensitive();
        }
    }

    /**
     * Subclass that overrides {@code isCaseInsensitive} to return {@code true}.
     */
    private static class CaseInsensitiveCompactSet<E> extends CompactSet<E> {

        @Override
        protected boolean isCaseInsensitive() {
            return true;
        }

        boolean isCaseInsensitivePublic() {
            return super.isCaseInsensitive();
        }
    }

    /**
     * Subclass that overrides {@code isCaseInsensitive} but still returns {@code false}.
     */
    private static class ExplicitFalseCompactSet<E> extends CompactSet<E> {

        @Override
        protected boolean isCaseInsensitive() {
            return false;
        }

        boolean isCaseInsensitivePublic() {
            return super.isCaseInsensitive();
        }
    }

    /**
     * Subclass whose result is driven by a constructor‑supplied flag.
     */
    private static class FlaggedCompactSet<E> extends CompactSet<E> {

        private final boolean flag;

        FlaggedCompactSet(boolean flag) {
            this.flag = flag;
        }

        @Override
        protected boolean isCaseInsensitive() {
            return flag;
        }

        boolean isCaseInsensitivePublic() {
            return super.isCaseInsensitive();
        }
    }

    /**
     * Subclass that simply delegates to the super implementation.
     */
    private static class DelegatingCompactSet<E> extends CompactSet<E> {

        @Override
        protected boolean isCaseInsensitive() {
            return super.isCaseInsensitive();
        }

        boolean isCaseInsensitivePublic() {
            return super.isCaseInsensitive();
        }
    }

    /**
     * Subclass that throws an unchecked exception from the overridden method.
     */
    private static class ThrowingCompactSet<E> extends CompactSet<E> {

        @Override
        protected boolean isCaseInsensitive() {
            throw new IllegalStateException("forced");
        }

        boolean isCaseInsensitivePublic() {
            return super.isCaseInsensitive();
        }
    }

    /**
     * Indicates whether the set should treat its elements case‑insensitively.
     * Sub‑classes may override this method to change the behaviour.
     *
     * @return {@code true} if the set is case‑insensitive, otherwise {@code false}
     */
    protected boolean isCaseInsensitive() {
        return false;
    }

    /**
     * Helper method used by the test suite.  It simply forwards to the protected
     * {@link #isCaseInsensitive()} method so that the tests can call a public‑ish
     * method without exposing the original method directly.
     *
     * @return the result of {@link #isCaseInsensitive()}
     */
    protected boolean isCaseInsensitivePublic() {
        return isCaseInsensitive();
    }

    @Test
    @DisplayName("Default CompactSet.isCaseInsensitive() returns false")
    void defaultIsCaseInsensitiveReturnsFalse() {
        ExposedCompactSet<String> set = new ExposedCompactSet<>();
        assertFalse(set.isCaseInsensitivePublic(), "The default implementation of isCaseInsensitive() should return false");
    }

    @Test
    @DisplayName("Overridden CompactSet.isCaseInsensitive() returns true")
    void overriddenIsCaseInsensitiveReturnsTrue() {
        CaseInsensitiveCompactSet<String> set = new CaseInsensitiveCompactSet<>();
        assertTrue(set.isCaseInsensitivePublic(), "When isCaseInsensitive() is overridden to return true, the method should return true");
    }

    @Test
    @DisplayName("Overridden implementation returns false explicitly")
    void overriddenReturnsFalseExplicitly() {
        ExplicitFalseCompactSet<String> set = new ExplicitFalseCompactSet<>();
        assertFalse(set.isCaseInsensitivePublic(), "Even though the method is overridden, it should return false as defined");
    }

    @Test
    @DisplayName("Reflection access on base CompactSet instance returns false")
    void reflectionOnBaseInstanceReturnsFalse() throws Exception {
        CompactSet<String> set = new CompactSet<>();
        Method m = CompactSet.class.getDeclaredMethod("isCaseInsensitive");
        m.setAccessible(true);
        boolean result = (boolean) m.invoke(set);
        assertFalse(result, "Reflection should invoke the default implementation returning false");
    }

    @ParameterizedTest(name = "FlaggedCompactSet returns {0} when flag is {0}")
    @CsvSource({ "true, true", "false, false" })
    @DisplayName("Subclass with mutable flag set via constructor")
    void flaggedCompactSetReturnsAccordingToFlag(boolean flag, boolean expected) {
        FlaggedCompactSet<String> set = new FlaggedCompactSet<>(flag);
        assertEquals(expected, set.isCaseInsensitivePublic(), "FlaggedCompactSet should return the flag value supplied to its constructor");
    }

    @Test
    @DisplayName("Subclass that delegates to super implementation returns false")
    void delegatingSubclassReturnsFalse() {
        DelegatingCompactSet<String> set = new DelegatingCompactSet<>();
        assertFalse(set.isCaseInsensitivePublic(), "Delegating subclass should return the super implementation's result (false)");
    }

    @Test
    @DisplayName("Anonymous subclass based on collection size (empty set)")
    void anonymousSubclassSizeBasedEmpty() {
        CompactSet<String> anon = new CompactSet<String>() {

            @Override
            protected boolean isCaseInsensitive() {
                return size() > 0;
            }
        };
        assertFalse(anon.isCaseInsensitive(), "Anonymous subclass should return false when the set is empty");
    }

    @Test
    @DisplayName("Anonymous subclass based on collection size (after adding element)")
    void anonymousSubclassSizeBasedNonEmpty() {
        CompactSet<String> anon = new CompactSet<String>() {

            @Override
            protected boolean isCaseInsensitive() {
                return size() > 0;
            }
        };
        anon.add("elem");
        assertTrue(anon.isCaseInsensitive(), "Anonymous subclass should return true after an element has been added");
    }

    @Test
    @DisplayName("Subclass that computes case‑insensitivity from isEmpty()")
    void subclassUsesIsEmpty() {
        CompactSet<String> set = new CompactSet<String>() {

            @Override
            protected boolean isCaseInsensitive() {
                return !isEmpty();
            }
        };
        assertFalse(set.isCaseInsensitive(), "When empty, isCaseInsensitive() should return false");
        set.add("x");
        assertTrue(set.isCaseInsensitive(), "After adding an element, isCaseInsensitive() should return true");
        set.clear();
        assertFalse(set.isCaseInsensitive(), "After clearing, isCaseInsensitive() should return false again");
    }

    @Test
    @DisplayName("Reflection without setAccessible should throw IllegalAccessException")
    void reflectionWithoutAccessibleThrows() throws Exception {
        Method m = CompactSet.class.getDeclaredMethod("isCaseInsensitive");
        CompactSet<String> set = new CompactSet<>();
        assertThrows(IllegalAccessException.class, () -> m.invoke(set), "Invoking a protected method via reflection without setAccessible should throw IllegalAccessException");
    }

    @Test
    @DisplayName("Reflection on null target instance throws NullPointerException")
    void reflectionOnNullTargetThrows() throws Exception {
        Method m = CompactSet.class.getDeclaredMethod("isCaseInsensitive");
        m.setAccessible(true);
        assertThrows(NullPointerException.class, () -> m.invoke(null), "Invoking a method with a null target should throw NullPointerException");
    }

    @Test
    @DisplayName("Overridden implementation throws unchecked exception (direct call)")
    void overriddenThrowsUncheckedDirectly() {
        ThrowingCompactSet<String> set = new ThrowingCompactSet<>();
        IllegalStateException ex = assertThrows(IllegalStateException.class, set::isCaseInsensitivePublic, "Direct call should propagate the IllegalStateException thrown by the override");
        assertEquals("forced", ex.getMessage());
    }

    @Test
    @DisplayName("Overridden implementation throws unchecked exception via reflection")
    void overriddenThrowsUncheckedViaReflection() throws Exception {
        ThrowingCompactSet<String> set = new ThrowingCompactSet<>();
        Method m = CompactSet.class.getDeclaredMethod("isCaseInsensitive");
        m.setAccessible(true);
        InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> m.invoke(set), "Reflection should wrap the IllegalStateException inside InvocationTargetException");
        assertTrue(ite.getCause() instanceof IllegalStateException, "The cause of the InvocationTargetException should be IllegalStateException");
        assertEquals("forced", ite.getCause().getMessage());
    }
}
