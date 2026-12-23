package app.folderfactory;

/** A user-facing text that is rendered in the current interface language only when it is shown. */
record Msg(String key, Object... args) {
    String render(Texts texts) {
        Object[] values = new Object[args.length];
        for (int i = 0; i < args.length; i++) values[i] = args[i] instanceof Msg msg ? msg.render(texts) : args[i];
        return texts.get(key, values);
    }
}
