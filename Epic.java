import java.util.ArrayList;

public class Epic extends Task {

    private final ArrayList<Integer> subtasksId = new ArrayList<>();

    public Epic(String name, String description) {
        super(0, name, description, Status.NEW, TypeOfTask.EPIC);
    }

    public Epic(int id, String name, String description, Status status) {
        super(id, name, description, status, TypeOfTask.EPIC);
    }

    @Override
    public String toString() {
        return "Epic{" +
                "id=" + getId() +
                ", name='" + getName() + '\'' +
                ", status=" + getStatus() +
                ", subtaskIds=" + getSubtasksIds() +
                ", description='" + getDescription() + '\'' +
                '}';
    }

    void addSubtasksId(int id) {
        subtasksId.add(id);
    }

    public ArrayList<Integer> getSubtasksIds() {
        return new ArrayList<>(subtasksId);
    }

    public void clearSubtasksIds() {
        subtasksId.clear();
    }
}