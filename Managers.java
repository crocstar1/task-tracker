public final class Managers {

    private Managers() {}

    public static TaskManager getDefault() { // вызываем в main, создается история и этот объект передает в конструктор new..
        return new InMemoryTaskManager(getDefaultHistory());
    }

    public static HistoryManager getDefaultHistory() {
        return new InMemoryHistoryManager();
    }
}