package app.folderfactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Turns the five folder lists into the list of all folders to create. The rules are the same as in the Android app. */
public final class FolderPlan {
    public static final int LEVELS = 5;
    public static final int MAX_FOLDERS = 100000;
    public final List<String> roots;
    public final List<String> relativePaths;
    public final int total;

    private FolderPlan(List<String> roots, List<String> paths) {
        if ((long) roots.size() * paths.size() > MAX_FOLDERS)
            throw new PlanException(PlanException.TOO_MANY_FOLDERS, null, 0,
                "The job contains more than 100,000 folders.");
        this.roots = Collections.unmodifiableList(roots);
        relativePaths = Collections.unmodifiableList(paths);
        total = roots.size() * paths.size();
    }

    public static ArrayList<String> parse(String text) {
        Set<String> unique = new LinkedHashSet<>();
        if (text != null) for (String line : text.split("\\r\\n|\\n|\\r")) {
            String name = line.trim();
            if (!name.isEmpty()) unique.add(name);
        }
        return new ArrayList<>(unique);
    }

    public static List<String> expand(List<String> parents, List<String> names, Set<String> selected) {
        ArrayList<String> paths = new ArrayList<>();
        int targets = 0;
        for (String parent : parents) if (selected.isEmpty() || selected.contains(parent)) targets++;
        if ((long) targets * names.size() > MAX_FOLDERS)
            throw new PlanException(PlanException.TOO_MANY_TARGETS, null, 0, "Too many destinations.");
        for (String parent : parents) {
            if (!selected.isEmpty() && !selected.contains(parent)) continue;
            for (String name : names) paths.add(parent.isEmpty() ? name : parent + "/" + name);
        }
        return paths;
    }

    public static FolderPlan build(String[][] names, List<Set<String>> selected, NameRules rules) {
        if (names.length != LEVELS || selected.size() != LEVELS)
            throw new PlanException(PlanException.INVALID_JOB, null, 0, "Invalid number of folder levels.");
        List<List<String>> lists = new ArrayList<>();
        for (String[] level : names) {
            ArrayList<String> unique = new ArrayList<>(new LinkedHashSet<>(Arrays.asList(level)));
            for (String name : unique) if (name.isEmpty() || rules.invalid(name))
                throw new PlanException(PlanException.INVALID_NAME, name, 0, "Invalid folder name: " + name);
            lists.add(unique);
        }
        if (lists.get(0).isEmpty())
            throw new PlanException(PlanException.NEED_MAIN_FOLDERS, null, 0, "No main folder names.");
        List<String> parents = Collections.singletonList("");
        ArrayList<String> paths = new ArrayList<>(parents);
        for (int depth = 1; depth < LEVELS; depth++) {
            if (!lists.get(depth).isEmpty() && parents.isEmpty())
                throw new PlanException(PlanException.MISSING_PARENT, null, depth + 1,
                    "Level " + (depth + 1) + " has no parent folder list.");
            if (!parents.containsAll(selected.get(depth)))
                throw new PlanException(PlanException.SELECTION_GONE, null, depth + 1,
                    "The destination selection for level " + (depth + 1) + " is no longer available.");
            parents = expand(parents, lists.get(depth), selected.get(depth));
            paths.addAll(parents);
            if (paths.size() > MAX_FOLDERS)
                throw new PlanException(PlanException.TOO_MANY_FOLDERS, null, 0, "Too many folders.");
        }
        return new FolderPlan(lists.get(0), paths);
    }
}
