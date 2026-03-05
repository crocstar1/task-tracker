import java.util.*;

public class InMemoryHistoryManager implements HistoryManager {

    private static final int MAX_SIZE_OF_HISTORY = 10;
    private LinkedListOfHistory<Task> historyOfTasks = new LinkedListOfHistory<>();
    private List<Task> tasksHistory = new ArrayList<>();
    private Map<Integer, LinkedListOfHistory.Node<Task>> tasksNode = new HashMap<>();

    @Override
    public void add(Task task) {
        if (task == null) return;

        LinkedListOfHistory.Node<Task> node = historyOfTasks.linkLast(task);

        if (tasksNode.containsKey(task.getId())) {
            historyOfTasks.removeNode(tasksNode.get(task.getId()));
            tasksNode.remove(task.getId());
        } else {
            tasksNode.put(task.getId(), node);
        }

        if (historyOfTasks.getSize() > MAX_SIZE_OF_HISTORY) {
            LinkedListOfHistory.Node<Task> head = historyOfTasks.getHead();

            tasksNode.remove(head.data.getId());
            historyOfTasks.removeNode(head);

        }
    }

    @Override
    public void remove(int id) {

    }

    @Override
    public List<Task> getHistory() {
        return new ArrayList<>(tasksHistory);
    }

}
