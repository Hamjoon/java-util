import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;
import java.security.Permission;
// import java.security.ReflectPermission;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CompactSet_compactSize_Test {

//     class TooSmallCompactSet<E> extends CompactSet<E> {

//         @Override
//         protected int compactSize() {
//             // illegal, must be >= 2
//             return 1;
//         }
    }

    /**
     * Helper subclass that overrides {@code compactSize()} to an illegal value (must be >= 2).
     */
//     class TooSmallCompactSet<E> extends CompactSet<E> {

        @Override
        protected int compactSize() {
            // illegal, must be >= 2
            return 1;
        }
    }

    /**
     * Helper subclass that exposes the protected {@code compactSize()} method
     * via a public accessor.
     */
//     private static class ExposedCompactSet<E> extends CompactSet<E> {

//         @Override
//         protected int compactSize() {
//             // default implementation (80)
//             return super.compactSize();
//         }

        /**
         * Public accessor used by the test.
         */
//         public int getCompactSize() {
//             return super.compactSize();
//         }
    }

    /**
     * Helper subclass that overrides {@code compactSize()} to a custom value.
     */
//     private static class CustomCompactSet<E> extends CompactSet<E> {

        private final int size;

        CustomCompactSet(int size) {
            this.size = size;
        }

//         @Override
//         protected int compactSize() {
//             return size;
//         }

        public int getCompactSize() {
            // expose the overridden value, not the super implementation
            return compactSize();
        }
    }

    /**
     * Subclass that does not override {@code compactSize()} – used for reflection.
     */
//     private static class DefaultCompactSet<E> extends CompactSet<E> {
    }

    /**
     * Subclass that overrides {@code compactSize()} to return a constant supplied via ctor.
     */
//     private static class OverriddenCompactSet<E> extends CompactSet<E> {

        private final int value;

        OverriddenCompactSet(int value) {
            this.value = value;
        }

//         @Override
//         protected int compactSize() {
//             return value;
//         }
    }

    /**
     * Subclass that calls {@code super.compactSize()} and adds 10.
     */
//     private static class SuperAddingCompactSet<E> extends CompactSet<E> {

//         @Override
//         protected int compactSize() {
//             return super.compactSize() + 10;
//         }
    }

    /**
     * Subclass that throws a runtime exception from {@code compactSize()}.
     */
//     private static class ExceptionThrowingCompactSet<E> extends CompactSet<E> {

//         @Override
//         protected int compactSize() {
//             throw new IllegalStateException("boom");
//         }
    }

//     class TooSmallCompactSet<E> extends CompactSet<E> {

        @Override
        protected int compactSize() {
            // illegal, must be >= 2
            return 1;
        }
    }

    /**
     * The default compact size used by the real implementation.
     */
    protected int compactSize() {
        return 80;
    }

    // illegal, must be >= 2
    @Test
    @DisplayName("Default CompactSet returns compactSize() = 80")
    void defaultCompactSize_isEighty() {
        // given
        ExposedCompactSet<Object> set = new ExposedCompactSet<>();
        // when
        int actual = set.getCompactSize();
        // then
        assertEquals(80, actual, "The default compactSize() implementation should return 80");
    }

    @Test
    @DisplayName("Custom CompactSet returns overridden compactSize() value")
    void overriddenCompactSize_returnsCustomValue() {
        // given
        int customSize = 42;
        CustomCompactSet<Object> set = new CustomCompactSet<>(customSize);
        // when
        int actual = set.getCompactSize();
        // then
        assertEquals(customSize, actual, "The overridden compactSize() should return the custom value supplied to the subclass");
    }

//     @Test
//     @DisplayName("CompactSet constructor throws when compactSize() < 2")
//     void constructorThrowsWhenCompactSizeTooSmall() {
//         // given
//         class TooSmallCompactSet<E> extends CompactSet<E> {
// 
//             @Override
//             protected int compactSize() {
//                 // illegal, must be >= 2
//                 return 1;
//             }
//         }
//         IllegalStateException ex = assertThrows(IllegalStateException.class, TooSmallCompactSet::new, "Constructor should reject a compactSize() value less than 2");
//         assertTrue(ex.getMessage().contains("compactSize() must be >= 2"));
//     }

    @Test
    @DisplayName("Default CompactSet returns compactSize() = 80 (direct call)")
    void defaultCompactSize_directCall() {
        // The protected method is not visible here; we use a public accessor via an inner subclass.
        int result = new ExposedCompactSet<>().getCompactSize();
        assertEquals(80, result, "Default implementation must return 80");
    }

//     @Test
//     @DisplayName("Default CompactSet returns compactSize() = 80 via reflection")
//     void defaultCompactSize_viaReflection() throws Exception {
//         DefaultCompactSet<Object> set = new DefaultCompactSet<>();
//         Method m = CompactSet.class.getDeclaredMethod("compactSize");
//         // bypass Java access checks
//         m.setAccessible(true);
//         int result = (int) m.invoke(set);
//         assertEquals(80, result, "Reflection should yield the constant 80");
//     }

//     @Test
//     @DisplayName("Overridden compactSize() returning 0")
//     void overriddenCompactSize_zero() throws Exception {
//         OverriddenCompactSet<Object> set = new OverriddenCompactSet<>(0);
//         Method m = CompactSet.class.getDeclaredMethod("compactSize");
//         m.setAccessible(true);
//         int result = (int) m.invoke(set);
//         assertEquals(0, result, "Overridden method should return 0");
//     }

