package org.xdef.impl.compile;

import org.xdef.msg.XDEF;
import org.xdef.XDValue;
import org.xdef.impl.code.DefDecimal;
import org.xdef.impl.code.DefBoolean;
import org.xdef.impl.code.DefDouble;
import org.xdef.impl.code.DefLong;
import org.xdef.impl.code.DefString;
import org.xdef.impl.XOccurrence;
import org.xdef.sys.Report;
import org.xdef.sys.SBuffer;
import org.xdef.sys.SPosition;
import org.xdef.sys.SUtils;
import org.xdef.sys.StringParser;
import java.util.LinkedHashMap;
import java.util.Map;
import static org.xdef.XDValueID.XD_ANYURI;
import static org.xdef.XDValueID.XD_BNFGRAMMAR;
import static org.xdef.XDValueID.XD_BNFRULE;
import static org.xdef.XDValueID.XD_BOOLEAN;
import static org.xdef.XDValueID.XD_BYTES;
import static org.xdef.XDValueID.XD_CHAR;
import static org.xdef.XDValueID.XD_CONTAINER;
import static org.xdef.XDValueID.XD_DATETIME;
import static org.xdef.XDValueID.XD_DECIMAL;
import static org.xdef.XDValueID.XD_DOUBLE;
import static org.xdef.XDValueID.XD_DURATION;
import static org.xdef.XDValueID.XD_ELEMENT;
import static org.xdef.XDValueID.XD_EMAIL;
import static org.xdef.XDValueID.XD_EXCEPTION;
import static org.xdef.XDValueID.XD_GPSPOSITION;
import static org.xdef.XDValueID.XD_INPUT;
import static org.xdef.XDValueID.XD_LONG;
import static org.xdef.XDValueID.XD_NAMEDVALUE;
import static org.xdef.XDValueID.XD_OBJECT;
import static org.xdef.XDValueID.XD_OUTPUT;
import static org.xdef.XDValueID.XD_PARSER;
import static org.xdef.XDValueID.XD_PARSERESULT;
import static org.xdef.XDValueID.XD_PRICE;
import static org.xdef.XDValueID.XD_REGEX;
import static org.xdef.XDValueID.XD_REGEXRESULT;
import static org.xdef.XDValueID.XD_REPORT;
import static org.xdef.XDValueID.XD_RESULTSET;
import static org.xdef.XDValueID.XD_SERVICE;
import static org.xdef.XDValueID.XD_STATEMENT;
import static org.xdef.XDValueID.XD_STRING;
import static org.xdef.XDValueID.XD_XMLWRITER;
import static org.xdef.XDValueID.XD_XPATH;
import static org.xdef.XDValueID.XD_XQUERY;
import static org.xdef.XDValueID.XM_MODEL;
import org.xdef.impl.XCodeDescriptor;
import org.xdef.impl.XElement;
import org.xdef.impl.code.DefBigInteger;
import static org.xdef.model.XMNode.XMATTRIBUTE;
import static org.xdef.model.XMNode.XMELEMENT;
import static org.xdef.model.XMNode.XMTEXT;
import static org.xdef.sys.SParser.NOCHAR;

/** XScriptParser - lexical parser for the symbols of XD script. Before parsing all macros are expanded.
 * @author  Vaclav Trojan
 */
