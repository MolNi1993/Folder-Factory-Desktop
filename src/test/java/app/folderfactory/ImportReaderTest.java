package app.folderfactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.encryption.AccessPermission;
import org.apache.pdfbox.pdmodel.encryption.StandardProtectionPolicy;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ImportReaderTest {
    @TempDir Path folder;

    @BeforeEach void fontCache() { System.setProperty("pdfbox.fontcache", folder.toString()); }

    private static List<String> names(Path file) throws Exception { return FolderPlan.parse(ImportReader.read(file)); }

    private Path file(String name, byte[] content) throws IOException { return Files.write(folder.resolve(name), content); }

    private Path zip(String name, String entry, byte[] content) throws IOException {
        Path file = folder.resolve(name);
        try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(file))) {
            zip.putNextEntry(new ZipEntry("other/first.bin"));
            zip.write(1);
            zip.putNextEntry(new ZipEntry(entry));
            zip.write(content);
        }
        return file;
    }

    private static String failure(Path file) { return assertThrows(UserException.class, () -> ImportReader.read(file)).msg.key(); }

    @Test void textFiles() throws Exception {
        List<String> expected = List.of("Bücher", "Fotos", "Über uns");
        String text = "Bücher\r\nFotos\r\n\r\nÜber uns\rFotos";
        assertEquals(expected, names(file("utf8.txt", text.getBytes(StandardCharsets.UTF_8))));
        assertEquals(expected, names(file("bom.TXT", ("\uFEFF" + text).getBytes(StandardCharsets.UTF_8))));
        assertEquals(expected, names(file("utf16le.txt", ("\uFEFF" + text).getBytes(StandardCharsets.UTF_16LE))));
        assertEquals(expected, names(file("utf16be.txt", ("\uFEFF" + text).getBytes(StandardCharsets.UTF_16BE))));
        assertEquals("Папка", new String("Папка".getBytes(Charset.forName("windows-1251")), ImportReader.ansi("ru")));
        assertEquals("Bücher", new String("Bücher".getBytes(Charset.forName("windows-1252")), ImportReader.ansi("de")));
        assertEquals("err_empty_text", failure(file("empty.txt", " \n\n".getBytes())));
        assertEquals("err_format", failure(file("list.csv", "a".getBytes())));
        assertEquals("err_too_big", failure(file("big.txt", new byte[20 * 1024 * 1024 + 1])));
    }

    @Test void word() throws Exception {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><w:document xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\"><w:body>"
                + "<w:p><w:r><w:t>Ber</w:t></w:r><w:r><w:t>ichte &amp; Pläne</w:t></w:r></w:p>\n<w:p><w:r><w:t>2025</w:t><w:br/><w:t>2026</w:t></w:r></w:p></w:body></w:document>";
        assertEquals(List.of("Berichte & Pläne", "2025", "2026"), names(zip("list.docx", "word/document.xml", xml.getBytes(StandardCharsets.UTF_8))));
        assertEquals("err_docx_empty", failure(zip("broken.docx", "word/other.xml", new byte[1])));
    }

    @Test void externalEntitiesAreNotRead() throws Exception {
        Path secret = file("secret.txt", "secret".getBytes());
        String xml = "<!DOCTYPE d [<!ENTITY x SYSTEM \"" + secret.toUri() + "\">]><d><p><t>A&x;</t></p></d>";
        try { assertEquals(List.of("A"), names(zip("entity.docx", "word/document.xml", xml.getBytes(StandardCharsets.UTF_8)))); }
        catch (javax.xml.stream.XMLStreamException expected) { /* rejecting the file is fine, too */ }
    }

    @Test void samsungNotes() throws Exception {
        String text = "Ideen\nEntwürfe";
        ByteBuffer note = ByteBuffer.allocate(1000).order(ByteOrder.LITTLE_ENDIAN);
        note.putInt(14, 4000).putShort(18, (short) 2);
        int pos = 14 + 4 + 2 + 4 + 4 + 8 + 8 + 20;
        note.putInt(pos, 10);                                   // title
        note.putInt(pos + 14, 600);                             // body
        int at = pos + 18 + 241;
        note.putInt(at, 4 + text.length() * 2 + 20).putInt(at + 4, text.length());
        note.position(at + 8);
        note.put(text.getBytes(StandardCharsets.UTF_16LE));
        assertEquals(List.of("Ideen", "Entwürfe"), names(zip("note.sdocx", "note.note", note.array())));
        note.putInt(at + 4, 0);
        assertEquals("err_sdocx_no_text", failure(zip("ink.sdocx", "note.note", note.array())));
        assertEquals("err_sdocx_unsupported", failure(zip("old.sdocx", "note.note", new byte[100])));
        assertEquals("err_sdocx_unsupported", failure(zip("none.sdocx", "media.bin", new byte[1])));
    }

    @Test void pdf() throws Exception {
        Path file = folder.resolve("list.pdf"), blank = folder.resolve("blank.pdf"), restricted = folder.resolve("restricted.pdf");
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            document.save(blank.toFile());
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.beginText();
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                content.setLeading(16);
                content.newLineAtOffset(50, 700);
                for (String line : List.of("Rechnungen", "Verträge", "Fotos 2026")) { content.showText(line); content.newLine(); }
                content.endText();
            }
            document.save(file.toFile());
            // Many PDFs only restrict printing or editing; they open without a password.
            StandardProtectionPolicy policy = new StandardProtectionPolicy("owner", "", new AccessPermission());
            policy.setEncryptionKeyLength(256);
            document.protect(policy);
            document.save(restricted.toFile());
        }
        assertEquals(List.of("Rechnungen", "Verträge", "Fotos 2026"), names(file));
        assertEquals(List.of("Rechnungen", "Verträge", "Fotos 2026"), names(restricted));
        assertEquals("err_empty_text", failure(blank));
    }
}