//     @Test
//     @DisplayName("Overridden compactSize() returning 123")
//     void overriddenCompactSize_123() throws Exception {
//         OverriddenCompactSet<Object> set = new OverriddenCompactSet<>(123);
//         Method m = CompactSet.class.getDeclaredMethod("compactSize");
//         m.setAccessible(true);
//         int result = (int) m.invoke(set);
//         assertEquals(123, result, "Overridden method should return 123");
//     }

//     @Test
//     @DisplayName("Subclass adds 10 to super.compactSize() → 90")
//     void superCallAddsTen() throws Exception {
//         SuperAddingCompactSet<Object> set = new SuperAddingCompactSet<>();
//         Method m = CompactSet.class.getDeclaredMethod("compactSize");
//         m.setAccessible(true);
//         int result = (int) m.invoke(set);
//         assertEquals(90, result, "Result must be 80 (super) + 10");
//     }

//     @Test
//     @DisplayName("Reflection without setAccessible() should throw IllegalAccessException")
//     @Disabled("Cannot provoke IllegalAccessException from the same package; test disabled intentionally.")
//     void reflectionWithoutSetAccessible_throwsIllegalAccessException() throws Exception {
//         // In the same package the protected method is accessible, so the expected
//         // exception cannot be produced without moving the test class to another package.
//         DefaultCompactSet<Object> set = new DefaultCompactSet<>();
//         Method m = CompactSet.class.getDeclaredMethod("compactSize");
//         // Do NOT call setAccessible(true);
//         assertThrows(IllegalAccessException.class, () -> m.invoke(set));
//     }

//     @Test
//     @DisplayName("Reflection after setAccessible(true) returns 80")
//     void reflectionWithSetAccessible_returns80() throws Exception {
//         DefaultCompactSet<Object> set = new DefaultCompactSet<>();
//         Method m = CompactSet.class.getDeclaredMethod("compactSize");
//         m.setAccessible(true);
//         int result = (int) m.invoke(set);
//         assertEquals(80, result);
//     }

//     @Test
//     @DisplayName("Two instances return the same compactSize() via reflection")
//     void multipleInstances_consistentResult() throws Exception {
//         DefaultCompactSet<Object> set1 = new DefaultCompactSet<>();
//         DefaultCompactSet<Object> set2 = new DefaultCompactSet<>();
//         Method m = CompactSet.class.getDeclaredMethod("compactSize");
//         m.setAccessible(true);
//         int r1 = (int) m.invoke(set1);
//         int r2 = (int) m.invoke(set2);
//         assertEquals(80, r1);
//         assertEquals(80, r2);
//         assertEquals(r1, r2, "Both instances must return identical values");
//     }

//     @Test
//     @DisplayName("Invoking compactSize() on a null instance throws NullPointerException")
//     void reflectionOnNullInstance_throwsNPE() throws Exception {
//         Method m = CompactSet.class.getDeclaredMethod("compactSize");
//         m.setAccessible(true);
//         assertThrows(NullPointerException.class, () -> m.invoke(null));
//     }

//     @Test
//     @DisplayName("Invoking compactSize() with unexpected arguments throws IllegalArgumentException")
//     void reflectionWithIllegalArgument_throwsIAE() throws Exception {
//         DefaultCompactSet<Object> set = new DefaultCompactSet<>();
//         Method m = CompactSet.class.getDeclaredMethod("compactSize");
//         m.setAccessible(true);
//         assertThrows(IllegalArgumentException.class, () -> m.invoke(set, "extra"));
//     }

//     @Test
//     @DisplayName("Overridden compactSize() that throws is wrapped in InvocationTargetException")
//     void overriddenException_isWrapped() throws Exception {
//         ExceptionThrowingCompactSet<Object> set = new ExceptionThrowingCompactSet<>();
//         Method m = CompactSet.class.getDeclaredMethod("compactSize");
//         m.setAccessible(true);
//         InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> m.invoke(set));
//         assertTrue(ite.getCause() instanceof IllegalStateException, "Cause should be the IllegalStateException thrown by the override");
//     }

//     @Test
//     @DisplayName("SecurityManager denies setAccessible → SecurityException")
//     void reflectionDeniedBySecurityManager_throwsSecurityException() throws Exception {
//         // Install a SecurityManager that forbids suppressAccessChecks permission.
//         SecurityManager original = System.getSecurityManager();
//         try {
//             System.setSecurityManager(new SecurityManager() {
// 
//                 @Override
//                 public void checkPermission(Permission perm) {
//                     if (perm instanceof ReflectPermission && "suppressAccessChecks".equals(perm.getName())) {
//                         throw new SecurityException("Reflective access denied");
//                     }
//                 }
//             });
//             Method m = CompactSet.class.getDeclaredMethod("compactSize");
//             // The following call must fail because the SecurityManager blocks it.
//             assertThrows(SecurityException.class, () -> m.setAccessible(true));
//         } finally {
//             // Restore the original SecurityManager to avoid side‑effects on other tests.
//             System.setSecurityManager(original);
//         }
//     }
}