public class XScriptParser extends StringParser implements org.xdef.XDValueID {
    /** Hexadecimal digits and "_" (used in readNumber method). */
    private final static String HEX_DIGITS = "0123456789abcdefABCDEF_";
    /** Decimal digits and "_" (used in readNumber method). */
    private final static String DEC_DIGITS = "0123456789_";
    /** Accepted escape characters. */
    private final static String ESC_CHARS = "nrt'\"\\u";
    /** Converted escape characters. */
    private final static String ESC_CHAR_RESULTS = "\n\r\t'\"\\";
    // Basic alphabet
    public static final char UNDEF_SYM = 1000;
    public static final char ASSGN_SYM = '=';
    public static final char EQ_SYM = 1001; // "=="
    public static final char NE_SYM = 1002; // "!="
    public static final char LT_SYM = '<';
    public static final char LE_SYM = 1003; // "<="
    public static final char LSH_SYM = 1004; // "<<"
    public static final char LSH_EQ_SYM = 1005; // "<<="
    public static final char GT_SYM = '>';
    public static final char GE_SYM = 1006; // ">="
    public static final char RSH_SYM = 1007; // ">>"
    public static final char RSH_EQ_SYM = 1008; // ">>="
    public static final char RRSH_SYM = 1009; // ">>>"
    public static final char RRSH_EQ_SYM = 1010; // ">>>="
    public static final char DIV_SYM = '/';
    public static final char DIV_EQ_SYM = 1011; // "/="
    public static final char MUL_SYM = '*';
    public static final char MUL_EQ_SYM = 1012; // "*="
    public static final char MOD_SYM = '%';
    public static final char MOD_EQ_SYM = 1013; // "%="
    public static final char AND_SYM = '&';
    public static final char AND_EQ_SYM = 1014; // "&="
    public static final char PLUS_SYM = '+';
    public static final char INC_SYM = 1015; // "++"
    public static final char PLUS_EQ_SYM = 1016; // "+="
    public static final char MINUS_SYM = '-';
    public static final char DEC_SYM = 1017; // "--"
    public static final char MINUS_EQ_SYM = 1018; // "-="
    public static final char OR_SYM = '|';
    public static final char OR_EQ_SYM = 1019; // "|="
    public static final char XOR_SYM = '^';
    public static final char XOR_EQ_SYM = 1020; // "^="
    public static final char DOT_SYM = '.';
    public static final char DDOT_SYM = 1021; // ".."
    public static final char OOR_SYM = 1023; // "||"
    public static final char AAND_SYM = 1024; // "&&"
    public static final char ASK_SYM = '?';
    public static final char NUMSIGN_SYM = '#';
    public static final char ATCHAR_SYM = '@';
    public static final char DOLAR_SYM = '$';
    public static final char NEG_SYM = '~';
    public static final char NOT_SYM = '!';
    public static final char LPAR_SYM = '(';
    public static final char RPAR_SYM = ')';
    public static final char LSQ_SYM = '[';
    public static final char RSQ_SYM = ']';
    public static final char COMMA_SYM = ',';
    public static final char COLON_SYM = ':';
    public static final char SEMICOLON_SYM = ';';
    public static final char BEG_SYM = '{';
    public static final char END_SYM = '}';
    // XScript statement keywords
    public static final char IF_SYM = 1101;
    public static final char ELSE_SYM = 1102;
    public static final char DO_SYM = 1103;
    public static final char WHILE_SYM = 1104;
    public static final char BREAK_SYM = 1105;
    public static final char CONTINUE_SYM = 1106;
    public static final char SWITCH_SYM = 1107;
    public static final char CASE_SYM = 1108;
    public static final char FOR_SYM = 1109;
    public static final char RETURN_SYM = 1110;
    public static final char DEFAULT_SYM = 1112;
    public static final char TRY_SYM = 1113;
    public static final char CATCH_SYM = 1114;
    public static final char THROW_SYM = 1115;
    public static final char FINAL_SYM = 1116;
    public static final char EXTERNAL_SYM = 1117;
    public static final char NEW_SYM = 1118;
    // XSctipt action names
    public static final char FIXED_SYM = 1301;
    public static final char REQUIRED_SYM = 1302;
    public static final char OPTIONAL_SYM = 1303;
    public static final char IGNORE_SYM = 1304;
    public static final char ILLEGAL_SYM = 1305;
    public static final char OCCURS_SYM = 1310;
    public static final char ON_TRUE_SYM = 1311;
    public static final char ON_FALSE_SYM = 1312;
    public static final char ON_XML_ERROR_SYM = 1313;
    public static final char ON_ABSENCE_SYM = 1314;
    public static final char ON_EXCESS_SYM = 1315;
    public static final char ON_START_ELEMENT_SYM = 1316;
    public static final char ON_ILLEGAL_ATTR_SYM = 1317;
    public static final char ON_ILLEGAL_TEXT_SYM = 1318;
    public static final char ON_ILLEGAL_ELEMENT_SYM = 1319;
    public static final char ON_ILLEGAL_ROOT_SYM = 1320;
    public static final char CREATE_SYM = 1321;
    public static final char INIT_SYM = 1322;
    public static final char OPTION_SYM = 1323;
    public static final char OPTIONS_SYM = 1324;
    public static final char REF_SYM = 1325;
    public static final char MATCH_SYM = 1326;
    public static final char FINALLY_SYM = 1327;
    public static final char FORGET_SYM = 1328;
    public static final char TEMPLATE_SYM = 1329;
    public static final char TYPE_SYM = 1330;
    public static final char UNIQUE_SET_SYM = 1331;
    public static final char VAR_SYM = 1333;
    public static final char IMPLEMENTS_SYM = 1335;
    public static final char USES_SYM = 1336;
    public static final char COMPONENT_SYM = 1337;
    public static final char CHECK_SYM = 1338;
    // Constants identifiers
    public static final char TRUE_SYM = 1401;
    public static final char FALSE_SYM = 1402;
    public static final char PI_SYM = 1403;
    public static final char E_SYM = 1404;
    public static final char MAXINT_SYM = 1405;
    public static final char MININT_SYM = 1406;
    public static final char MAXFLOAT_SYM = 1407;
    public static final char MINFLOAT_SYM = 1408;
    public static final char NEGATIVE_INFINITY_SYM = 1409;
    public static final char POSITIVE_INFINITY_SYM = 1410;
    public static final char NOT_A_NUMBER_SYM = 1411;
    public static final char NULL_SYM = 1412;
    public static final char CONSTANT_SYM = 1501;
    public static final char IDENTIFIER_SYM = 1502;
    public static final char REFERENCE_SYM = 1503;
    // Type ids
    private static final char BASE_ID = 1600;
    public static final char LONG_ID_SYM = (char) (BASE_ID + XD_LONG);
    public static final char DECIMAL_ID_SYM = (char) (BASE_ID + XD_DECIMAL);
    public static final char BOOLEAN_ID_SYM = (char) (BASE_ID + XD_BOOLEAN);
    public static final char FLOAT_ID_SYM = (char) (BASE_ID + XD_DOUBLE);
    public static final char STRING_ID_SYM = (char) (BASE_ID + XD_STRING);
    public static final char DATETIME_ID_SYM = (char) (BASE_ID + XD_DATETIME);
    public static final char DURATION_ID_SYM = (char) (BASE_ID + XD_DURATION);
    public static final char CONTEXT_ID_SYM = (char) (BASE_ID + XD_CONTAINER);
    public static final char REGEX_ID_SYM = (char) (BASE_ID + XD_REGEX);
    public static final char REGEXRESULT_ID_SYM =(char)(BASE_ID+XD_REGEXRESULT);
    public static final char BNFGRAMMAR_ID_SYM = (char) (BASE_ID+XD_BNFGRAMMAR);
    public static final char BNFRULE_ID_SYM = (char) (BASE_ID + XD_BNFRULE);
    public static final char INSTREAM_ID_SYM = (char) (BASE_ID + XD_INPUT);
    public static final char OUTSTREAM_ID_SYM = (char) (BASE_ID + XD_OUTPUT);
    public static final char CHAR_ID_SYM = (char) (BASE_ID + XD_CHAR);
    public static final char EMAIL_ID_SYM = (char) (BASE_ID + XD_EMAIL);
    public static final char GPS_ID_SYM = (char) (BASE_ID + XD_GPSPOSITION);
    public static final char PRICE_ID_SYM = (char) (BASE_ID + XD_PRICE);
    public static final char URI_ID_SYM = (char) (BASE_ID + XD_ANYURI);
    public static final char BYTES_ID_SYM = (char) (BASE_ID + XD_BYTES);
    public static final char ELEMENT_ID_SYM = (char) (BASE_ID + XD_ELEMENT);
    public static final char EXCEPTION_ID_SYM = (char) (BASE_ID + XD_EXCEPTION);
    public static final char REPORT_ID_SYM = (char) (BASE_ID + XD_REPORT);
    public static final char XPATH_EXPR_ID_SYM = (char) (BASE_ID + XD_XPATH);
    public static final char XQUERY_EXPR_ID_SYM = (char) (BASE_ID + XD_XQUERY);
    public static final char PARSER_ID_SYM = (char) (BASE_ID + XD_PARSER);
    public static final char PARSERESULT_ID_SYM =(char)(BASE_ID+XD_PARSERESULT);
    public static final char SERVICE_ID_SYM = (char) (BASE_ID + XD_SERVICE);
    public static final char STATEMENT_ID_SYM = (char) (BASE_ID + XD_STATEMENT);
    public static final char RESULTSET_ID_SYM = (char) (BASE_ID + XD_RESULTSET);
    public static final char XMODEL_ID_SYM = (char) (BASE_ID + XM_MODEL);
    public static final char NAMED_ID_SYM = (char) (BASE_ID + XD_NAMEDVALUE);
    public static final char XMLWRITER_ID_SYM = (char) (BASE_ID + XD_XMLWRITER);
    public static final char OBJECT_ID_SYM = (char) (BASE_ID + XD_OBJECT);
    /** Symbols which separates sections in the X-script. */
    public static final String SCRIPT_SEPARATORS = new String(new char[] {
        OPTIONS_SYM,
        REQUIRED_SYM,
        OPTIONAL_SYM,
        FIXED_SYM,
        IGNORE_SYM,
        ILLEGAL_SYM,
        OCCURS_SYM,
        ON_TRUE_SYM,
        ON_FALSE_SYM,
        ON_ABSENCE_SYM,
        ON_EXCESS_SYM,
        ON_ILLEGAL_ATTR_SYM,
        ON_ILLEGAL_TEXT_SYM,
        ON_ILLEGAL_ELEMENT_SYM,
        MATCH_SYM,
        CREATE_SYM,
        INIT_SYM,
        FINALLY_SYM,
        FORGET_SYM});
    /** Name of actual X-definition. */
    public String _actDefName;
    /** Array of X-definitions names from where to accept local declarations. */
    public String[] _importLocals;
    /** Version of X-definition (see XD2_0, XD3_1, XD3_2, XD4_0). */
    public byte _xdVersion;
    /** Last parsed identifier */
    public String _idName;
    /** parsed value (integer, float, string). */
    public XDValue _parsedValue;
    /** parsed symbol id. */
    public char _sym;
    /** Parsed unary minus. */
    public boolean _unaryMinus;
    /** XML version (10 -&gt; "1.0", 11 -&gt; "1.1" )*/
    public byte _xmlVersion;
    /** Saved position of last symbol (for error reports) */
    private SPosition _lastSPos;
    /** Actual XPath position. */
    private String _xpath;
    private static final String KEYWORDS = ";" +
        // script command names
        IF_SYM + ";if;" +
        ELSE_SYM + ";else;" +
        DO_SYM + ";do;" +
        WHILE_SYM + ";while;" +
        CONTINUE_SYM + ";continue;" +
        BREAK_SYM + ";break;" +
        SWITCH_SYM + ";switch;" +
        CASE_SYM + ";case;" +
        FOR_SYM + ";for;" +
        RETURN_SYM + ";return;" +
        TRY_SYM + ";try;" +
        CATCH_SYM + ";catch;" +
        THROW_SYM + ";throw;" +
        // script keywords
        FINAL_SYM + ";final;" +
        EXTERNAL_SYM + ";external;" +
        NEW_SYM + ";new;" +
        FIXED_SYM + ";fixed;" +
        REQUIRED_SYM + ";required;" +
        OPTIONAL_SYM + ";optional;" +
        IGNORE_SYM + ";ignore;" +
        ILLEGAL_SYM + ";illegal;" +
        OCCURS_SYM + ";occurs;" +
        ON_FALSE_SYM + ";onFalse;" +
        ON_FALSE_SYM + ";onError;" + //alias of onFalse
        ON_ABSENCE_SYM + ";onAbsence;" +
        DEFAULT_SYM + ";default;" +
        ON_EXCESS_SYM + ";onExcess;" +
        ON_ILLEGAL_ATTR_SYM + ";onIllegalAttr;" +
        ON_ILLEGAL_TEXT_SYM + ";onIllegalText;" +
        ON_ILLEGAL_ELEMENT_SYM + ";onIllegalElement;" +
        ON_ILLEGAL_ROOT_SYM + ";onIllegalRoot;" +
        ON_START_ELEMENT_SYM + ";onStartElement;" +
        ON_TRUE_SYM + ";onTrue;" +
        ON_XML_ERROR_SYM + ";onXmlError;" +
        CREATE_SYM + ";create;" +
        INIT_SYM + ";init;" +
        OPTIONS_SYM + ";options;" +
        OPTIONS_SYM + ";option;" +  //allow also this
        REF_SYM + ";ref;" +
        MATCH_SYM + ";match;" +
        FINALLY_SYM + ";finally;" +
        FORGET_SYM + ";forget;" +
        TEMPLATE_SYM + ";template;" +
        TYPE_SYM + ";type;" +
        UNIQUE_SET_SYM + ";uniqueSet;" +
        VAR_SYM + ";var;" +
        IMPLEMENTS_SYM + ";implements;" +
        USES_SYM + ";uses;" +
        COMPONENT_SYM + ";component;"+
        CHECK_SYM + ";CHECK;"+
        // Aliases for relational and logical operators
        EQ_SYM + ";EQ;" +
        NE_SYM + ";NE;" +
        LT_SYM + ";LT;" +
        LE_SYM + ";LE;" +
        GT_SYM + ";GT;" +
        GE_SYM + ";GE;" +
        LSH_SYM + ";LSH;" +
        RSH_SYM + ";RSH;" +
        RRSH_SYM + ";RRSH;" +
        AND_SYM + ";AND;" +
        OR_SYM + ";OR;" +
        XOR_SYM + ";XOR;" +
        MOD_SYM + ";MOD;" +
        NOT_SYM + ";NOT;" +
        NEG_SYM + ";NEG;" +
        OOR_SYM + ";OOR;" +
        AAND_SYM + ";AAND;" +
        AND_EQ_SYM + ";ANDEQ;" +
        LSH_EQ_SYM + ";LSHEQ;" +
        RSH_EQ_SYM + ";RSHEQ;" +
        RRSH_EQ_SYM + ";RRSHEQ;" +
        MOD_EQ_SYM + ";MODEQ;" +
        OR_EQ_SYM + ";OREQ;" +
        XOR_EQ_SYM + ";XOREQ;" +
        //Predefined constants
        TRUE_SYM + ";true;" +
        FALSE_SYM + ";false;" +
        PI_SYM + ";$PI;" + //Math.PI
        E_SYM + ";$E;" + //Math.E
        MININT_SYM + ";$MININT;" + //Long.MIN_VALUE
        MAXINT_SYM + ";$MAXINT;" + //Long.MAX_VALUE
        MINFLOAT_SYM + ";$MINFLOAT;" + //Double.MIN_VALUE
        MAXFLOAT_SYM + ";$MAXFLOAT;" + //Double.MAX_VALUE
        NEGATIVE_INFINITY_SYM + ";$NEGATIVEINFINITY;"+//Double.NEGATIVE_INFINITY
        POSITIVE_INFINITY_SYM + ";$POSITIVEINFINITY;"+//Double.POSITIVE_INFINITY
        NOT_A_NUMBER_SYM + ";$NaN;" +
        NULL_SYM + ";null;" +
        // Names of Value types
        BNFGRAMMAR_ID_SYM + ";$BNFGRAMMAR;" +
        BNFRULE_ID_SYM + ";$BNFRULE;" +
        BOOLEAN_ID_SYM + ";$BOOLEAN;" +
        BYTES_ID_SYM + ";$BYTES;" +
        CHAR_ID_SYM + ";$CHAR;" +
        CONTEXT_ID_SYM + ";$CONTTAINER;" +
        DATETIME_ID_SYM + ";$DATETIME;" +
        DURATION_ID_SYM + ";$DURATION;" +
        ELEMENT_ID_SYM + ";$ELEMENT;" +
        EXCEPTION_ID_SYM + ";$EXCEPTION;" +
        LONG_ID_SYM + ";$INT;" +
        DECIMAL_ID_SYM + ";$DECIMAL;" +
        EMAIL_ID_SYM + ";$EMAIL;" +
        FLOAT_ID_SYM + ";$FLOAT;" +
        INSTREAM_ID_SYM + ";$INPUT;" +
        GPS_ID_SYM + ";$GPS;" +
        NAMED_ID_SYM + ";$NAMEDVALUE;" +
        OBJECT_ID_SYM + ";$OBJECT;" +
        OUTSTREAM_ID_SYM + ";$OUTPUT;" +
        PARSER_ID_SYM + ";$PARSER;" +
        PARSERESULT_ID_SYM + ";$PARSERESULT;" +
        PRICE_ID_SYM + ";$PRICE;" +
        REGEX_ID_SYM + ";&REGEX;" +
        REGEXRESULT_ID_SYM + ";&REGEXRESULT;" +
        REPORT_ID_SYM + ";$REPORT;" +
        RESULTSET_ID_SYM + ";$RESULTSET;" +
        SERVICE_ID_SYM + ";$SERVICE;" +
        STATEMENT_ID_SYM + ";$STATEMENT;" +
        STRING_ID_SYM + ";$STRING;" +
        URI_ID_SYM + ";$URI;" +
        XPATH_EXPR_ID_SYM + ";$XPATH;" +
        XQUERY_EXPR_ID_SYM + ";$XQUERY;" +
        XMLWRITER_ID_SYM + ";$XMLWRITER;";
    /** Table to convert base symbols to the source form. */
    private static final Map<Character, String> BASESYMBOLTABLE = new LinkedHashMap<>();

