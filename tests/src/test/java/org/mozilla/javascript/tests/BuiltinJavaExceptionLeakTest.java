/* This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/. */

package org.mozilla.javascript.tests;

import org.junit.jupiter.api.Test;
import org.mozilla.javascript.testutils.Utils;

/** Builtins called with unusual arguments must throw JavaScript errors, not Java exceptions. */
public class BuiltinJavaExceptionLeakTest {

    private static String errorName(String expr) {
        return "try { " + expr + "; 'no error'; } catch (e) { e.name; }";
    }

    @Test
    public void arrayStaticGenericsWithoutArguments() {
        Utils.assertWithAllModes_ES6("TypeError", errorName("Array.find()"));
        Utils.assertWithAllModes_ES6("TypeError", errorName("Array.indexOf()"));
    }

    @Test
    public void typedArraySetWithoutArguments() {
        Utils.assertWithAllModes_ES6("TypeError", errorName("new Int16Array(4).set()"));
    }

    @Test
    public void callSiteWithoutStackElementToString() {
        Utils.assertWithAllModes_ES6("", "String(new CallSite())");
    }

    @Test
    public void iteratorNextOnPrototype() {
        Utils.assertWithAllModes_ES6(
                "TypeError",
                errorName(
                        "var it = ''[Symbol.iterator]();"
                                + " it.next.call(Object.getPrototypeOf(it))"));
        Utils.assertWithAllModes_ES6(
                "TypeError",
                errorName(
                        "var it = [][Symbol.iterator]();"
                                + " it.next.call(Object.getPrototypeOf(it))"));
    }

    @Test
    public void bigIntAsIntNWithHugeBitCount() {
        Utils.assertWithAllModes_ES6(
                "1,1,-1",
                "[BigInt.asIntN(2**32 - 1, 1n), BigInt.asUintN(2**32 - 1, 1n),"
                        + " BigInt.asIntN(2**32 - 1, -1n)].join()");
        Utils.assertWithAllModes_ES6("RangeError", errorName("BigInt.asUintN(2**32 - 1, -1n)"));
    }

    @Test
    public void bigIntAsIntNStillWrapsSmallBitCounts() {
        Utils.assertWithAllModes_ES6(
                "-9223372036854775808,1,127,7",
                "[BigInt.asIntN(64, 2n**63n), BigInt.asUintN(8, 257n),"
                        + " BigInt.asIntN(8, -129n), BigInt.asUintN(3, -1n)].join()");
    }

    @Test
    public void typedArrayFromObjectWithExcessiveLength() {
        Utils.assertWithAllModes_ES6("RangeError", errorName("new Int8Array({length: 2**53})"));
    }

    @Test
    public void setPrototypeOfJavaArray() {
        Utils.assertWithAllModes_ES6(
                "no error",
                errorName(
                        "var a = java.lang.reflect.Array.newInstance(java.lang.Integer.TYPE, 2);"
                                + " a.__proto__ = {}"));
    }

    @Test
    public void errorToSourceOnNull() {
        Utils.assertWithAllModes_ES6("TypeError", errorName("Error.prototype.toSource.call(null)"));
    }

    @Test
    public void arrayToStringTooLong() {
        Utils.assertWithAllModes_ES6(
                "RangeError", errorName("var a = []; a[2147483648] = 1; String(a)"));
    }
}
