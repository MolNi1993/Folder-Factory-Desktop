package app.folderfactory;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamReader;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

/** Reads folder name lists from TXT, DOCX, PDF (text layer) and Samsung Notes SDOCX files. */
final class ImportReader {
    private static final int MAX = 20 * 1024 * 1024;

    private ImportReader() {}

    static String read(Path file) throws Exception {
        String name = file.getFileName().toString(), ext = name.toLowerCase(Locale.ROOT);
        String text;
        try (InputStream in = Files.newInputStream(file)) {
            if (ext.endsWith(".txt")) text = decodeText(readLimited(in));
            else if (ext.endsWith(".docx")) text = readDocx(in);
            else if (ext.endsWith(".sdocx")) text = readSdocx(in);
            else if (ext.endsWith(".pdf")) {
                try (PDDocument doc = Loader.loadPDF(readLimited(in))) { text = new PDFTextStripper().getText(doc); }
            } else throw new UserException("err_format", name);
        }
        if (text.isBlank()) throw new UserException("err_empty_text");
        // Swing text fields only know \n as the end of a line.
        return text.replace("\r\n", "\n").replace('\r', '\n');
    }

    static String decodeText(byte[] bytes) {
        if (bytes.length >= 2 && (bytes[0] & 255) == 0xff && (bytes[1] & 255) == 0xfe)
            return new String(bytes, 2, bytes.length - 2, StandardCharsets.UTF_16LE);
        if (bytes.length >= 2 && (bytes[0] & 255) == 0xfe && (bytes[1] & 255) == 0xff)
            return new String(bytes, 2, bytes.length - 2, StandardCharsets.UTF_16BE);
        try { return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString().replace("\uFEFF", ""); }
        catch (CharacterCodingException ex) { return new String(bytes, ansi(System.getProperty("user.language", "en"))); }
    }

    /** Text files that are not Unicode come from older Windows programs, which use the "ANSI" code page of the system language. */
    static Charset ansi(String language) {
        String name = switch (language) {
            case "ru", "uk", "be", "bg", "sr", "mk" -> "windows-1251";
            case "pl", "cs", "sk", "hu", "sl", "hr", "ro" -> "windows-1250";
            case "ar", "ur", "fa" -> "windows-1256";
            case "zh" -> "GB18030";
            case "el" -> "windows-1253";
            case "tr" -> "windows-1254";
            default -> "windows-1252";
        };
        return Charset.isSupported(name) ? Charset.forName(name) : StandardCharsets.ISO_8859_1;
    }

    private static byte[] readLimited(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) != -1) {
            if (out.size() + n > MAX) throw new UserException("err_too_big");
            out.write(buf, 0, n);
        }
        return out.toByteArray();
    }

    private static String readDocx(InputStream input) throws Exception {
        try (ZipInputStream zip = new ZipInputStream(input)) {
            ZipEntry e;
            while ((e = zip.getNextEntry()) != null) if (e.getName().equals("word/document.xml")) return wordText(readLimited(zip));
        }
        throw new UserException("err_docx_empty");
    }

    private static String wordText(byte[] xml) throws Exception {
        XMLInputFactory factory = XMLInputFactory.newDefaultFactory();
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
        XMLStreamReader p = factory.createXMLStreamReader(new ByteArrayInputStream(xml));
        StringBuilder out = new StringBuilder();
        boolean inText = false;
        while (p.hasNext()) switch (p.next()) {
            case XMLStreamConstants.START_ELEMENT -> {
                switch (p.getLocalName()) {
                    case "t" -> inText = true;
                    case "tab" -> out.append('\t');
                    case "br", "cr" -> out.append('\n');
                    default -> { }
                }
            }
            case XMLStreamConstants.CHARACTERS, XMLStreamConstants.CDATA, XMLStreamConstants.SPACE -> { if (inText) out.append(p.getText()); }
            case XMLStreamConstants.END_ELEMENT -> {
                if (p.getLocalName().equals("t")) inText = false;
                else if (p.getLocalName().equals("p")) out.append('\n');
            }
            default -> { }
        }
        return out.toString();
    }

    private static String readSdocx(InputStream input) throws Exception {
        StringBuilder out = new StringBuilder();
        boolean found = false;
        try (ZipInputStream zip = new ZipInputStream(input)) {
            ZipEntry e;
            while ((e = zip.getNextEntry()) != null) {
                if (e.getName().endsWith("note.note")) {
                    found = true;
                    String body = sdocxBody(readLimited(zip));
                    if (!body.isEmpty()) out.append(body).append('\n');
                }
            }
        }
        if (!found) throw new UserException("err_sdocx_unsupported");
        if (out.isEmpty()) throw new UserException("err_sdocx_no_text");
        return out.toString();
    }

    // Samsung Notes format v4000: fixed metadata, then length-prefixed title/body objects.
    private static String sdocxBody(byte[] data) throws IOException {
        if (data.length < 60) throw new UserException("err_sdocx_unsupported");
        ByteBuffer b = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
        b.position(14);
        int version = b.getInt();
        if (version < 1000 || version > 10000) throw new UserException("err_sdocx_unsupported");
        int idChars = b.getShort() & 0xffff;
        int pos = 14 + 4 + 2 + idChars * 2 + 4 + 8 + 8 + 5 * 4;
        if (pos > data.length - 8) throw new UserException("err_sdocx_unsupported");
        int titleSize = b.getInt(pos);
        pos += 4;
        if (titleSize < 0 || (long) pos + titleSize + 4 > data.length) throw new UserException("err_sdocx_unsupported");
        pos += titleSize;
        int bodySize = b.getInt(pos);
        pos += 4;
        if (bodySize < 0 || (long) pos + bodySize > data.length) throw new UserException("err_sdocx_unsupported");
        return textCommon(data, pos, bodySize);
    }

    private static String textCommon(byte[] bytes, int start, int length) throws IOException {
        ByteBuffer b = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        // The common Samsung shape/text object stores its TextCommon size at offset 241.
        int at = start + 241;
        if (length < 249 || at + 8 > start + length) return "";
        long blockSize = b.getInt(at) & 0xffffffffL;
        long characters = b.getInt(at + 4) & 0xffffffffL;
        if (characters == 0) return "";
        if (blockSize < 4 + characters * 2 || characters > 500000 || at + 8 + characters * 2 > start + length)
            throw new UserException("err_sdocx_unsupported");
        return new String(bytes, at + 8, (int) characters * 2, StandardCharsets.UTF_16LE);
    }
}
