import java.util.Objects;

public class Task {
    private String name;
    private String description;
    private Status status;
    private final TypeOfTask type;
    private int id;

    @Override
    public String toString() {
        return "Task{" +
                "name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", status=" + status +
                ", id=" + id +
                '}';
    }

    public Task(String name, String description, Status status) {
        this.name = name;
        this.description = description;
        this.status = status;
        this.type = TypeOfTask.TASK;
    }

    public Task(int id, String name, String description, Status status) { // конструктор с ID для удобства при обновлении задачи
        this.id = id;
        this.name = name;
        this.description = description;
        this.status = status;
        this.type = TypeOfTask.TASK;
    }

    protected Task(int id, String name, String description, Status status, TypeOfTask type) { // для наследников
        this.id = id;
        this.name = name;
        this.description = description;
        this.status = status;
        this.type = type;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Task task = (Task) o;
        return id == task.id;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Status getStatus() {
        return status;
    }

    public int getId() {
        return id;
    }

    public TypeOfTask getType() {
        return type;
    }
}