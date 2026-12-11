package hotel.structures;

import hotel.housekeeping.HousekeepingTask;
import java.util.ArrayList;
import java.util.List;

public class TaskHeap {
    private HousekeepingTask[] heap = new HousekeepingTask[16];
    private int size;

    public void push(HousekeepingTask task){
        if (this.size == this.heap.length){
            final HousekeepingTask[] bigger = new HousekeepingTask[this.heap.length * 2];
            for (int index = 0; index < this.size; index++){
                bigger[index] = this.heap[index];
            }
            this.heap = bigger;
        }
        this.heap[this.size] = task;
        siftUp(this.size);
        this.size++;
    }

    public HousekeepingTask peek(){
        return this.size == 0 ? null : this.heap[0];
    }

    public HousekeepingTask pop(){
        if (this.size == 0){
            return null;
        }
        final HousekeepingTask top = this.heap[0];
        this.size--;
        this.heap[0] = this.heap[this.size];
        this.heap[this.size] = null;
        siftDown(0);
        return top;
    }

    public int size(){
        return this.size;
    }

    public boolean isEmpty(){
        return this.size == 0;
    }

    public List<HousekeepingTask> toOrderedList(){
        final TaskHeap copy = new TaskHeap();
        for (int i = 0; i < this.size; i++){
            copy.push(this.heap[i]);
        }
        final List<HousekeepingTask> result = new ArrayList<>();
        while (!copy.isEmpty()){
            result.add(copy.pop());
        }
        return result;
    }

    private void siftUp(int index){
        while (index > 0){
            final int parent = (index - 1) / 2;
            if (this.heap[index].compareTo(this.heap[parent]) <= 0){
                return;
            }
            swap(index, parent);
            index = parent;
        }
    }

    private void siftDown(int index){
        while (index < this.size / 2){
            final int left = index * 2 + 1;
            final int right = left + 1;
            int largest = index;
            if (this.heap[left].compareTo(this.heap[largest]) > 0){
                largest = left;
            }
            if (right < this.size && this.heap[right].compareTo(this.heap[largest]) > 0){
                largest = right;
            }
            if (largest == index){
                return;
            }
            swap(index,largest);
            index = largest;
        }
    }

    private void swap(int a, int b){
        final HousekeepingTask temp = this.heap[a];
        this.heap[a] = this.heap[b];
        this.heap[b] = temp;
    }

}
