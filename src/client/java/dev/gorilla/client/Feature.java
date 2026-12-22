package dev.gorilla.client;

public final class Feature {
    private final String id;
    private final String name;
    private final String category;
    private boolean enabled;

    public Feature(String id, String name, String category) {
        this.id = id;
        this.name = name;
        this.category = category;
    }

    public String id() { return id; }
    public String name() { return name; }
    public String category() { return category; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public void toggle() { enabled = !enabled; }
}