    static {
        BASESYMBOLTABLE.put(CONSTANT_SYM, "constant");
        BASESYMBOLTABLE.put(IDENTIFIER_SYM, "identifier");
        BASESYMBOLTABLE.put(REFERENCE_SYM, "reference specification");
        BASESYMBOLTABLE.put(AAND_SYM, "&&");
        BASESYMBOLTABLE.put(OOR_SYM, "||");
        BASESYMBOLTABLE.put(EQ_SYM, "==");
        BASESYMBOLTABLE.put(NE_SYM, "!=");
        BASESYMBOLTABLE.put(GE_SYM, ">=");
        BASESYMBOLTABLE.put(LE_SYM, "<=");
        BASESYMBOLTABLE.put(DDOT_SYM, "..");
        BASESYMBOLTABLE.put(LSH_SYM, "<<");
        BASESYMBOLTABLE.put(RSH_SYM, ">>");
        BASESYMBOLTABLE.put(RRSH_SYM, ">>>");
        BASESYMBOLTABLE.put(PLUS_EQ_SYM, "+=");
        BASESYMBOLTABLE.put(MINUS_EQ_SYM, "-=");
        BASESYMBOLTABLE.put(OR_EQ_SYM, "|=");
        BASESYMBOLTABLE.put(MUL_EQ_SYM, "*=");
        BASESYMBOLTABLE.put(DIV_EQ_SYM, "/=");
        BASESYMBOLTABLE.put(MOD_EQ_SYM, "%=");
        BASESYMBOLTABLE.put(AND_EQ_SYM, "&=");
        BASESYMBOLTABLE.put(XOR_EQ_SYM, "^=");
        BASESYMBOLTABLE.put(UNDEF_SYM, "UNDEFINED SYMBOL");
    }

    /** Creates a new instance of ScriptParser.
     * @param xmlVersion XML version (1.0 or 1.1);
     * see StringParser.XMLVER1_0, StringParser.XMLVER1_1.
     */
    public XScriptParser(final byte xmlVersion) {
        super();
        super.setLineInfoFlag(true); // generate line information
        _xmlVersion = xmlVersion;
        _actDefName = "";
        _importLocals = new String[0];
    }

////////////////////////////////////////////////////////////////////////////////
// Script parsing methods.
////////////////////////////////////////////////////////////////////////////////
    /** Set source buffer to parser and expand macros.
     * @param source buffer with source code.
     * @param actDefName name of actually processed X-definition.
     * @param importLocal array of X-definition names to accept locals.
     * @param xdVersion version ID of X-definition.
     * @param xpath XPath to source.
     */
    public final void setSource(final SBuffer source,
        final String actDefName,
        final String[] importLocal,
        final byte xdVersion,
        final String xpath) {
        _actDefName = actDefName;
        _xpath = xpath;
        _importLocals = importLocal != null ? importLocal
            : actDefName == null ? new String[] {actDefName + '#'} : new String[0];
        _xdVersion = xdVersion;
        if (source != null) {
            setSourceBuffer(source);
        } else {
            setSourceBuffer("");
        }
        setLastPosition();
    }

    /** Set last position for error reporting. */
    final void setLastPosition() {_lastSPos = new SPosition(this);}

    /** Get last position for error reporting.
     * @return source position.
     */
    public final SPosition getLastPosition() {return _lastSPos;}

    /** Skip all white spaces and comments. */
    public final void skipBlanksAndComments() {
        if (!chkBufferIndex()) {
            return;
        }
        for (;;) {
            char ch;
            if ((ch = getCurrentChar())==' '||ch=='\t'||ch=='\n'||ch=='\r') {
                if (ch == '\n') {
                    setNewLine();
                }
                while (incBufIndex()>=0 && ((ch=getCurrentChar())==' ' || ch=='\t' || ch=='\n' || ch=='\r')){}
            }
            if (ch != '/' || getIndex() + 1 >= getEndBufferIndex()) {
                return;
            }
            if ((ch = getCharAtPos(getIndex() + 1)) == '*') {
                SPosition lastpos = _lastSPos;
                setLastPosition();
                if (isToken("/*/")) {
                    error(XDEF.XDEF401); //Unclosed comment in the script
                    _lastSPos = lastpos;
                    continue;
                } else if (findTokenAndSkip("*/")) {
                    _lastSPos = lastpos;
                    continue;
                } else {
                    error(XDEF.XDEF401); //Unclosed comment in the script
                    _lastSPos = lastpos;
                    setEos();
                }
            } else if (ch == '/') { // line comment ("//")
                SPosition lastpos = _lastSPos;
                setLastPosition();
                error(XDEF.XDEF400); //'//' comment is not allowed in the script
                _lastSPos = lastpos;
                if (skipToNextLine() || eos()) {
                    continue;
                }
                setEos();
            }
            return;
        }
    }

    /** If follows "(" then after last dot should follow a method name. So, set as the actual character
     * the dot and remove is from the identifier.
     */
    final void separateMethodNameFromIdentifier() {
        int i = _idName.lastIndexOf('.');
        if (i > 0) {//contains '.'
            int pos = getIndex();
            skipBlanksAndComments();
            if (getCurrentChar() == '(') { //follows "(" => method name
                //we remove last part of the identifier and we set position to '.'
                pos -= _idName.length() - i;
                _idName = _idName.substring(0, i);
                setIndex(pos);//set position to dot
            }
        }
    }

