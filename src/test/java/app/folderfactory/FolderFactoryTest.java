package app.folderfactory;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** The tests of the Android app: planning and execution in memory, progress arithmetic, rules of the debug log. */
class FolderFactoryTest {
    static List<Set<String>> targets() {
        List<Set<String>> result = new ArrayList<>();
        for (int x = 0; x < 5; x++) result.add(new LinkedHashSet<>());
        return result;
    }

    static int rejectCode(String[][] names, List<Set<String>> selected) {
        try {
            FolderPlan.build(names, selected, NameRules.LINUX);
            throw new AssertionError("Invalid plan accepted");
        } catch (PlanException expected) {
            return expected.code;
        }
    }

    static final class MemoryStore implements FolderExecutor.Store<String> {
        final Set<String> folders = new LinkedHashSet<>(Collections.singleton("target"));
        final Set<String> files = new HashSet<>();

        public FolderExecutor.Result<String> ensure(String parent, String name) {
            assertTrue(folders.contains(parent), "Parent exists before its children");
            String path = parent + "/" + name;
            if (files.contains(path)) throw new IllegalStateException("File collision");
            return new FolderExecutor.Result<>(path, folders.add(path));
        }
    }

    @Test void planning() {
        assertTrue(FolderPlan.parse(" A \r\nB\nA\r\n\n").equals(Arrays.asList("A", "B")), "Trim, line endings, deduplication");
        String[][] levels = {{"Alpha", "Beta"}, {"Docs", "Media"}, {"Drafts", "Final"}, {"Old", "New"}, {"Done"}};
        List<Set<String>> selected = targets();
        FolderPlan all = FolderPlan.build(levels, selected, NameRules.LINUX);
        assertTrue(all.total == 46, "All targets by default, all five levels, two roots");
        assertTrue(all.relativePaths.contains("Media/Final/New/Done"), "Deepest level present");
        selected.get(2).add("Docs");
        selected.get(3).add("Docs/Final");
        selected.get(4).addAll(Arrays.asList("Docs/Final/Old", "Docs/Final/New"));
        FolderPlan selective = FolderPlan.build(levels, selected, NameRules.LINUX);
        assertTrue(selective.total == 18, "Selection cascades across depths");
        assertTrue(!selective.relativePaths.contains("Media/Drafts"), "Unselected parent has no grandchildren");
        assertTrue(!selective.relativePaths.contains("Docs/Drafts/Old"), "Full paths distinguish same-level names");
        assertTrue(selective.relativePaths.contains("Docs/Final/Old/Done") && selective.relativePaths.contains("Docs/Final/New/Done"),
            "Multiple selected parents");
        MemoryStore store = new MemoryStore();
        FolderExecutor<String> executor = new FolderExecutor<>();
        FolderExecutor.Stats first = executor.execute(selective, "target", store, () -> false, (s, p, o) -> {});
        assertTrue(first.created == 18 && first.failed == 0 && first.done == selective.total, "Creates planned directories");
        assertTrue(store.folders.contains("target/Beta/Docs/Final/New/Done"), "Applied inside every main folder");
        assertTrue(!store.folders.contains("target/Alpha/Media/Final"), "Does not create unselected branches");
        FolderExecutor.Stats repeat = executor.execute(selective, "target", store, () -> false, (s, p, o) -> {});
        assertTrue(repeat.created == 0 && repeat.existing == 18, "Existing folders reused on repeat");
        MemoryStore collision = new MemoryStore();
        collision.files.add("target/Alpha/Docs");
        FolderExecutor.Stats errors = executor.execute(selective, "target", collision, () -> false, (s, p, o) -> {});
        assertTrue(errors.done == 18 && errors.failed == 7 && errors.created == 11, "Failed subtree skipped; other root continues");
        assertTrue(!collision.folders.contains("target/Alpha/Docs/Final"), "No writes under failed parent");
        assertTrue(errors.created + errors.existing + errors.failed == errors.done, "Progress counts every outcome");
        MemoryStore cancelled = new MemoryStore();
        FolderExecutor.Stats interrupted = executor.execute(all, "target", cancelled, () -> cancelled.folders.size() >= 4, (s, p, o) -> {});
        assertTrue(interrupted.cancelled && interrupted.done == 3, "Cancellation prevents later writes");
        int[] listenerCalls = {0};
        executor.execute(all, "target", new MemoryStore(), () -> false, (s, p, o) -> listenerCalls[0]++);
        assertTrue(listenerCalls[0] == all.total, "Listener called once per folder");
        selected.get(2).clear();
        selected.get(3).clear();
        selected.get(4).clear();
        assertTrue(FolderPlan.build(levels, selected, NameRules.LINUX).total == all.total, "Clearing selection restores all destinations");
        selected.get(2).addAll(Arrays.asList("Docs", "Media"));
        assertTrue(FolderPlan.build(levels, selected, NameRules.LINUX).total == all.total, "Selecting multiple parents uses their union");
        selected.get(2).add("removed");
        assertTrue(rejectCode(levels, selected) == PlanException.SELECTION_GONE, "Removed selection rejected");
        assertTrue(rejectCode(new String[][] {{"H"}, {}, {"child"}, {}, {}}, targets()) == PlanException.MISSING_PARENT, "Gap rejected");
        assertTrue(rejectCode(new String[][] {{"../escape"}, {}, {}, {}, {}}, targets()) == PlanException.INVALID_NAME, "Slash rejected");
        assertTrue(rejectCode(new String[][] {{"H"}, {".."}, {}, {}, {}}, targets()) == PlanException.INVALID_NAME, "Dot-dot rejected");
        assertTrue(rejectCode(new String[][] {{}, {}, {}, {}, {}}, targets()) == PlanException.NEED_MAIN_FOLDERS, "Empty job rejected");
        assertTrue(rejectCode(new String[][] {{"H"}, {}, {}, {}}, targets()) == PlanException.INVALID_JOB, "Wrong level count rejected");
        try {
            FolderPlan.build(new String[][] {{"H"}, {"x"}, {}, {}, {}}, targets(), NameRules.LINUX);
            assertTrue(true, "Valid two-level plan");
        } catch (PlanException ex) {
            throw new AssertionError("Valid plan rejected");
        }
        PlanException gap = null;
        try { FolderPlan.build(new String[][] {{"H"}, {}, {}, {"x"}, {}}, targets(), NameRules.LINUX); } catch (PlanException ex) { gap = ex; }
        assertTrue(gap != null && gap.level == 4, "Missing parent reports the level whose parent list is empty");
        FolderPlan rootOnly = FolderPlan.build(new String[][] {{"H", "H"}, {}, {}, {}, {}}, targets(), NameRules.LINUX);
        assertTrue(rootOnly.total == 1, "Optional empty levels and duplicate roots");
        assertTrue(!NameRules.LINUX.invalid("Notes (2) & Drafts – Ü") && !NameRules.WINDOWS.invalid("Notes (2) & Drafts – Ü"), "Unicode and normal punctuation allowed");
        String[] many = new String[320];
        for (int x = 0; x < many.length; x++) many[x] = "N" + x;
        int code = rejectCode(new String[][] {{"H"}, many, many, {}, {}}, targets());
        assertTrue(code == PlanException.TOO_MANY_FOLDERS || code == PlanException.TOO_MANY_TARGETS, "Size limit");
    }

