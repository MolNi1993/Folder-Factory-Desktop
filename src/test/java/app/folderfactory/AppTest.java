package app.folderfactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AppTest {
    @TempDir Path folder;

    /** Uses the folder of the portable edition, so the tests never touch the settings of the user. */
    @BeforeEach void portable() throws IOException {
        Files.createDirectory(folder.resolve("data"));
        System.setProperty("app.dir", folder.toString());
    }

    @AfterEach void reset() { System.clearProperty("app.dir"); }

    private App app() {
        App app = new App(Dirs.find());
        assertEquals(folder.resolve("data"), app.dirs.data);
        return app;
    }

    private static List<Set<String>> all() {
        List<Set<String>> result = new ArrayList<>();
        for (int i = 0; i < FolderPlan.LEVELS; i++) result.add(new LinkedHashSet<>());
        return result;
    }

    private static JobState.Snapshot run(App app, String[][] names, List<Set<String>> targets) {
        app.start(names, targets);
        app.awaitWorker(60_000);
        assertFalse(app.isRunning());
        return app.job.snapshot();
    }

    @Test void createsCompletesAndNeverOverwrites() throws Exception {
        Path target = Files.createDirectory(folder.resolve("Ziel äöü"));
        String[][] names = {{"Prüfung 1", "照片"}, {"Docs", "Média"}, {"Entwurf"}, {"alt", "neu"}, {"Ende"}};
        List<Set<String>> selected = all();
        selected.get(2).add("Docs");
        selected.get(4).add("Docs/Entwurf/neu");
        App app = app();
        app.setDestination(target);
        JobState.Snapshot first = run(app, names, selected);
        assertEquals(JobState.Result.DONE, first.result());
        assertEquals(2 * (1 + 2 + 1 + 2 + 1), first.created());
        assertTrue(Files.isDirectory(target.resolve("照片/Docs/Entwurf/neu/Ende")));
        assertFalse(Files.exists(target.resolve("照片/Média/Entwurf")));
        assertFalse(Files.exists(target.resolve("照片/Docs/Entwurf/alt/Ende")));

        Path file = Files.writeString(target.resolve("照片/Docs/keep.txt"), "content");
        Files.delete(target.resolve("Prüfung 1/Docs/Entwurf/alt"));
        JobState.Snapshot second = run(app, names, selected);
        assertEquals(1, second.created());
        assertEquals(first.created() - 1, second.existing());
        assertEquals("content", Files.readString(file));

        String log = Files.readString(app.log.files().stream().filter(RunLog::isJob).findFirst().orElseThrow());
        assertTrue(log.contains("CREATED: Prüfung 1/Docs/Entwurf/alt"), log);
        assertTrue(log.contains("Finished: 1 created, 13 already existed, 0 errors, 14 / 14"), log);
    }

    @Test void aFileInTheWayIsReportedAndKept() throws Exception {
        Path target = Files.createDirectory(folder.resolve("target"));
        Files.createDirectory(target.resolve("A"));
        Files.writeString(target.resolve("A/Docs"), "a file");
        App app = app();
        app.setDestination(target);
        JobState.Snapshot state = run(app, new String[][]{{"A", "B"}, {"Docs", "Media"}, {"Sub"}, {}, {}}, all());
        assertEquals(2, state.failed());
        assertEquals(1, state.existing());
        assertEquals(7, state.created());
        assertEquals("a file", Files.readString(target.resolve("A/Docs")));
        assertTrue(state.resultLine(Texts.ENGLISH).startsWith("Finished: 7 created, 1 already existed, 2 errors"));
    }

    @Test void aMissingDestinationStopsTheJob() {
        App app = app();
        app.setDestination(folder.resolve("gone"));
        JobState.Snapshot state = run(app, new String[][]{{"A"}, {}, {}, {}, {}}, all());
        assertEquals(JobState.Result.ERROR, state.result());
        assertFalse(Files.exists(folder.resolve("gone")));
        assertTrue(state.resultLine(new Texts("de")).contains("Zielordner existiert nicht mehr"));
    }

    @Test void aLargeJobCanBeCancelled() throws Exception {
        Path target = Files.createDirectory(folder.resolve("target"));
        String[] many = new String[300];
        for (int i = 0; i < many.length; i++) many[i] = "N" + i;
        App app = app();
        app.setDestination(target);
        app.start(new String[][]{many, many, {}, {}, {}}, all());
        while (app.job.snapshot().done() < 10) Thread.onSpinWait();
        app.cancel();
        app.awaitWorker(60_000);
        JobState.Snapshot state = app.job.snapshot();
        assertEquals(JobState.Result.CANCELLED, state.result());
        assertTrue(state.done() < state.total());
        assertEquals(90_300, state.total());
    }

    @Test void stateSurvivesARestart() {
        App app = app();
        app.setLanguage("fr");
        app.setDestination(folder);
        app.lists.replace(Map.of("names0", "Été\n  B\n", "targets2", "x\ny/z"));
        app.settings.put("running", true); // as if the computer had been switched off
        App restarted = app();
        assertEquals("fr", restarted.texts.language.code());
        assertFalse(restarted.needsLanguageChoice());
        assertEquals(folder, restarted.destination());
        assertEquals("Été\n  B\n", restarted.lists.get("names0"));
        assertEquals("x\ny/z", restarted.lists.get("targets2"));
        assertEquals(JobState.Result.INTERRUPTED, restarted.job.snapshot().result());
        assertEquals(JobState.Result.NONE, app().job.snapshot().result());
    }

    @Test void logging() throws Exception {
        App app = app();
        assertEquals(LogRules.FIRST_DAY, app.log.reason());
        assertNotNull(app.log.current());
        app.settings.put("firstStart", System.currentTimeMillis() - 25L * 60 * 60 * 1000);
        app = app();
        assertEquals(LogRules.AFTER_START, app.log.reason());
        app.log.app("Grüße");
        assertTrue(Files.readString(app.log.current()).contains("| Grüße"));
        app.log.setInstant(true);
        assertEquals(LogRules.INSTANT, app.log.reason());
        assertTrue(app.log.deleteAll() >= 1);
        assertNull(app.log.current());
        app.log.setInstant(false);
        app.log.setWindowMinutes(LogRules.PERMANENT);
        assertEquals(LogRules.ALWAYS, app.log.reason());
    }

    @Test void secondStartHandsItsFilesToTheFirst() throws IOException {
        SingleInstance first = new SingleInstance(folder);
        assertTrue(first.isFirst());
        assertNull(first.poll());
        first.send(List.of("/tmp/ä b", "/tmp/c.txt"));
        assertEquals(List.of("/tmp/ä b", "/tmp/c.txt"), first.poll());
        assertNull(first.poll());
        first.send(List.of());
        assertEquals(List.of(), first.poll());
    }

    /** Every text used in the code exists in every language, and no text is left over. */
    @Test void textsAreComplete() throws IOException {
        StringBuilder code = new StringBuilder();
        try (var files = Files.list(Path.of("src/main/java/app/folderfactory"))) { for (Path file : files.toList()) code.append(Files.readString(file)); }
        Set<String> known = keys("en"), unused = new HashSet<>(known);
        var literal = Pattern.compile("\"([a-z][a-z_0-9]+)\"").matcher(code);
        while (literal.find()) unused.remove(literal.group(1));
        assertEquals(Set.of(), unused);
        var used = Pattern.compile("(?:texts\\.get|new Msg|new UserException)\\(\"([a-z_0-9]+)\"").matcher(code);
        while (used.find()) assertTrue(known.contains(used.group(1)), used.group(1));
        for (Texts.Language language : Texts.LANGUAGES) assertEquals(known, keys(language.code()), language.code());
    }

    private static Set<String> keys(String language) throws IOException {
        Properties texts = new Properties();
        try (var in = Files.newBufferedReader(Path.of("src/main/resources/app/folderfactory/strings/" + language + ".properties"))) { texts.load(in); }
        return texts.stringPropertyNames();
    }
}