    /** Read next lexical symbol.
     * @return id of parsed symbol and save it to _sym. If the symbol was an identifier, then the identifier is stored
     * to _idName. If it is a keyword the corresponding id is returned. If it was a constant
     * the parsed constant to _parsedValue.
     */
    public final char nextSymbol() {
        skipBlanksAndComments(); //skip blanks and comments
        if (!chkBufferIndex()) {
            return _sym = NOCHAR;
        }
        setLastPosition();
        if (_sym == REF_SYM) {
            // after "ref" keyword read reference name!
            if (!isXModelPosition()) {
                return _sym = UNDEF_SYM;
            } else {
                _idName = getParsedString();
                return _sym = REFERENCE_SYM;
            }
        }
        char ch;
        switch (ch = peekChar()) {
            case '.': if (isChar('.')) return _sym = DDOT_SYM;
            case '(':
            case ')':
            case '[':
            case ']':
            case '{':
            case '}':
            case ',':
            case ':':
            case ';':
            case '?':
            case '~':
            case '#': return _sym = ch;
            case '<':
            case '>':
                if (isChar(ch)) {
                    if (isChar('=')) {
                        return _sym = ch == '<' ? LSH_EQ_SYM : RSH_EQ_SYM;
                    }
                    if (ch == '<') {
                        return _sym = LSH_SYM;
                    }
                    if (!isChar('>')) {
                        return _sym = RSH_SYM;
                    }
                    return _sym = isChar('=') ? RRSH_EQ_SYM : RRSH_SYM;
                } else if (ch != '=') {
                    return _sym = ch;
                }
                return _sym = nextChar() == '<' ? LE_SYM : GE_SYM;
            case '=':
            case '!': return _sym = isChar('=') ? ch == '=' ? EQ_SYM : NE_SYM : ch;
            case '+':
            case '-':
                if (isChar(ch)) {
                    return _sym = ch == '+' ? INC_SYM :  DEC_SYM;
                } else if (isChar('=')) {
                    return _sym = ch == '+' ? PLUS_EQ_SYM : MINUS_EQ_SYM;
                }
                return _sym = ch;
            case '&':
            case '|':
                if (isChar(ch)) { // '&&' or '||'
                    return _sym = ch == '&' ? AAND_SYM : OOR_SYM;
                }
            case '/':
            case '*':
            case '^': //XOR
            case '%': //MOD
                if (isChar('=')) {
                    switch (ch) { // "&=", "|=", "/=", "*=", "%="
                        case '&': return _sym = AND_EQ_SYM;
                        case '|': return _sym = OR_EQ_SYM;
                        case '/': return _sym = DIV_EQ_SYM;
                        case '*': return _sym = MUL_EQ_SYM;
                        case '^': return _sym = XOR_EQ_SYM;
                    }
                    return _sym = MOD_EQ_SYM; // '%'
                }
                return _sym = ch;
            case '@': {
                if (!isXMLName(_xmlVersion)) {
                    error(XDEF.XDEF402); //Name of attribute expected
                }
                _idName = getParsedString();
                separateMethodNameFromIdentifier();
                return _sym = ATCHAR_SYM;
            }
            case '\'':
            case '"': // string literal
                readStringLiteral(ch);
                return _sym = CONSTANT_SYM;
            case '0':
            case '1':
            case '2':
            case '3':
            case '4':
            case '5':
            case '6':
            case '7':
            case '8':
            case '9':
                readNumber(ch);
                return _sym = CONSTANT_SYM;
            default: {
                boolean wasDollar;
                if (!(wasDollar = ch == '$')) {
                    setIndex(getIndex() - 1);
                }
                if (!isXMLName(_xmlVersion)) {
                    return _sym = UNDEF_SYM;
                }
                String s = wasDollar ? '$' + getParsedString() : getParsedString();
                if (s.endsWith("--")) {
                    setIndex(getIndex() - 2);//set position before "--"
                    s = s.substring(0, s.length() - 2);
                } else if (s.endsWith(":") || s.endsWith(".")) {
                    s = s.substring(0, s.length() - 1);
                    setIndex(getIndex() - 1);//set position before ":"
                }
                // find keyword index
                int keyindex = KEYWORDS.indexOf(';' + s + ';');
                if (keyindex < 0) { //not found
                    _idName = s;
                    return _sym = IDENTIFIER_SYM;
                }
                switch (keyindex = KEYWORDS.charAt(keyindex - 1)) {
                    case TRUE_SYM: _parsedValue = new DefBoolean(true); return _sym = CONSTANT_SYM;
                    case FALSE_SYM: _parsedValue = new DefBoolean(false); return _sym = CONSTANT_SYM;
                    case PI_SYM: _parsedValue = new DefDouble(Math.PI); return _sym = CONSTANT_SYM; //3.14159
                    case E_SYM: _parsedValue = new DefDouble(Math.E); return _sym = CONSTANT_SYM; //2.7182818
                    case MAXFLOAT_SYM:
                        _parsedValue = new DefDouble(Double.MAX_VALUE); return _sym=CONSTANT_SYM;
                    case MINFLOAT_SYM:
                        _parsedValue = new DefDouble(Double.MIN_VALUE); return _sym = CONSTANT_SYM;
                    case NEGATIVE_INFINITY_SYM:
                        _parsedValue = new DefDouble(Double.NEGATIVE_INFINITY); return _sym = CONSTANT_SYM;
                    case POSITIVE_INFINITY_SYM:
                        _parsedValue = new DefDouble(Double.POSITIVE_INFINITY); return _sym = CONSTANT_SYM;
                    case MAXINT_SYM: _parsedValue = new DefLong(Long.MAX_VALUE); return _sym = CONSTANT_SYM;
                    case MININT_SYM: _parsedValue = new DefLong(Long.MIN_VALUE); return _sym = CONSTANT_SYM;
                    case LSH_SYM:
                    case RSH_SYM:
                    case RRSH_SYM:
                    case AND_SYM:
                    case OR_SYM:
                    case XOR_SYM:
                    case MOD_SYM:
                        if (getCurrentChar() == '=') {
                            setIndex(getIndex() + 1); // ????????????????????
                            switch (keyindex) {
                                case LSH_SYM: return _sym = LSH_EQ_SYM;  //<<=
                                case RSH_SYM: return _sym = RSH_EQ_SYM; //>>=
                                case RRSH_SYM: return _sym = RRSH_EQ_SYM; //>>>=
                                case AND_SYM: return _sym = AND_EQ_SYM; //&=
                                case OR_SYM: return _sym = OR_EQ_SYM; //!=
                                case XOR_SYM: return _sym = XOR_EQ_SYM; //^=
                                case MOD_SYM: return _sym = MOD_EQ_SYM; //%=
                            }
                        }
                        return _sym = (char) keyindex;
                    default:
                        if (keyindex < BASE_ID || keyindex > BASE_ID+CompileBase.XD_UNDEF) {
                            return _sym = (char) keyindex;//parser ID(see above)
                        }
                        _parsedValue = new DefLong(keyindex - BASE_ID);//type ID
                        return _sym = CONSTANT_SYM;
                } // end of switch (sym.charValue())
            } // default
        } // end of switch (ch = peekChar())
    }

    /** get parsed symbol ID.
     * @return parsed symbol ID.
     */
    public final char parsedSymbol() {return _sym;}

    /** get parsed identifier.
     * @return parsed identifier.
     */
    public final String parsedIdentifier() {return _idName;}

    /** Get actual parsed value.
     * @return parsed value.
     */
    public final XDValue parsedValue() {return _parsedValue;}

    /** Parse XDPosition (of model).
     * modelPosition ::= (xdefName? "#")? (modelName ("/" modelName ("["number"]")?)* )?
     * @return true if XDPositione was parsed and set parseResult.
     */
    public final boolean isXModelPosition() {
        String xdName = _actDefName;
        String modelName = isChar('*') && !isChar('#') ? "*"
            : isXMLName(_xmlVersion) ? getParsedString() : "";
        if (isChar('#')) {
            xdName = modelName;
            if (isChar('*') && !isChar('/')) {
                modelName = "*";
            } else if (isXMLName(_xmlVersion)) {
                modelName = getParsedString();
                if (isChar('!') && isXMLName(_xmlVersion)) {
                    modelName += '!' + getParsedString();
                }
            } else {
                error(XDEF.XDEF104); //Name of model expected
                return false;
            }
        } else if (modelName.length() == 0){
            return false;
        }
        if (isChar('!')) {
            if (isXMLName(_xmlVersion)) {
                modelName += '!' + getParsedString();
            } else {
                error(XDEF.XDEF104); //Name of model expected
                return false;
            }
        }
        int pos = getIndex();
        while (isChar('/')) {
            boolean wasText;
            if (modelName.endsWith("!mixed") || modelName.endsWith("!choice") || modelName.endsWith("!sequence")) {
                if (isOneOfTokens("$mixed", "$choice", "?sequence") < 0) {
                    int ndx = modelName.indexOf('!');
                    String s = modelName.substring(ndx + 1);
                    modelName += "/$" + s + '/';
                    pos = getIndex();
                }
            }
            if ((wasText = isToken("$text")) || isXMLName(_xmlVersion)
                || isOneOfTokens("$mixed", "$choice", "$sequence") >= 0) {
                if (isChar('[')) {
                    if (isInteger()&& isChar(']')) {
                        continue;
                    } else {
                        error(XDEF.XDEF328); //Reference specification expected
                        return false;
                    }
                } else {
                    if (wasText) {
                        break;
                    }
                    continue;
                }
            } else if (isChar('@')) {
                if (isXMLName(_xmlVersion)) {
                    break;
                }
            }
            return false;
        }
        if (getIndex() > pos) {
            modelName += getParsedBufferPartFrom(pos);
        }
        setParsedString(xdName + '#' + modelName);
        return true;
    }

