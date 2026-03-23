import java.util.*;

public class InMemoryHistoryManager implements HistoryManager {

    private static final int MAX_SIZE_OF_HISTORY = 10;
    private final LinkedListOfHistory<Task> history = new LinkedListOfHistory<>();
    private final Map<Integer, LinkedListOfHistory.Node<Task>> nodesById = new HashMap<>();

    @Override
    public void add(Task task) {
        if (task == null) return;

        int id = task.getId();

        /*      Так писал я изначально, тут 4 раза обращаемся к мапе, но Map.remove
                не только удаляет запись, НО и возвращает ее значение.
        if (nodesById.get(id) != null) {
            history.removeNode(nodesById.get(id));
            nodesById.remove(id);
        }
         */

        LinkedListOfHistory.Node<Task> oldNode = nodesById.remove(id);

        if (oldNode != null) {
            history.removeNode(oldNode);
        }

        LinkedListOfHistory.Node<Task> node = history.linkLast(task);
        nodesById.put(id, node);

        if (history.getSize() > MAX_SIZE_OF_HISTORY) {
            LinkedListOfHistory.Node<Task> head = history.getHead();

            nodesById.remove(head.data.getId());
            history.removeNode(head);

        }
    }

    @Override
    public void remove(int id) {

        LinkedListOfHistory.Node<Task> node = nodesById.remove(id);
        if (node != null) {
            history.removeNode(node);
        }
    }

    @Override
    public List<Task> getHistory() {
        return history.getTasks();
    }

}