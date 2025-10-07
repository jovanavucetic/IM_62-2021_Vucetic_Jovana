package stacksort;

public interface Command {
    /** Izvrši akciju. */
    void execute();

    /** Vrati stanje pre akcije. */
    void undo();
}