    /** Read number. Result is saved to _parsedValue.
     * @param ch first character.
     */
    private void readNumber(char ch) {
        int startNumber = getIndex();
        char c = ch;
        if (ch=='0' && ((c = getCurrentChar())=='x' || c=='X' || c=='d' || c=='D' || c=='i' || c=='I') ) {
            // hexadecimal number, decimal or big integer
            incBufIndex();
            if (c == 'd' || c == 'D') { // Decimal
                if ((c = getCurrentChar()) >= '0' && c <= '9') {
                    while ((DEC_DIGITS.indexOf(c = getCurrentChar())) >= 0) {
                        incBufIndex();
                    }
                    if (c == '.') {
                        incBufIndex();
                        while((DEC_DIGITS.indexOf(c = getCurrentChar())) >= 0) {
                            setIndex(getIndex() + 1);
                        }
                    }
                    if ((c == 'e' || c == 'E')) {
                        if (incBufIndex() > 0 && ((c = getCurrentChar()) == '-' || c == '+')) {
                            incBufIndex(); //sign
                        }
                        if ((c = getCurrentChar()) >= '0' && c <= '9') {
                            while((DEC_DIGITS.indexOf(getCurrentChar()))>=0){
                                incBufIndex();
                            }
                        }
                    }
                    String s =  getParsedBufferPartFrom(startNumber + 1);
                    s = SUtils.modifyString(s, "_", ""); // delete all "_"
                    if (_unaryMinus) {
                        s = '-' + s;
                    }
                    setParsedString(s);
                    try {
                        _parsedValue = new DefDecimal(s);
                        return;
                    } catch (Exception ex) {}
                }
                error(XDEF.XDEF409); //Decimal or BigInteger number error
                _parsedValue = new DefDecimal();
                return;
            } else if (c == 'i' || c == 'I') { // big integer
                if ((c = getCurrentChar()) >= '0' && c <= '9') {
                    while ((DEC_DIGITS.indexOf(getCurrentChar())) >= 0) {
                        incBufIndex();
                    }
                    String s =  getParsedBufferPartFrom(startNumber + 1);
                    s = SUtils.modifyString(s, "_", ""); // delete all "_"
                    if (_unaryMinus) {
                        s = '-' + s;
                    }
                    setParsedString(s);
                    try {
                        _parsedValue = new DefBigInteger(s);
                        return;
                    } catch (Exception ex) {}
                }
                error(XDEF.XDEF409); //Decimal or BigInteger number error
                _parsedValue = new DefDecimal();
                return;
            }
            long j = 0L;
            boolean wasdigit = false;
            boolean errorreported = false;
            int i;
            while ((i = HEX_DIGITS.indexOf(getCurrentChar())) >= 0) {
                incBufIndex();
                if (i > 15) {
                    if (i == 22) {
                        continue; // skip "_"
                    }
                    i -= 6; // capital letters ABCDEF
                }
                wasdigit = true;
                if ((j & 0xf000000000000000L) != 0 && !errorreported) {
                    error(XDEF.XDEF406); //Integer is too large
                    errorreported = true;
                } else {
                    j = (j << 4) + i;
                }
            }
            if (!wasdigit) {
                error(XDEF.XDEF407); //Hexadecimal digit expected
            }
            if (_unaryMinus) {
                j = -j;
                _unaryMinus = false;
            }
            _parsedValue = new DefLong(j);
            return;
        }
        while (DEC_DIGITS.indexOf(c = getCurrentChar()) >= 0) {
            incBufIndex();
        }
        if (((c == '.') || c == 'e' || c == 'E')) {
            int pos = getIndex();
            boolean wasDecPoint;
            if (wasDecPoint = c == '.') {
                if (incBufIndex() > 0 && DEC_DIGITS.indexOf(c = getCurrentChar()) >= 0) {
                    while (incBufIndex() > 0 &&
                        DEC_DIGITS.indexOf(c = getCurrentChar()) >= 0) {
                    }
                    if (!chkBufferIndex()) {
                        c = NOCHAR;
                    }
                    pos = getIndex();
                } else{//not digit after dec. point
                    setIndex(getIndex() - 1);
                    wasDecPoint = false;
                }
            }
            if ((c == 'e' || c == 'E')) {
                //exponent
                if (incBufIndex() > 0 && ((c = getCurrentChar()) == '-' || c == '+')) {
                    incBufIndex(); //sign
                }
                if ((c = getCurrentChar()) < '0' || c > '9') {
                    if (wasDecPoint) {
                        setIndex(pos);
                        try {
                            String s = getParsedBufferPartFrom(startNumber - 1);
                            s = SUtils.modifyString(s, "_", "");
                            setParsedString(s);
                            _parsedValue = new DefDouble(getParsedDouble());
                        } catch (RuntimeException ex) {
                            error(XDEF.XDEF408); //Float number error
                            _parsedValue = new DefDouble(0.0);
                        }
                        return;
                    }
                    //missing number after exponent
                    pos--;
                    if (wasDecPoint) {
                        try {
                            String s = getParsedBufferPartFrom(startNumber - 1);
                            s = SUtils.modifyString(s, "_", "");
                            setParsedString(s);
                            _parsedValue = new DefDouble(getParsedDouble());
                        } catch (RuntimeException ex) {
                            error(XDEF.XDEF408); //Float number error
                            _parsedValue = new DefDouble(0.0);
                        }
                        return;
                    }
                }
                while (incBufIndex() > 0 && DEC_DIGITS.indexOf(getCurrentChar()) >= 0){}
                try {
                    String s = getParsedBufferPartFrom(startNumber - 1);
                    s = SUtils.modifyString(s, "_", "");
                    setParsedString(s);
                    _parsedValue = new DefDouble(getParsedDouble());
                } catch (RuntimeException ex) {
                    error(XDEF.XDEF408); //Float number error
                    _parsedValue = new DefDouble(0.0);
                }
                return;
            }
            if (wasDecPoint) {
                try {
                    String s = getParsedBufferPartFrom(startNumber - 1);
                    s = SUtils.modifyString(s, "_", "");
                    setParsedString(s);
                    _parsedValue = new DefDouble(getParsedDouble());
                } catch (RuntimeException ex) {
                    error(XDEF.XDEF408); //Float number error
                    _parsedValue = new DefDouble(0.0);
                }
                return;
            }
        }
        long j = _unaryMinus ? '0' - ch :ch - '0';
        for (int i = startNumber; i < getIndex(); i++) {
            c = getCharAtPos(i);
            if (c == '_') {
                continue;
            }
            if (_unaryMinus) {
                //Long.MIN_VALUE / 10;
                if (j <= -922337203685477580L) {
                    if (j < -922337203685477580L || c > '8') {
                        error(XDEF.XDEF406); //Integer is too large
                        break;
                    }
                }
                j = j * 10 - (c - '0');
            } else {
                if (j >= 922337203685477580L) {
                    if (j > 922337203685477580L || c >'7') {
                        error(XDEF.XDEF406); //Integer is too large
                        break;
                    }
                }
                j = j * 10 + c - '0';
            }
        }
        _unaryMinus = false;
        _parsedValue = new DefLong(j);
    }

    /** Read literal. Result is saved to _parsedString.
     * @param delimiter first character.
     */
    private void readStringLiteral(final char delimiter) {
        int pos = getIndex();
        StringBuilder sb = new StringBuilder();
        while (true) {
            if (!chkBufferIndex()) {
                error(XDEF.XDEF403); //Unclosed string  specification
                _parsedValue = new DefString("");
                break;
            }
            char c = getCharAtPos(getIndex());
            incBufIndex();
            if (c == delimiter) {
                break;
            }
            if (c == '\n') {
                setNewLine();
            }
            if (c == '\\') {
                if (pos < getIndex() - 1) {
                    sb.append(getBufferPart(pos, getIndex() - 1));
                }
                if (eos()) {
                    error(XDEF.XDEF403); //Unclosed string specification
                    _parsedValue = new DefString("");
                    break;
                }
                int i = ESC_CHARS.indexOf(getCharAtPos(getIndex()));
                incBufIndex();
                if (i < 0) {
                    error(XDEF.XDEF405); //Illegal escape character
                    c = '?';
                } else if (i == 6) { // 'u'
                    int j, k = 0;
                    for (int n = 0; n < 4; n++) {
                        if ((j=HEX_DIGITS.indexOf(getCurrentChar())) < 0 || j == 22) { // "_" not allowed here
                            error(XDEF.XDEF404); //Incorrect UNICODE declared character
                            break;
                        }
                        incBufIndex();
                        k = k * 16 + (j > 15 ? j - 6 : j);
                    }
                    c = (char) k;
                } else {
                    c = ESC_CHAR_RESULTS.charAt(i);
                }
                sb.append(c);
                pos = getIndex();
            } else if (c == NOCHAR) {
                error(XDEF.XDEF403); //Unclosed string specification
                _parsedValue = new DefString("");
                break;
            }
        }
        if (pos < getIndex() - 1) {
            sb.append(getBufferPart(pos, getIndex() - 1));
        }
        _parsedValue = new DefString(sb.toString());
    }

    /** Parse occurrence.
     * XOccurrence::= "occurs" ? OccurrenceInterval
     * @param occ Container of occurrence.
     * @return true if occurrence was parsed
     */
    public final boolean isOccurrence(final XOccurrence occ) {
        boolean wasOccurs;
        if ((wasOccurs = _sym == OCCURS_SYM)) {
            nextSymbol();
        }
        boolean specified = isOccurrenceInterval(occ);
        if (wasOccurs && !specified) {
            error(XDEF.XDEF429); //After 'occurs' is expected the interval
        }
        return specified || wasOccurs;
    }

    /** Parse occurrence interval.
     * OccurrenceInterval ::= "?" | "*" | "+" | "required"
     *    | "unlimited" | "illegal" | "ignore" | IntegerLiteral [ ".." [IntegerLiteral]]
     * @param occ Container of occurrence.
     * @return true if occurrence interval was parsed
     */
    public final boolean isOccurrenceInterval(final XOccurrence occ) {
        boolean duplicated;
        switch (_sym) {
            case MUL_SYM:
                duplicated = occ.isSpecified();
                occ.setMinOccur(0);
                occ.setMaxOccur(Integer.MAX_VALUE);
                break;
            case PLUS_SYM:
                duplicated = occ.isSpecified();
                occ.setMinOccur(1);
                occ.setMaxOccur(Integer.MAX_VALUE);
                break;
            case REQUIRED_SYM:
                duplicated = occ.isSpecified();
                occ.setRequired();
                break;
            case ASK_SYM:
            case OPTIONAL_SYM:
                duplicated = occ.isSpecified();
                occ.setOptional();
                break;
            case IGNORE_SYM:
                duplicated = occ.isSpecified();
                occ.setIgnore();
                break;
            case ILLEGAL_SYM:
                duplicated = occ.isSpecified();
                occ.setIllegal();
                break;
            case CONSTANT_SYM:
                if (_parsedValue.getItemId() != XD_LONG) {
                    return false;
                }
                if (occ.isSpecified()) {
                    error(XDEF.XDEF422); //Duplicated script section
                }
                occ.setMinOccur(_parsedValue.intValue());
                occ.setMaxOccur(occ.minOccurs());
                if (nextSymbol() == DDOT_SYM) {
                    if (nextSymbol() == CONSTANT_SYM) {
                        if (_parsedValue.getItemId() != XD_LONG) {
                            error(XDEF.XDEF423, "int"); //Value of type '&{0}' expected
                        } else {
                            occ.setMaxOccur(_parsedValue.intValue());
                            if (occ.minOccurs() > occ.maxOccurs()) {
                                error(XDEF.XDEF427); //Maximum must be greater or equal to minimum
                            }
                        }
                        if (occ.minOccurs() == 0 && occ.maxOccurs() == 0) {
                            lightError(XDEF.XDEF428); //'occurs 0' is not allowed - use 'illegal'
                        }
                        nextSymbol();
                    } else {
                        if (_sym == MUL_SYM) {
                            nextSymbol();
                        }
                        occ.setMaxOccur(Integer.MAX_VALUE);
                    }
                }
                if (occ.minOccurs() == 0 && occ.maxOccurs() == 0) {
                    occ.setIllegal();
                }
                return true;
            default:
                return false;
        }
        if (duplicated) {
            error(XDEF.XDEF422); //Duplicated script section
        }
        nextSymbol();
        return true;
    }