    @Test void progress() {
        assertTrue(Progress.percent(0, 0) == 0 && Progress.percent(1, 3) == 33 && Progress.percent(3, 3) == 100, "Percent");
        assertTrue(Progress.percent(5, 3) == 100, "Percent is capped");
        assertTrue(Progress.permille(1, 3) == 333 && Progress.permille(0, 0) == 0, "Permille");
        assertTrue(Progress.remaining(10000, 0, 10) == -1, "No estimate before the first folder");
        assertTrue(Progress.remaining(1000, 5, 10) == -1, "No estimate in the first 1.5 seconds");
        assertTrue(Progress.remaining(10000, 10, 10) == -1, "No estimate when finished");
        assertTrue(Progress.remaining(10000, 25, 100) == 30000, "Linear estimate");
        assertTrue(Progress.duration(0, Locale.ROOT).equals("0:00"), "Zero duration");
        assertTrue(Progress.duration(65_000, Locale.ROOT).equals("1:05"), "Minutes and seconds");
        assertTrue(Progress.duration(3_726_000, Locale.ROOT).equals("1:02:06"), "Hours");
        assertTrue(Progress.duration(-5, Locale.ROOT).equals("0:00"), "Negative durations clamp to zero");
    }

    @Test void logRules() {
        long day = LogRules.DAY_MS, installed = 1_000_000_000_000L;
        assertTrue(LogRules.reason(installed + 1000, installed, false, 1, 999_999) == LogRules.FIRST_DAY, "First 24 hours");
        assertTrue(LogRules.reason(installed + day - 1, installed, false, 1, 999_999) == LogRules.FIRST_DAY, "End of first day");
        assertTrue(LogRules.reason(installed + day, installed, false, 1, 999_999) == LogRules.OFF, "Off after first day");
        assertTrue(LogRules.reason(installed + 2 * day, installed, false, 1, 30_000) == LogRules.AFTER_START, "First minute after start");
        assertTrue(LogRules.reason(installed + 2 * day, installed, false, 1, 60_000) == LogRules.OFF, "Off after the first minute");
        assertTrue(LogRules.reason(installed + 2 * day, installed, false, 15, 10 * 60_000) == LogRules.AFTER_START, "Custom period");
        assertTrue(LogRules.reason(installed + 2 * day, installed, false, LogRules.PERMANENT, Long.MAX_VALUE / 2) == LogRules.ALWAYS, "Permanent");
        assertTrue(LogRules.reason(installed + 2 * day, installed, true, 1, Long.MAX_VALUE / 2) == LogRules.INSTANT, "Instant");
        assertTrue(LogRules.reason(installed + 2 * day, 0, false, 1, 999_999) == LogRules.OFF, "Unknown install time");
        assertTrue(LogRules.validWindow(1) && LogRules.validWindow(LogRules.MAX_WINDOW_MINUTES) && LogRules.validWindow(LogRules.PERMANENT),
            "Valid periods");
        assertTrue(!LogRules.validWindow(0) && !LogRules.validWindow(LogRules.MAX_WINDOW_MINUTES + 1) && !LogRules.validWindow(-2),
            "Invalid periods");
        assertTrue(LogRules.DEFAULT_WINDOW_MINUTES == 1, "Default: first minute after start");
    }
}
