package test.common;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import org.xdef.XDConstants;
import org.xdef.sys.STester;
import test.common.bnf.TestBNF;
import test.common.bnf.TestBNFJSON;
import test.common.bnf.TestExpr;
import test.common.bnf.TestSQL;
import test.common.bnf.TestXML;
import test.common.bnf.TestXdScript;
import test.common.xon.TestXonUtil;
import test.common.sys.TestErrorReporting;
import test.common.sys.TestObjectWriter;
import test.common.sys.TestReport;
import test.common.sys.TestSParser;
import test.common.sys.TestSUtils;
import test.common.xml.TestKDOMBuilder;
import test.common.xml.TestKXmlUtils;
import test.common.xml.TestXmlOutStream;
import test.XDTester;
import test.common.bnf.TestJava;
import test.common.sys.TestLocalDatetimeUtils;
import test.common.xon.TestIni;

/** Run all available basic tests for package org.xdef.sys.
 * @author Vaclav Trojan
 */
public class TestAll {

    static final STester[] getTests() {
        return new STester[] {
            // BNF
            new TestBNF(),
            new TestBNFJSON(),
            new TestExpr(),
            new TestJava(),
            new TestSQL(),
            new TestXML(),
            new TestXdScript(),
            // sys
            new TestReport(),
            new TestErrorReporting(),
            new TestSParser(),
            new TestSUtils(),
            new TestLocalDatetimeUtils(),
            new TestObjectWriter(),
            // XML
            new TestKDOMBuilder(),
            new TestKXmlUtils(),
            new TestXmlOutStream(),
            // XON/INI
            new TestXonUtil(),
            new TestIni(),
        };
    }

    /** Run all available tests in this package.
     * @param args The array of arguments.
     * @return  error code (number of errors).
     */
    public static final int runTests(final String... args) {
        PrintStream log;
        FileOutputStream fis = null;
        System.getProperties().remove(XDConstants.XDPROPERTY_DEFAULTZONE);
        try {
            fis = new FileOutputStream("testCommon.log");
            log = new PrintStream(fis);
        } catch (IOException ex) {
            try {
                fis.close();
            } catch (IOException | RuntimeException x) {}
            log = null;
        }
        STester[] tests = getTests();
        int result = STester.runTests(System.out, System.err, log,
            tests, "package common", XDTester.getFulltestMode(), args);
        if (log != null) {
            log.close();
        }
        return result;
    }

    /** Run all available tests in this package.
     * @param args The array of arguments (not used).
     */
    public static final void main(final String... args) {
        if (runTests(args) > 0) {System.exit(1);}
    }
}