    /** Check the semicolon and if it is not at the actual position then put the error message and skip to
     * specified symbols. If it is found then read next symbol and return true.
     * @param expected The string with symbols to which will be skipped the input source.
     * @return true if the symbol was at the actual position.
     */
    public final boolean checkSemicolon(final String expected) {
        if (_sym == SEMICOLON_SYM) {
            nextSymbol();
            return true;
        } else if (_sym == NOCHAR) {
            return false;
        }
        errorAndSkip(XDEF.XDEF410, expected, ";"); //'&{0}' expected
        if (_sym == SEMICOLON_SYM) {
            nextSymbol();
            return true;
        }
        return false;
    }

    /** Read the symbol at the next position. If it is expected symbol then return true, otherwise put
     * the error message and return false.
     * @param sym the symbol to be checked.
     * @return true if the symbol was the expected one.
     */
    public final boolean checkNextSymbol(final char sym) {
        if ( sym == nextSymbol()) {
            nextSymbol();
            return true;
        } else {
            error(XDEF.XDEF410, symToName(sym)); //'&{0}' expected
            return false;
        }
    }

    /** Check the symbol and if it is not at the actual position then put the error message.
     * If it is found then read next symbol and return true.
     * @param sym the symbol to be checked.
     * @return true if the symbol was at the actual position.
     */
    public final boolean checkSymbol(final char sym) {
        if (_sym == sym) {
            nextSymbol();
            return true;
        } else {
            error(XDEF.XDEF410, symToName(sym)); //'&{0}' expected
            return false;
        }
    }

    /** Check the symbol and if it is not at the actual position then put the error message. If it is found
     * then read next symbol and return true.
     * @param sym the symbol to be checked.
     * @param expected message what is expected.
     * @return true if the symbol was at the actual position.
     */
    public final boolean checkSymbol(final char sym, final String expected) {
        if (_sym == sym) {
            nextSymbol();
            return true;
        } else if (_sym == NOCHAR) {
            return false;
        }
        errorAndSkip(XDEF.XDEF410, expected + sym, symToName(sym)); //'&{0}' expected
        if (_sym == sym) {
            nextSymbol();
            return true;
        }
        return false;
    }

    /** Check the symbol and if it is not at the actual position then put the error message. If it is found
     * then read next symbol and return true.
     * @param sym the symbol to be checked.
     * @param registeredID The registered message ID.
     * @param mod The modification string of error message.
     * @return true if the symbol was at the actual position.
     */
    public final boolean checkSymbol(final char sym, final long registeredID, final String mod) {
        if (_sym == sym) {
            nextSymbol();
            return true;
        } else {
            error(registeredID, mod);
            return false;
        }
    }

    public final boolean isBlanksAndComments() {
        int start = getIndex();
        skipBlanksAndComments();
        return getIndex() > start;
    }

    private boolean resetPosAndReturn(final int pos, final String javaQName) {
        setIndex(pos);
        setParsedString(javaQName);
        return true;
    }

    /** Parse Java fully qualified Java identifier with template type and save result to_parsed
     * templateType declaration.
     * @return true if identifier with template type was recognized.
     */
    public final boolean isJavaTypedQName() {
        if (!isJavaQName()) {
            return false;
        }
        String javaQName = getParsedString();
        int pos = getIndex();
        isSpaces();
        if (!isChar('<')) {
            return resetPosAndReturn(pos, javaQName);
        }
        StringBuilder sb = new StringBuilder(javaQName);
        isSpaces();
        if (isJavaTypedQName()) {
            sb.append('<').append(getParsedString());
        } else {
            return resetPosAndReturn(pos, javaQName);
        }
        for(;;) {
            isSpaces();
            if (isChar('>')) {
                setParsedString(sb.append('>').toString());
                return true;
            }
            if (!isChar(',')) {
                return resetPosAndReturn(pos, javaQName);
            }
            isSpaces();
            if (isJavaTypedQName()) {
                sb.append(',').append(getParsedString());
            } else {
                return resetPosAndReturn(pos, javaQName);
            }
        }
    }

    /** Parse component declaration.
     * component ::= ("%interface" | "%ref" | "%class"?) JavaTypedQName |
     *   JavaTypedQName (("extends" JavaTypedQName) ? ("implements" JavaTypedQName ("," JavaTypedQName)* )*
     * @param fromRequired if link reference is required.
     * @return string with component declaration or null.
     */
    public final String parseComponent(boolean fromRequired) {
        String result;
        setLastPosition();
        final String[] commands = new String[]{
            "interface",	// 0
            "class",		// 1
            "bind",			// 2
            "enum",			// 3
            "ref",			// 4
        };
        int command = isOneOfTokens(commands);
        boolean isInterface = command == 0;
        boolean isClass = command == 1;
        boolean isRef = command == 4;
        if (command >= 0 && isBlanksAndComments()) {
            setLastPosition();
            String sep = " ";
            if (isRef && isToken("%enum") && isBlanksAndComments()) {
                setLastPosition();
                command = 3; // set enum
                sep = " %";
            }
            if (isJavaTypedQName()) { //command and class name
                result = "%" + commands[command] + sep + getParsedString();
                isBlanksAndComments();
            } else {
                error(XDEF.XDEF361);//Specification of class expected
                return null;
            }
        } else {
            error(XDEF.XDEF354); //declaration error
            return null;
        }
        if (command == 3) { // enum
            if (isJavaQName()) {
                return result + " " + getParsedString();
            }
            error(XDEF.XDEF378); //Name of enumeration type is expected
            return null;
        } else if (command == 2) { // bind
            if (isToken("%with")) {
                if (isBlanksAndComments()) {
                    setLastPosition();
                    if (isJavaTypedQName()) {
                        result += " %with " + getParsedString();
                        skipBlanksAndComments();
                    } else {
                        error(XDEF.XDEF361); //Specification of class expected
                        return null;
                    }
                } else {
                    error(XDEF.XDEF356, "%with"); //'&{0}' expected
                    return null;
                }
            }
            if (isToken("%link")) {
                result += " %link ";
                skipBlanksAndComments();
                setLastPosition();
                if (isXModelPosition()) {
                    for(;;) {
                        result += getParsedString();
                        skipBlanksAndComments();
                        if (!isChar(',')) {
                            break;
                        }
                        skipBlanksAndComments();
                        if (!isXModelPosition()) {
                            break;
                        }
                        result += ',';
                    }
                } else {
                    error(XDEF.XDEF359);//Reference to model expected
                    return null;
                }
            } else {
                error(XDEF.XDEF356, "%link"); //'&{0}' expected
                return null;
            }
            skipBlanksAndComments();
            if (isToken("%bind")) {
                setLastPosition();
                if (isBlanksAndComments()) {
                    if (isJavaTypedQName()) {
                        skipBlanksAndComments();
                        result += " %bind " + getParsedString();
                        setLastPosition();
                        if (isToken("%with")) {
                            if (isBlanksAndComments()) {
                                setLastPosition();
                                if (isJavaTypedQName()) {
                                    result += " %with " + getParsedString();
                                    skipBlanksAndComments();
                                } else {
                                    error(XDEF.XDEF361); //Specification of class expected
                                    return null;
                                }
                            } else {
                                error(XDEF.XDEF361); //Specification of class expected
                                return null;
                            }
                        }
                    } else {
                        error(XDEF.XDEF362); //Alias name expected
                        return null;
                    }
                } else {
                    error(XDEF.XDEF356, "%bind"); //'&{0}' expected
                    return null;
                }
            }
            return result;
        }
        skipBlanksAndComments();
        setLastPosition();
        if (isToken("extends")) {
            if (isClass || isInterface) { // %class or %interface
                if (isBlanksAndComments()) {
                    setLastPosition();
                    if (isJavaTypedQName()) {
                        setLastPosition();
                        result += " extends " + getParsedString();
                        isSpaces();
                    } else {
                        error(XDEF.XDEF361);//Specification of class expected
                        return null;
                    }
                } else {
                    error(XDEF.XDEF356, "class name");//'&{0}' expected
                    return null;
                }
            } else {
                error(XDEF.XDEF363, "extends");//{0} is not allowed here
            }
        }
        boolean isImplements = false;
        int pos = getIndex();
        if (isToken("implements")) {
            if (!isClass) { // not %class
                error(XDEF.XDEF363, "implements");//{0} is not allowed here
            }
            if (!isBlanksAndComments()) {
                return null;
            }
            setLastPosition();
            isImplements = true;
        } else {
            if (!isToken("%interface")) {
                if (isBlanksAndComments()) {
                    error(XDEF.XDEF356, "interface name");//'&{0}' expected
                    return null;
                }
            } else {
                if (!isClass) { // not %class
                    error(XDEF.XDEF363, "%interface");//{0} is not allowed here
                }
                setLastPosition();
            }
        }
        if (pos < getIndex()) {
            if (result.startsWith("%interface ")) {
                error(XDEF.XDEF363, "%interface");//'&{0}' not allowed here
                return null;
            }
            if (isJavaTypedQName()) {
                result += " " + (isRef ? "%ref" : isImplements ? "implements" : "%interface")
                    + " " + getParsedString();
                skipBlanksAndComments();
                setLastPosition();
                while (isImplements && isChar(',')) {
                    skipBlanksAndComments();
                    setLastPosition();
                    if (isJavaTypedQName()) {
                        result += "," + getParsedString();
                        skipBlanksAndComments();
                    } else {
                        error(XDEF.XDEF361);//Specification of class expected
                        return null;
                    }
                }
                setLastPosition();
                if (isImplements && isToken("%interface")) {
                    if (!isBlanksAndComments()) {
                        error(XDEF.XDEF356, "%interface");//'&{0}' expected
                        return null;
                    }
                    if (isJavaTypedQName()) {
                        result += " %interface " + getParsedString();
                        isSpaces();
                    } else {
                        error(XDEF.XDEF361);//Specification of class expected
                        return null;
                    }
                }
            } else {
                error(XDEF.XDEF361);//Specification of class expected
                return null;
            }
        }
        if (fromRequired) {
            skipBlanksAndComments();
            if (isToken("%link")) {
                skipBlanksAndComments();
                setLastPosition();
                if (isXModelPosition()) {
                    result += " %link " + getParsedString();
                } else {
                    error(XDEF.XDEF359);//Reference to model expected
                    return null;
                }
            } else {
                error(XDEF.XDEF356, "%link"); //'&{0}' expected
                return null;
            }
        }
        return result;
    }

