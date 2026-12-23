package app.folderfactory;

import java.util.HashMap;
import java.util.Map;

/** Executes a plan for the file system and for in-memory tests. */
public final class FolderExecutor<T> {
    public interface Store<T> { Result<T> ensure(T parent, String name) throws Exception; }
    public interface Listener { void progress(Stats stats, String path, String outcome); }
    public interface Cancellation { boolean cancelled(); }
    public static final class Result<T> {
        public final T folder;
        public final boolean created;
        public Result(T folder, boolean created) { this.folder = folder; this.created = created; }
    }
    public static final class Stats {
        public int done, created, existing, failed;
        public boolean cancelled;
    }

    public Stats execute(FolderPlan plan, T destination, Store<T> store, Cancellation cancellation, Listener listener) {
        Stats stats = new Stats();
        for (String root : plan.roots) {
            Map<String, T> resolved = new HashMap<>();
            for (String relative : plan.relativePaths) {
                if (cancellation.cancelled()) { stats.cancelled = true; return stats; }
                String path = relative.isEmpty() ? root : root + "/" + relative;
                int slash = relative.lastIndexOf('/');
                String parentPath = slash < 0 ? "" : relative.substring(0, slash);
                String name = relative.isEmpty() ? root : relative.substring(slash + 1);
                T parent = relative.isEmpty() ? destination : resolved.get(parentPath);
                String outcome;
                try {
                    if (parent == null) throw new IllegalStateException("parent folder failed; skipped");
                    Result<T> result = store.ensure(parent, name);
                    if (result.folder == null) throw new IllegalStateException("no folder returned");
                    resolved.put(relative, result.folder);
                    if (result.created) { stats.created++; outcome = "CREATED"; }
                    else { stats.existing++; outcome = "EXISTS"; }
                } catch (Exception ex) { stats.failed++; outcome = "ERROR (" + ex.getMessage() + ")"; }
                stats.done++;
                listener.progress(stats, path, outcome);
            }
        }
        return stats;
    }
}
