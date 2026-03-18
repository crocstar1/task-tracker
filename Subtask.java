public class Subtask extends Task {
    private int epicId;

    public Subtask(String name, String description, int epicId) {
        super(0, name, description, Status.NEW,TypeOfTask.SUBTASK);
        this.epicId = epicId;
    }

    public Subtask(int id, String name, String description, Status status, int epicId) {
        super(id, name, description, status, TypeOfTask.SUBTASK);
        this.epicId = epicId;
    }

    @Override
    public String toString() {
        return "Subtask{" +
                "id=" + getId() +
                ", epicId=" + getEpicId() +
                ", name='" + getName() + '\'' +
                ", status=" + getStatus() +
                ", description='" + getDescription() + '\'' +
                '}';
    }

    public int getEpicId() {
        return epicId;
    }
}