    /** Put error message and skip to one of specified symbols.
     * @param registeredID The registered message ID.
     * @param expected The symbol to which will be skipped the input source.
     * @return true if the symbol to be skipped was found.
     */
    public final boolean errorAndSkip(final long registeredID,
        final char expected) {
        error(registeredID);
        while (_sym != NOCHAR && _sym != expected) {
            nextSymbol();
        }
        return _sym != expected;
    }

    /** Put error message and skip to one of specified symbols.
     * @param registeredID The registered message ID.
     * @param expected The symbol to which will be skipped the input source.
     * @param mod The modification string of error message.
     * @return true if the symbol to be skipped was found.
     */
    public final boolean errorAndSkip(final long registeredID, final char expected, final String mod) {
        error(registeredID, mod);
        while (_sym != NOCHAR && _sym != expected) {
            nextSymbol();
        }
        return _sym != expected;
    }

    /** Put error message and skip to one of specified symbols.
     * @param registeredID The registered message ID.
     * @param skipTo The string with symbols to which will be skipped the input source.
     * @return true if the symbol to be skipped was found.
     */
    public final boolean errorAndSkip(final long registeredID, final String skipTo) {
        return errorAndSkip(registeredID, skipTo, null);
    }

    /** Put error message and skip to one of specified symbols.
     * @param registeredID The registered message ID.
     * @param skipTo The string with symbols to which will be skipped
     * the input source.
     * @param mod The modification string of error message.
     * @return true if the symbol to be skipped was found.
     */
    public final boolean errorAndSkip(final long registeredID, final String skipTo, final String mod) {
        error(registeredID, mod);
        while (_sym != NOCHAR && skipTo.indexOf(_sym) < 0) {
            if (nextSymbol() == UNDEF_SYM) {//???
                nextChar();//???
            }
        }
        return skipTo.indexOf(_sym) >= 0;
    }

    /** Return name of symbol (used for error messages).
     * @param sym The symbol.
     * @return name of symbol.
     */
    public static final String symToName(final char sym) {
        String result = BASESYMBOLTABLE.get(sym);
        if (result != null) {
            return result;
        }
        // find keyword ID
        int i = KEYWORDS.indexOf(";" + sym + ";");
        if (i >= 0) {
            i += 3;
            return KEYWORDS.substring(i, KEYWORDS.indexOf(';', i));//get keyword
        }
        return String.valueOf(sym);
    }

    /** Put error message that the actual symbol is not allowed here.
     * @param sym The symbol id.
     */
    public final void errToken(final char sym) {
        error(XDEF.XDEF411, symToName(sym)); //The token '&{0}' is not allowed here
    }

    /** Put error message the actual symbol is not allowed here.
     * @param sym The symbol id.
     * @param symbols string with symbols to find.
     */
    public final void errToken(final char sym, String symbols) {
        error(XDEF.XDEF411, symToName(sym)); //The token '&{0}' is not allowed here
        while (_sym != NOCHAR && symbols.indexOf(_sym) < 0) {
            nextSymbol();
        }
    }

    @Override
    public void warning(final String id, final String msg, final Object... mod) {
        putReportOnLastPos(Report.warning(id, msg, mod));
    }

    @Override
    public void lightError(final String id, final String msg, final Object... mod) {
        putReportOnLastPos(Report.lightError(id, msg, mod));
    }

    @Override
    public void error(final String id, final String msg, final Object... mod) {
        putReportOnLastPos(Report.error(id, msg, mod));
    }

    /** Put warning message.
     * @param registeredID registered message ID.
     * @param mod Message modification parameters.
     */
    @Override
    public void warning(final long registeredID, final Object... mod) {
        putReportOnLastPos(Report.warning(registeredID, mod));
    }

    /** Put light error message.
     * @param registeredID registered message ID.
     * @param mod Message modification parameters.
     */
    @Override
    public void lightError(final long registeredID, final Object... mod) {
        putReportOnLastPos(Report.lightError(registeredID, mod));
    }

    /** Put error message with modification parameters.
     * @param registeredID registered message ID.
     * @param mod Modification string.
     */
    @Override
    public void error(final long registeredID, final Object... mod) {
        putReportOnLastPos(Report.error(registeredID, mod));
    }

    /** Put report with saved last position.
     * @param report report to be saved.
     */
    private void putReportOnLastPos(final Report report) {
        putReport(getLastPosition(), report);
    }

    /** Put error message.
     * @param pos SPosition of source.
     * @param id Message id.
     * @param msg Message text.
     * @param mod Message modification parameters.
     */
    public final void error(final SPosition pos, final String id, final String msg, final Object... mod) {
        putReport(pos, Report.error(id, msg, mod));
    }

    /** Put error message.
     * @param pos SPosition of source.
     * @param registeredID registered message ID.
     * @param mod Message modification parameters.
     */
    public final void error(final SPosition pos, final long registeredID, final Object... mod) {
        putReport(pos, Report.error(registeredID, mod));
    }

    /** Put warning message.
     * @param pos SPosition of source.
     * @param registeredID registered message ID.
     * @param mod Message modification parameters.
     */
    public final void warning(final SPosition pos, final long registeredID, final Object... mod) {
        putReport(pos, Report.warning(registeredID, mod));
    }

    /** Put report at position.
     * @param pos Source position.
     * @param report The report.
     */
    @Override
    public void putReport(final SPosition pos, final Report report) {
        if (_xpath != null && !_xpath.isEmpty()) {
            String s = report.getModification();
            if (s == null || (s=s.trim()).isEmpty()) {
                s = "";
            }
            report.setModification(s + "&{xpath}" + _xpath);
        }
        if (pos == null) { // if pos is null !!
            getReportWriter().putReport(report);
        } else {
            pos.putReport(report, getReportWriter());
        }
    }

