import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static com.cedarsoftware.util.StringUtilities.hashCodeIgnoreCase;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_hashCode_Test {

    class BadHashLocal {

        @Override
        public int hashCode() {
            throw new IllegalStateException("bad hash");
        }
    }

    /**
     * Helper class whose {@code hashCode()} throws an exception – used in a
     * specific test to verify exception propagation.
     */
    class BadHash {

        @Override
        public int hashCode() {
            throw new IllegalStateException("bad hash");
        }
    }

//     class BadHashLocal {

        @Override
        public int hashCode() {
            throw new IllegalStateException("bad hash");
        }
    }

    /**
     * Test that an empty set returns a hash code of 0 **
     */
//     @Test
//     void hashCode_EmptySet_ReturnsZero() {
//         CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
//         assertEquals(0, set.hashCode(), "Hash code of an empty set should be 0");
//     }

    /**
     * Test that a set containing a single null element contributes nothing to the hash **
     */
//     @Test
//     void hashCode_SetWithNull_ElementIgnored() {
//         CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
//         set.add(null);
//         assertEquals(0, set.hashCode(), "Null elements must not affect the hash code");
//     }

    /**
     * Test that case‑insensitive strings are hashed using StringUtilities.hashCodeIgnoreCase **
     */
//     @Test
//     void hashCode_SetWithStrings_UsesCaseInsensitiveHash() {
//         CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
//         set.add("Hello");
//         set.add("world");
//         // Adding a duplicate with different case – should not create a second entry
//         set.add("HELLO");
//         int expected = hashCodeIgnoreCase("Hello") + hashCodeIgnoreCase("world");
//         assertEquals(expected, set.hashCode(), "Hash code should be the sum of case‑insensitive hashes of distinct strings");
//     }

    /**
     * Test that non‑String objects contribute their regular hashCode **
     */
//     @Test
//     void hashCode_SetWithMixedTypes_SumsCorrectly() {
//         CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
//         Integer i = 42;
//         Double d = 3.14;
//         String s = "TeSt";
//         set.add(i);
//         set.add(d);
//         // string will be hashed case‑insensitively
//         set.add(s);
//         int expected = (i.hashCode() + d.hashCode()) + hashCodeIgnoreCase(s);
//         assertEquals(expected, set.hashCode(), "Hash code should sum integer, double, and case‑insensitive string hashes");
//     }

    /**
     * Test that the hash code reflects the current contents after removals **
     */
//     @Test
//     void hashCode_AfterRemoval_UpdatesCorrectly() {
//         CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
//         set.add("Alpha");
//         set.add("Beta");
//         set.add("Gamma");
//         // Initial expected sum
//         int initialExpected = hashCodeIgnoreCase("Alpha") + hashCodeIgnoreCase("Beta") + hashCodeIgnoreCase("Gamma");
//         assertEquals(initialExpected, set.hashCode(), "Initial hash code should match sum of all three strings");
//         // Remove one element and recompute expectation
//         set.remove("Beta");
//         int afterRemovalExpected = hashCodeIgnoreCase("Alpha") + hashCodeIgnoreCase("Gamma");
//         assertEquals(afterRemovalExpected, set.hashCode(), "Hash code after removal should reflect remaining elements only");
//     }

    /**
     * Test a single String element – expects case‑insensitive hash **
     */
//     @Test
//     void hashCode_SingleString_UsesCaseInsensitiveHash() {
//         CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
//         set.add("Test");
//         int expected = hashCodeIgnoreCase("Test");
//         assertEquals(expected, set.hashCode(), "Hash code should be case‑insensitive hash of the single string");
//     }

    /**
     * Test two distinct strings that differ only by case – both should contribute **
     */
//     @Test
//     void hashCode_TwoCaseVariants_BothContribute() throws Exception {
//         CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
//         // Bypass the add() logic (which is case‑insensitive) by inserting directly into the internal map
//         Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
//         mapField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<String, Object> internalMap = (Map<String, Object>) mapField.get(set);
//         internalMap.put("TeSt", new Object());
//         internalMap.put("test", new Object());
//         int expected = hashCodeIgnoreCase("TeSt") + hashCodeIgnoreCase("test");
//         assertEquals(expected, set.hashCode(), "Both case‑variant strings should contribute their case‑insensitive hashes");
//     }

    /**
     * Test a mixed set containing null, a String and an Integer – null is ignored **
     */
//     @Test
//     void hashCode_MixedSet_NullStringInteger() throws Exception {
//         CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
//         Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
//         mapField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<Object, Object> internalMap = (Map<Object, Object>) mapField.get(set);
//         internalMap.put(null, new Object());
//         internalMap.put("Abc", new Object());
//         internalMap.put(7, new Object());
//         int expected = hashCodeIgnoreCase("Abc") + Integer.valueOf(7).hashCode();
//         assertEquals(expected, set.hashCode(), "Mixed set should sum case‑insensitive string hash and integer hash, ignoring null");
//     }

    /**
     * Exception test – internal map is null, should throw NullPointerException **
     */
//     @Test
//     void hashCode_MapNull_ThrowsNullPointerException() throws Exception {
//         CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
//         // Force the private map field to null via reflection
//         Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
//         mapField.setAccessible(true);
//         mapField.set(set, null);
//         assertThrows(NullPointerException.class, set::hashCode, "Calling hashCode when internal map is null should throw NPE");
//     }

    /**
     * Exception test – an element whose hashCode() throws IllegalStateException **
     */
//     @Test
//     void hashCode_ElementThrowsException_Propagates() throws Exception {
//         CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
//         // Custom element that throws when {@code hashCode()} is invoked
//         class BadHashLocal {
// 
//             @Override
//             public int hashCode() {
//                 throw new IllegalStateException("bad hash");
//             }
//         }
//         BadHashLocal bad = new BadHashLocal();
//         // Insert the faulty element directly into the internal map
//         Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
//         mapField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<Object, Object> internalMap = (Map<Object, Object>) mapField.get(set);
//         internalMap.put(bad, new Object());
//         assertThrows(IllegalStateException.class, set::hashCode, "Exception from element.hashCode() should propagate unchanged");
//     }
}