import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CompactMap_isCaseInsensitive_Test {

//     class PublicWrapper extends CompactMap<String, Object> {

//         public boolean isCaseInsensitivePublic() {
//             return super.isCaseInsensitive();
//         }

//         @Override
//         protected int compactSize() {
//             return 5;
//         }

//         @Override
//         protected Map<String, Object> getNewMap() {
//             return new HashMap<>();
//         }
    }

//     class ThrowingMap extends CompactMap<String, Object> {

//         @Override
//         protected boolean isCaseInsensitive() {
//             throw new RuntimeException("deliberate");
//         }

//         @Override
//         protected int compactSize() {
//             return 5;
//         }

//         @Override
//         protected Map<String, Object> getNewMap() {
//             return new HashMap<>();
//         }
    }

//     class SubMap extends CompactMap<String, Object> {

//         @Override
//         protected int compactSize() {
//             return 5;
//         }

//         @Override
//         protected Map<String, Object> getNewMap() {
//             return new HashMap<>();
//         }
    }

//     class PublicWrapper extends CompactMap<String, Object> {

        public boolean isCaseInsensitivePublic() {
            return super.isCaseInsensitive();
        }

        @Override
        protected int compactSize() {
            return 5;
        }

        @Override
        protected Map<String, Object> getNewMap() {
            return new HashMap<>();
        }
    }

//     class ThrowingMap extends CompactMap<String, Object> {

        @Override
        protected boolean isCaseInsensitive() {
            throw new RuntimeException("deliberate");
        }

        @Override
        protected int compactSize() {
            return 5;
        }

        @Override
        protected Map<String, Object> getNewMap() {
            return new HashMap<>();
        }
    }

//     class SubMap extends CompactMap<String, Object> {

        @Override
        protected int compactSize() {
            return 5;
        }

        @Override
        protected Map<String, Object> getNewMap() {
            return new HashMap<>();
        }
    }

    /**
     * A plain subclass that does not override {@code isCaseInsensitive()}.
     */
//     @Test
//     void defaultIsCaseInsensitiveReturnsFalse() {
//         // The default CompactMap (no overrides) should report case‑sensitivity.
//         CompactMap<String, Object> map = new CompactMap<>();
//         // The test class is in the same package, therefore we can call the
//         // protected method directly.
//         assertFalse(map.isCaseInsensitive(), "Default CompactMap should be case‑sensitive (isCaseInsensitive == false)");
//     }

//     @Test
//     void overriddenIsCaseInsensitiveReturnsTrue() {
//         // Create an anonymous subclass that overrides the method to return true.
//         CompactMap<String, Object> map = new CompactMap<String, Object>() {
// 
//             @Override
//             protected boolean isCaseInsensitive() {
//                 return true;
//             }
// 
//             // The compact size must be >= 2 for the constructor check.
//             @Override
//             protected int compactSize() {
//                 return 5;
//             }
// 
//             @Override
//             protected Map<String, Object> getNewMap() {
//                 return new LinkedHashMap<>();
//             }
//         };
//         assertTrue(map.isCaseInsensitive(), "Overridden isCaseInsensitive should return true");
//     }

//     @Test
//     void constructorDetectsInconsistentCaseInsensitiveConfiguration() {
//         // The constructor validates that a case‑insensitive comparator on a
//         // backing map matches the result of isCaseInsensitive().
//         // Here we deliberately create a mismatch: the backing map uses a
//         // case‑insensitive comparator but the method (inherited) reports
//         // case‑sensitivity (false).  An IllegalStateException is expected.
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
//             new CompactMap<String, Object>() {
// 
//                 // Keep the default isCaseInsensitive (false).
//                 @Override
//                 protected int compactSize() {
//                     // satisfy constructor pre‑condition
//                     return 5;
//                 }
// 
//                 @Override
//                 protected Map<String, Object> getNewMap() {
//                     // TreeMap with case‑insensitive ordering.
//                     return new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
//                 }
//             };
//         });
//         assertTrue(ex.getMessage().contains("Inconsistent configuration"), "Exception message should indicate inconsistent case‑sensitivity configuration");
//     }

//     @Test
//     void directInvocationViaPublicWrapperReturnsFalse() {
//         // Subclass that makes the protected method public.
//         class PublicWrapper extends CompactMap<String, Object> {
// 
//             public boolean isCaseInsensitivePublic() {
//                 return super.isCaseInsensitive();
//             }
// 
//             @Override
//             protected int compactSize() {
//                 return 5;
//             }
// 
//             @Override
//             protected Map<String, Object> getNewMap() {
//                 return new HashMap<>();
//             }
//         }
//         PublicWrapper map = new PublicWrapper();
//         assertFalse(map.isCaseInsensitivePublic(), "Public wrapper should expose the default false value");
//     }