    /** Read list of options.
     * @param result The object with options.
     */
    public void readOptionList(final XCodeDescriptor result) {
        short kind = result.getKind(); //XMNode.XMDEFINITION, XMELEMENT, XMATTRIBUTE, XMTEXT ...
        boolean forget = false;
        boolean clearAdoptedForgets = false;
        boolean attrWhiteSpaces = false;
        boolean textWhiteSpaces = false;
        boolean ignoreComments = false;
        boolean ignoreEmptyAttributes = false;
        boolean setAttrValuesCase = false;
        boolean setTextValuesCase = false;
        boolean trimAttr = false;
        boolean trimText = false;
        boolean moreAttributes = false;
        boolean moreElements = false;
        boolean moreText = false;
        boolean ignoreEntities = false;
        boolean acceptQualifiedAttr = false;
        boolean nillable = false;
        boolean cdata = false;
        boolean noNull = false;
        boolean ignoreCharset = false;
        while (_sym == IDENTIFIER_SYM || _sym == FORGET_SYM) {
            if (_sym == FORGET_SYM) {
                if (kind != XMELEMENT) {
                    error(XDEF.XDEF411, symToName(FORGET_SYM)); //The token '&{0}' is not allowed here
                } else {//XDEF998=&{0} is deprecated.&{1}{ Please use }{ instead.}
                    warning(XDEF.XDEF998, "\"option forget\"", "\"forget (action)\"");
                    if (forget) {
                        error(XDEF.XDEF432,_idName);//Option &{0} redefinition
                    }
                    ((XElement) result)._forget = 'T';
                }
            } else if ("notForget".equals(_idName)) {
                if (forget) {
                    error(XDEF.XDEF432,_idName);//Option &{0} redefinition
                }
                if (kind != XMELEMENT) {
                    error(XDEF.XDEF411, "notForget"); //The token '&{0}' is not allowed here
                } else {//XDEF998=&{0} is deprecated.&{1}{ Please use }{ instead.}
                    warning(XDEF.XDEF998, "\"option notForget\"", "\"forget (action)\"");
                    if (forget) {
                        error(XDEF.XDEF432,_idName);//Option &{0} redefinition
                    }
                }
            } else if ("clearAdoptedForgets".equals(_idName)) {
                if (kind != XMELEMENT) {
                    error(XDEF.XDEF411, "clearAdoptedForgets"); //The token '&{0}' is not allowed here
                } else {
                    if (clearAdoptedForgets) {
                        error(XDEF.XDEF422); //Duplicated script section
                    }
                    ((XElement)result)._clearAdoptedForgets = 'T';
                }
                clearAdoptedForgets = true;
            } else if ("copyAttrWhiteSpaces".equals(_idName) || "preserveAttrWhiteSpaces".equals(_idName)
                || "ignoreAttrWhiteSpaces".equals(_idName)) {
                if("copyAttrWhiteSpaces".equals(_idName)) {//XDEF998=&{0} is deprecated.&{1}{ Please use }{ instead.}
                    warning(XDEF.XDEF998, "\""+_idName+"\"", "\"preserveAttrWhiteSpaces\"");
                }
                if (attrWhiteSpaces) {
                    error(XDEF.XDEF432,_idName);//Option &{0} redefinition
                }
                attrWhiteSpaces = true;
                result._attrWhiteSpaces = (byte) ("ignoreAttrWhiteSpaces".equals(_idName) ? 'T' : 'F');
            } else if ("copyTextWhiteSpaces".equals(_idName) || "preserveTextWhiteSpaces".equals(_idName)
                || "ignoreTextWhiteSpaces".equals(_idName)) {
                if("copyTextWhiteSpaces".equals(_idName)) {//XDEF998=&{0} is deprecated.&{1}{ Please use }{ instead.}
                    warning(XDEF.XDEF998, "\""+_idName+"\"", "\"preserveTextWhiteSpaces\"");
                }
                if (textWhiteSpaces) {
                    error(XDEF.XDEF432,_idName);//Option &{0} redefinition
                }
                textWhiteSpaces = true;
                result._textWhiteSpaces = (byte) ("ignoreTextWhiteSpaces".equals(_idName) ? 'T' : 'F');
            } else if ("ignoreComments".equals(_idName)) {
                if (ignoreComments) {
                    error(XDEF.XDEF432,_idName);//Option &{0} redefinition
                }
                ignoreComments = true;
                result._ignoreComments = 'T';
            } else if ("copyComments".equals(_idName) || "preserveComments".equals(_idName)) {
                if ("copyComments".equals(_idName)) {//XDEF998=&{0} is deprecated.&{1}{Please use }{ instead.}
                    warning(XDEF.XDEF998, "\""+_idName+"\"", "\"preserveComments\"");
                }
                if (ignoreComments) {
                    error(XDEF.XDEF432,_idName);//Option &{0} redefinition
                }
                ignoreComments = true;
                result._ignoreComments = 'F';
            } else if ("copyEmptyAttributes".equals(_idName) || "acceptEmptyAttributes".equals(_idName)
                || "preserveEmptyAttributes".equals(_idName) || "ignoreEmptyAttributes".equals(_idName)) {
                if("copyEmptyAttributes".equals(_idName)) {//XDEF998=&{0} is deprecated.&{1}{ Please use }{ instead.}
                    warning(XDEF.XDEF998, "\""+_idName+"\"", "\"acceptEmptyAttributes\"");
                }
                if (ignoreEmptyAttributes) {
                    error(XDEF.XDEF432,_idName);//Option &{0} redefinition
                }
                ignoreEmptyAttributes = true;
                result._ignoreEmptyAttributes = (byte) ("ignoreEmptyAttributes".equals(_idName) ? 'T'
                    : "acceptEmptyAttributes".equals(_idName) ? 'A'
                    : "preserveEmptyAttributes".equals(_idName) ? 'P'
                    : 'F');
            } else if ("setAttrUpperCase".equals(_idName) || "setAttrLowerCase".equals(_idName)
                || "noSetAttrCase".equals(_idName) || "preserveAttrCase".equals(_idName)) {
                if (setAttrValuesCase) {
                    error(XDEF.XDEF432,_idName);//Option &{0} redefinition
                }
                setAttrValuesCase = true;
                result._attrValuesCase = (byte) ("setAttrUpperCase".equals(_idName) ? 'T'
                    : ("noSetAttrCase".equals(_idName) || "preserveAttrCase".equals(_idName)) ? 'I'
                    : 'F');
            } else if ("setTextUpperCase".equals(_idName) || "setTextLowerCase".equals(_idName)
                || "noSetTextCase".equals(_idName) || "preserveTextCase".equals(_idName)) {
                if (setTextValuesCase) {
                    error(XDEF.XDEF432,_idName);//Option &{0} redefinition
                }
                setTextValuesCase = true;
                result._textValuesCase = (byte) ("setTextUpperCase".equals(_idName) ? 'T'
                    : ("notSetTextCase".equals(_idName) || "preserveTextCase".equals(_idName)) ? 'I'
                    : 'F');
            } else if ("trimAttr".equals(_idName) || "noTrimAttr".equals(_idName)) {
                if (trimAttr) {
                    error(XDEF.XDEF432,_idName);//Option &{0} redefinition
                }
                trimAttr = true;
                result._trimAttr = (byte) ("trimAttr".equals(_idName) ? 'T' : 'F');
            } else if ("trimText".equals(_idName) || "noTrimText".equals(_idName)) {
                if (trimText) {
                    error(XDEF.XDEF432,_idName);//Option &{0} redefinition
                }
                trimText = true;
                result._trimText = (byte) ("trimText".equals(_idName) ? 'T' : 'F');
            } else if ("moreAttributes".equals(_idName)) {
                if (moreAttributes) {
                    error(XDEF.XDEF432,_idName);//Option &{0} redefinition
                }
                moreAttributes = true;
                result._moreAttributes = 'T';
            } else if ("moreElements".equals(_idName)) {
                if (moreElements) {
                    error(XDEF.XDEF432,_idName);//Option &{0} redefinition
                }
                moreElements = true;
                result._moreElements = 'T';
            } else if ("moreText".equals(_idName)) {
                if (moreText) {
                    error(XDEF.XDEF432,_idName);//Option &{0} redefinition
                }
                moreText = true;
                result._moreText = 'T';
            } else if ("acceptOther".equals(_idName) || "ignoreOther".equals(_idName)) {
                if (moreAttributes | moreElements | moreText) {
                    error(XDEF.XDEF432,_idName);//Option &{0} redefinition
                }
                moreAttributes = moreElements = moreText = true;
                byte b = "acceptOther".equals(_idName) ? (byte)'T' : (byte) 'I';
                result._moreAttributes = result._moreElements = result._moreText= b;
            } else if ("nillable".equals(_idName) || "noNillable".equals(_idName)) {
                if (nillable) {
                    error(XDEF.XDEF432,_idName);//Option &{0} redefinition
                } else if (kind != XMELEMENT) {
                    error(XDEF.XDEF411, _idName); //The token '&{0}' is not allowed here
                }
                nillable = true;
                result._nillable = (byte) ("nillable".equals(_idName) ? 'T' : 'F');
            } else if ("ignoreEntities".equals(_idName) || "resolveEntities".equals(_idName)) {
                if (ignoreEntities) {
                    error(XDEF.XDEF432,_idName);//Option &{0} redefinition
                }
                ignoreEntities = true;
                result._resolveEntities = (byte) ("resolveEntities".equals(_idName) ? 'T' : 'F');
            } else if ("acceptQualifiedAttr".equals(_idName) || "notAacceptQualifiedAttr".equals(_idName)) {
                if (acceptQualifiedAttr) {
                    error(XDEF.XDEF432,_idName);//Option &{0} redefinition
                }
                acceptQualifiedAttr = true;
                result._acceptQualifiedAttr = (byte) ("acceptQualifiedAttr".equals(_idName) ? 'T' : 'F');
            } else if ("cdata".equals(_idName)) {
                if (cdata) {
                    error(XDEF.XDEF432); // option redefinition
                }
                cdata = true;
                if (kind == XMTEXT || kind == XMATTRIBUTE && (result.getName().equals("$text")
                    || result.getName().equals("$textcontent"))) {
                    result._cdata = 'T';
                    if ("textcontent".equals(result.getName()) && result.maxOccurs() > 1) {
                        //Maximum occurrence of item "&{0}" can not be higher then 1
                        error(XDEF.XDEF535, "textcontent");
                        result.setOccurrence(result.minOccurs(), 1);
                    }
                } else {
                    error(XDEF.XDEF411, _idName); //The token '&{0}' is not allowed here
                }
            } else if ("clearReports".equals(_idName) || "preserveReports".equals(_idName)) {
                if (kind != XMELEMENT) {
                    error(XDEF.XDEF411, _idName); //The token '&{0}' is not allowed here
                } else {
                    XElement xel = (XElement) result;
                    if (xel._clearReports != 0) {
                        error(XDEF.XDEF432,_idName);//Option &{0} redefinition
                    } else {
                        xel._clearReports = "clearReports".equals(_idName) ? (byte) 'T' : (byte) 'F';
                    }
                }
            } else if ("acceptNull".equals(_idName) || "noNull".equals(_idName)) {
                if (noNull) {
                    error(XDEF.XDEF432,_idName);//Option &{0} redefinition
                }
                result._acceptNull = "acceptNull".equals(_idName) ? (byte) 'T' : (byte) 'F';
            } else if ("ignoreCharset".equals(_idName) || "checkCharset".equals(_idName)) {
                if (ignoreCharset) {
                    error(XDEF.XDEF432,_idName);//Option &{0} redefinition
                }
                if (kind != XMTEXT && kind != XMATTRIBUTE) {
                    error(XDEF.XDEF411, _idName); //The token '&{0}' is not allowed here
                } else {
                    result._ignoreCharset = "ignoreCharset".equals(_idName) ? (byte) 'T' : (byte) 'F';
                }
            } else {
                error(XDEF.XDEF433, _idName); //Unknown option '&{0}'
            }
            if (nextSymbol() != COMMA_SYM) {
                break;
            }
            nextSymbol();
        }
    }
}
