package ro.atf.chess.governance.xml;

import atf.governance.xml.XmlDocuments;
import java.io.IOException;
import java.nio.file.Path;
import org.w3c.dom.Document;

/** Chess resource probes reject declarations that could read beyond their original XML input. */
public final class ChessXmlDocuments {
    private ChessXmlDocuments() { }

    public static Document read(Path file) throws IOException {
        return XmlDocuments.parse(file, XmlDocuments.DtdPolicy.REJECT);
    }

    public static Document parse(String text) throws IOException {
        return XmlDocuments.parse(text, XmlDocuments.DtdPolicy.REJECT);
    }
}
