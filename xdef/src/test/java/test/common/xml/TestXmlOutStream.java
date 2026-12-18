package test.common.xml;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.io.StringWriter;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.DOMException;
import org.w3c.dom.DOMImplementation;
import org.xdef.sys.STester;
import org.xdef.xml.KDOMBuilder;
import org.xdef.xml.KXmlOutStream;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import static org.xdef.sys.STester.runTest;
import org.xdef.xml.KXmlUtils;
import org.xml.sax.SAXException;

/** Test XmOutStream.
 * @author Vaclav Trojan
 */
public class TestXmlOutStream extends STester {

    public TestXmlOutStream() {super();}

    /** Run test and print error information. */
    @Override
    public void test() {
        KXmlOutStream kout;
        KDOMBuilder kdb;
        ByteArrayInputStream bais;
        ByteArrayOutputStream baos;
        Document doc;
        Element el;
        NodeList nl;
        String s, xml;
        DOMImplementation di;
        try {// no indenting;
            kdb = new org.xdef.xml.KDOMBuilder();
            kdb.setIgnoringComments(false);
            doc = kdb.parse(
"<!-- c1 -->"+
"<a a=\"1\">"+
"<b>"+
"<c c=\"C\" d=\"D\"/>"+
"</b>"+
"<e e=\"1\">"+
"<e1 e1=\"e1\" />"+
"</e>"+
"<f f=\"&amp;p\n\">"+
"<g>"+
"<h h=\"H\"/>"+
"</g>"+
" text&amp;1 "+
"</f>"+
"</a>"+
"<!-- c2 -->");
            el = doc.getDocumentElement();
            baos = new ByteArrayOutputStream();
            kout = new KXmlOutStream(baos, "windows-1250", true);
            kout.setIndenting(false);
            kout.writeElementStart(el);
            kout.writeText("\n");
            nl = el.getElementsByTagName("f");
            for (int i = 0; i < nl.getLength(); i++) {
                Node n = nl.item(i);
                if (n.getNodeType() == Node.ELEMENT_NODE) {
                    kout.writeNode(nl.item(i));
                }
            }
            kout.writeText("\n");
            kout.writeElementEnd(el);
            kout.writeXmlTail(doc);
            kout.closeStream();
            s = baos.toString();
            kdb.parse(s);
            assertEq(s,
"<?xml version=\"1.0\" encoding=\"windows-1250\" ?>\n"+
"<!-- c1 -->\n"+
"<a a=\"1\">\n"+
"<f f=\"&amp;p \"><g><h h=\"H\"/></g> text&amp;1 </f>\n"+
"</a>\n"+
"<!-- c2 -->");
        } catch (RuntimeException | IOException ex) {fail(ex);}
        try {// indenting
            kdb = new org.xdef.xml.KDOMBuilder();
            kdb.setIgnoringComments(false);
            doc = kdb.parse(
"<!-- c1 -->"+
"<a a=\"1\">"+
"<b>"+
"<c c=\"C\" d=\"D\"/>"+
"</b>"+
"<e e=\"1\">"+
"<e1 e1=\"e1\" />"+
"</e>"+
"<f f=\"&amp;p\nřčšůáé\">"+
"<g>"+
"<h h=\"H\"/>"+
"</g>"+
" text&amp;1 "+
"</f>"+
"</a>"+
"<!-- c2 -->");
            el = doc.getDocumentElement();
            baos = new ByteArrayOutputStream();
            kout = new KXmlOutStream(baos, "windows-1250", true);
            kout.setIndenting(true);
            kout.writeElementStart(el);
            kout.writeText("\n");
            nl = el.getElementsByTagName("f");
            for (int i = 0; i < nl.getLength(); i++) {
                Node n = nl.item(i);
                if (n.getNodeType() == Node.ELEMENT_NODE) {
                    kout.writeNode(nl.item(i));
                }
            }
            kout.writeText("\n");
            kout.writeElementEnd(el);
            kout.writeXmlTail(doc);
            kout.closeStream();
            s = new String(baos.toByteArray(), "windows-1250");
            kdb.parse(s);
            assertEq(s,
"<?xml version=\"1.0\" encoding=\"windows-1250\" ?>\n"+
"<!-- c1 --><a a=\"1\">\n"+
"  <f f=\"&amp;p řčšůáé\">\n"+
"    <g>\n"+
"      <h h=\"H\"/>\n"+
"    </g>\n"+
"    text&amp;1\n"+
"  </f>\n"+
"</a>\n"+
"<!-- c2 -->");
        } catch (RuntimeException | IOException ex) {fail(ex);}
        try {// namespace, no indenting
            kdb = new org.xdef.xml.KDOMBuilder();
            kdb.setIgnoringComments(false);
            kdb.setNamespaceAware(true);
            doc = kdb.parse(
"<a xmlns=\"a\" a=\"1\">"+
"<b>"+
"<c c=\"C\" d=\"D\"/>"+
"</b>"+
"<e e=\"1\">"+
"<e1 e1=\"e1\" />"+
"</e>"+
"<f f=\"&amp;p\n\">"+
"<g>"+
"<h h=\"H\"/>"+
"</g>"+
" text&amp;1 "+
"</f>"+
"</a>");
            el = doc.getDocumentElement();
            baos = new ByteArrayOutputStream();
            kout = new KXmlOutStream(baos, "UTF-8", true);
            kout.setIndenting(false);
            kout.writeElementStart(el);
            kout.writeText("\n");
            nl = el.getElementsByTagName("f");
            for (int i = 0; i < nl.getLength(); i++) {
                Node n = nl.item(i);
                if (n.getNodeType() == Node.ELEMENT_NODE) {
                    kout.writeNode(nl.item(i));
                }
            }
            kout.writeText("\n");
            kout.writeElementEnd(el);
            kout.writeXmlTail(doc);
            kout.closeStream();
            s = baos.toString();
            kdb.parse(s);
            assertEq(s,
"<?xml version=\"1.0\" encoding=\"UTF-8\" ?>\n"+
"<a xmlns=\"a\" a=\"1\">\n"+
"<f f=\"&amp;p \"><g><h h=\"H\"/></g> text&amp;1 </f>\n"+
"</a>");
        } catch (RuntimeException | IOException ex) {fail(ex);}
        try {// namespace, indenting
            kdb = new org.xdef.xml.KDOMBuilder();
            kdb.setIgnoringComments(false);
            kdb.setNamespaceAware(true);
            doc = kdb.parse(
"<a xmlns=\"a\" xmlns:x=\"x\" a=\"1\">"+
"<b>"+
"<c c=\"C\" d=\"D\"/>"+
"</b>"+
" <e e=\"1\">"+
"<e1 e1=\"e1\" />"+
"</e>"+
"<f f=\"&amp;p\n\">"+
"<g>"+
"<h h=\"H\"/>"+
"</g>\n"+
"\n    text&amp;1  \n"+
"</f>\n"+
"</a>\n");
            el = doc.getDocumentElement();
            baos = new ByteArrayOutputStream();
            kout = new KXmlOutStream(baos, "UTF-8", true);
            kout.setIndenting(true);
            kout.writeElementStart(el);
            kout.writeText("\n");
            nl = el.getElementsByTagName("f");
            for (int i = 0; i < nl.getLength(); i++) {
                Node n = nl.item(i);
                if (n.getNodeType() == Node.ELEMENT_NODE) {
                    kout.writeNode(nl.item(i));
                }
            }
            kout.writeText("\n");
            kout.writeElementEnd(el);
            kout.writeXmlTail(doc);
            kout.closeStream();
            s = baos.toString();
            kdb.parse(s);
            assertEq(s,
"<?xml version=\"1.0\" encoding=\"UTF-8\" ?>\n"+
"<a xmlns=\"a\"\n"+
"  a=\"1\">\n"+
"  <f f=\"&amp;p \">\n"+
"    <g>\n"+
"      <h h=\"H\"/>\n"+
"    </g>\n"+
"    text&amp;1\n"+
"  </f>\n"+
"</a>");
        } catch (RuntimeException | IOException ex) {fail(ex);}
        try {// namespace, no indenting
            kdb = new org.xdef.xml.KDOMBuilder();
            kdb.setIgnoringComments(false);
            kdb.setNamespaceAware(true);
            doc = kdb.parse(
"<soap:Envelope xmlns:soap=\"http://www.w3.org/2003/05/soap-envelope\">"+
"<soap:Header>"+
"</soap:Header>"+
"<soap:Body>"+
"<m:GetStockPrice xmlns:m=\"http://www.example.org/stock\">"+
"<m:StockName>IBM</m:StockName>"+
"</m:GetStockPrice>"+
"</soap:Body>"+
"</soap:Envelope>");
            el = doc.getDocumentElement();
            baos = new ByteArrayOutputStream();
            kout = new KXmlOutStream(baos, "UTF-8", true);
            kout.setIndenting(false);
            kout.writeElementStart(el);
            nl = el.getChildNodes();
            for (int i = 0; i < nl.getLength(); i++) {
                kout.writeNode(nl.item(i));
            }
            kout.writeElementEnd(el);
            kout.writeXmlTail(doc);
            kout.closeStream();
            s = baos.toString();
            kdb.parse(s);
            assertEq(s,
"<?xml version=\"1.0\" encoding=\"UTF-8\" ?>\n"+
"<soap:Envelope xmlns:soap=\"http://www.w3.org/2003/05/soap-envelope\">"+
"<soap:Header/>"+
"<soap:Body>"+
"<m:GetStockPrice xmlns:m=\"http://www.example.org/stock\">"+
"<m:StockName>IBM</m:StockName>"+
"</m:GetStockPrice>"+
"</soap:Body>"+
"</soap:Envelope>");
        } catch (RuntimeException | IOException ex) {fail(ex);}
        try {// namespace, no indenting
            kdb = new org.xdef.xml.KDOMBuilder();
            kdb.setIgnoringComments(false);
            kdb.setNamespaceAware(true);
            doc = kdb.parse(
"<soap:Envelope xmlns:soap=\"http://www.w3.org/2003/05/soap-envelope\">"+
"<soap:Header>"+
"</soap:Header>"+
"<soap:Body>"+
"<m:GetStockPrice xmlns:m=\"http://www.example.org/stock\">"+
"<m:StockName>IBM</m:StockName>"+
"</m:GetStockPrice>"+
"</soap:Body>"+
"</soap:Envelope>");
            el = doc.getDocumentElement();
            baos = new ByteArrayOutputStream();
            kout = new KXmlOutStream(baos, "UTF-8", true);
            kout.setIndenting(true);
            kout.writeElementStart(el);
            nl = el.getChildNodes();
            for (int i = 0; i < nl.getLength(); i++) {
                kout.writeNode(nl.item(i));
            }
            kout.writeElementEnd(el);
            kout.writeXmlTail(doc);
            kout.closeStream();
            s = baos.toString();
            kdb.parse(s);
            assertEq(s,
"<?xml version=\"1.0\" encoding=\"UTF-8\" ?>\n"+
"<soap:Envelope xmlns:soap=\"http://www.w3.org/2003/05/soap-envelope\">\n"+
"  <soap:Header/>\n"+
"  <soap:Body>\n"+
"    <m:GetStockPrice xmlns:m=\"http://www.example.org/stock\">\n"+
"      <m:StockName>\n"+
"        IBM\n"+
"      </m:StockName>\n"+
"    </m:GetStockPrice>\n"+
"  </soap:Body>\n"+
"</soap:Envelope>");
        } catch (RuntimeException | IOException ex) {fail(ex);}
        try {
            bais = new ByteArrayInputStream("<?xml version=\"1.0\" ?>\n<Envelope/>".getBytes());
            doc = KXmlUtils.parseXml(bais);
            KXmlUtils.writeXml(new OutputStreamWriter(new ByteArrayOutputStream(), "Cp1252"), doc.getDocumentElement());
        } catch (IOException ex) {fail(ex);}
        try {
            bais = new ByteArrayInputStream("<?xml version=\"1.0\" ?>\n<Envelope/>".getBytes());
            doc = KXmlUtils.parseXml(bais);
            KXmlUtils.writeXml(new OutputStreamWriter(new ByteArrayOutputStream(), "Cp1254"), doc.getDocumentElement());
        } catch (IOException ex) {fail(ex);}
        try {
            el = KXmlUtils.parseXml("<a>\r\nxxx\r\n  yy  y\r\n</a>").getDocumentElement();
            assertEq("<a>\nxxx\n  yy  y\n</a>", KXmlUtils.nodeToString(el));
            StringWriter sw = new StringWriter();
            KXmlUtils.writeXml(sw, "UTF-8", el, null, false, false, true);
            sw.close();
            assertEq("<a>\nxxx\n  yy  y\n</a>", sw.toString());
            KXmlUtils.writeXml(new OutputStreamWriter(baos = new ByteArrayOutputStream(), "UTF-8"),
                el, false, false, true);
            assertEq("<a>\nxxx\n  yy  y\n</a>", baos.toString());
        } catch (IOException ex) {fail(ex);}

        try {
            s = "Kůň " + (char)9 + (char)13 + " úpěl";
            DocumentBuilderFactory bf = DocumentBuilderFactory.newInstance();
            DocumentBuilder db = bf.newDocumentBuilder();
            di = db.getDOMImplementation();
            doc = di.createDocument(null, "root", null);
            el = doc.getDocumentElement();
            el.setAttribute("atr", s);
            el.appendChild(doc.createTextNode(s));
            TransformerFactory transFactory = TransformerFactory.newInstance();
            Transformer transformer = transFactory.newTransformer();
            StringWriter buffer = new StringWriter();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
            transformer.transform(new DOMSource(el), new StreamResult(buffer));
            s = buffer.toString().trim();
            if (!("<root atr=\"kůň &#x9;&#xd; úpěl\">kůň "+(char)9+"&#xd; úpěl</root>").equals(s.toLowerCase())) {
                fail(s);
            }
            bf = DocumentBuilderFactory.newInstance();
            db = bf.newDocumentBuilder();
            InputStream is = new ByteArrayInputStream(s.getBytes("UTF-8"));
            doc = db.parse(is);
            el = doc.getDocumentElement();
            assertEq("Kůň "+(char)9+(char)13+" úpěl", el.getAttribute("atr"));
            assertEq("Kůň "+(char)9+(char)13+" úpěl", el.getChildNodes().item(0).getNodeValue());
        } catch (TransformerException | IOException | ParserConfigurationException | DOMException | SAXException ex) {
            fail(ex);
        }
        try {
            xml = "<X z = 'Žíznivý kůň skákal přes kaluže'>Žíznivý kůň skákal přes kaluže</X>";
            assertEq(xml, el = KXmlUtils.parseXml(xml).getDocumentElement());
            KXmlUtils.writeXml(new OutputStreamWriter(baos = new ByteArrayOutputStream(), "US-ASCII"), el);
            s = new String(baos.toByteArray(), "US-ASCII");
            assertEq(s, "<?xml version=\"1.0\" encoding=\"US-ASCII\"?>"
                + "<X z=\"&#x17d;&#xed;zniv&#xfd; k&#x16f;&#x148; sk&#xe1;kal p&#x159;es kalu&#x17e;e\">"
                + "&#x17d;&#xed;zniv&#xfd; k&#x16f;&#x148; sk&#xe1;kal p&#x159;es kalu&#x17e;e</X>");
            assertEq(xml, KXmlUtils.parseXml(s).getDocumentElement());
            KXmlUtils.writeXml(new OutputStreamWriter(baos = new ByteArrayOutputStream(), "windows-1251"), el);
            s = new String(baos.toByteArray(), "windows-1251");
            assertEq(s, "<?xml version=\"1.0\" encoding=\"windows-1251\"?>"
                + "<X z=\"&#x17d;&#xed;zniv&#xfd; k&#x16f;&#x148; sk&#xe1;kal p&#x159;es kalu&#x17e;e\">"
                + "&#x17d;&#xed;zniv&#xfd; k&#x16f;&#x148; sk&#xe1;kal p&#x159;es kalu&#x17e;e</X>");
            assertEq(xml, KXmlUtils.parseXml(s).getDocumentElement());
            KXmlUtils.writeXml(new OutputStreamWriter(baos = new ByteArrayOutputStream(), "windows-1250"), el);
            s = new String(baos.toByteArray(), "windows-1250");
            assertEq(s, "<?xml version=\"1.0\" encoding=\"windows-1250\"?>"
                + "<X z=\"Žíznivý kůň skákal přes kaluže\">Žíznivý kůň skákal přes kaluže</X>");
            assertEq(xml, KXmlUtils.parseXml(s).getDocumentElement());
            KXmlUtils.writeXml(new OutputStreamWriter(baos = new ByteArrayOutputStream(), "UTF-8"), el);
            s = new String(baos.toByteArray(), "UTF-8");
            assertEq(s, "<X z=\"Žíznivý kůň skákal přes kaluže\">Žíznivý kůň skákal přes kaluže</X>");
            assertEq(xml, KXmlUtils.parseXml(s).getDocumentElement());
        } catch (IOException |  RuntimeException ex) {fail(ex);}
        try { // test Code units vs code points
            for (String encoding : new String[]{"UTF-8", "UTF-16", "US-ASCII", "ISO-8859-2", "windows-1250"}) {
                for (int cp : new int[] {0x1F600, 0x1D11E, 0x20000, 0x10FFFF}) { //code points
                    String text = new String(Character.toChars(cp));
                    doc = KXmlUtils.newDocument();
                    el = doc.createElement("a");
                    el.setAttribute("b", text);
                    el.appendChild(doc.createTextNode(text));
                    doc.appendChild(el);
                    StringWriter sw = new StringWriter();
                    KXmlUtils.writeXml(sw, encoding, el, null, true, false, false);
                    xml = sw.toString();
                    Element el1 = KXmlUtils.parseXml(xml).getDocumentElement();
                    if (el.getAttribute("b").equals(el1.getAttribute("b"))
                        && el.getTextContent().equals(el1.getTextContent())) {
                        continue;
                    }
                    fail(encoding + ", cp: " + cp + ", U+" + Integer.toHexString(cp).toUpperCase()
                        + "\nhigh: "+Integer.toHexString(text.charAt(0))+", low:"+Integer.toHexString(text.charAt(1))
                        + "\nXML:\n" + xml);
                }
            }
        } catch (Exception ex) {fail(ex);}
    }

    /** Run test
     * @param args the command line arguments
     */
    public static void main(String... args) {
//		org.xdef.xml.KXmlUtils.setDOMImplementation("javax",true,true);
        if (runTest(args) > 0) {System.exit(1);}
    }
}