//     @Test
//     void reflectionInvokeIsCaseInsensitiveReturnsFalse() throws Exception {
//         CompactMap<String, Object> map = new CompactMap<>();
//         Method m = CompactMap.class.getDeclaredMethod("isCaseInsensitive");
//         // bypass protected visibility
//         m.setAccessible(true);
//         Object result = m.invoke(map);
//         assertTrue(result instanceof Boolean);
//         assertFalse(((Boolean) result), "Reflection should return false for default implementation");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @Disabled("IllegalAccessException requires a caller from a different package; " + "the test is kept for documentation purposes.")
//     void reflectionIllegalAccessThrowsException() throws Exception {
//         // The inner class is in the same package, therefore we cannot provoke
//         // IllegalAccessException here.  In a real multi‑package test suite this
//         // would be placed in another package and the exception would be
//         // expected.
//         Method m = CompactMap.class.getDeclaredMethod("isCaseInsensitive");
//         // Do NOT call setAccessible(true)
//         assertThrows(IllegalAccessException.class, () -> m.invoke(new CompactMap<>()));
//     }

//     @Test
//     void reflectionInvokeWithNullTargetThrowsNullPointerException() throws Exception {
//         Method m = CompactMap.class.getDeclaredMethod("isCaseInsensitive");
//         m.setAccessible(true);
//         assertThrows(NullPointerException.class, () -> m.invoke(null));
//     }

//     @Test
//     void reflectionInvokeWithUnexpectedArgumentThrowsIllegalArgumentException() throws Exception {
//         Method m = CompactMap.class.getDeclaredMethod("isCaseInsensitive");
//         m.setAccessible(true);
//         assertThrows(IllegalArgumentException.class, () -> m.invoke(new CompactMap<>(), 42));
//     }

//     @Test
//     void reflectionInvocationTargetExceptionWrappingRuntimeException() throws Exception {
//         // Subclass that deliberately throws a RuntimeException.
//         class ThrowingMap extends CompactMap<String, Object> {
// 
//             @Override
//             protected boolean isCaseInsensitive() {
//                 throw new RuntimeException("deliberate");
//             }
// 
//             @Override
//             protected int compactSize() {
//                 return 5;
//             }
// 
//             @Override
//             protected Map<String, Object> getNewMap() {
//                 return new HashMap<>();
//             }
//         }
//         ThrowingMap map = new ThrowingMap();
//         Method m = CompactMap.class.getDeclaredMethod("isCaseInsensitive");
//         m.setAccessible(true);
//         InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> m.invoke(map));
//         assertTrue(ite.getCause() instanceof RuntimeException);
//         assertEquals("deliberate", ite.getCause().getMessage());
//     }

//     @Test
//     void reflectionNoSuchMethodExceptionWhenMethodDoesNotExist() {
//         assertThrows(NoSuchMethodException.class, () -> CompactMap.class.getDeclaredMethod("isCaseInsensitiveX"));
//     }

//     @Test
//     void builderCreatesCaseInsensitiveMapWhenConfigured() {
//         // The builder is expected to generate a subclass that overrides
//         // isCaseInsensitive() according to the supplied flag.
//         // request case‑insensitivity
//         CompactMap<String, Object> map = CompactMap.<String, Object>builder().caseSensitive(false).sortedOrder().build();
//         // The generated subclass is still in the same package, therefore the
//         // protected method can be called directly.
//         assertTrue(map.isCaseInsensitive(), "Builder‑configured case‑insensitive map should return true");
//     }

//     @Test
//     void builderCreatesDefaultCaseSensitiveMap() {
//         CompactMap<String, Object> map = CompactMap.<String, Object>builder().sortedOrder().build();
//         assertFalse(map.isCaseInsensitive(), "Default builder configuration should be case‑sensitive (false)");
//     }

//     @Test
//     void subclassWithoutOverrideStillReturnsFalse() {
//         class SubMap extends CompactMap<String, Object> {
// 
//             @Override
//             protected int compactSize() {
//                 return 5;
//             }
// 
//             @Override
//             protected Map<String, Object> getNewMap() {
//                 return new HashMap<>();
//             }
//         }
//         SubMap map = new SubMap();
//         assertFalse(map.isCaseInsensitive(), "Subclass that does not override should inherit default false");
//     }
}