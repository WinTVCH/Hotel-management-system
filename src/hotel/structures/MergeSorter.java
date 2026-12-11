package hotel.structures;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MergeSorter<T> {
    private final Comparator<T> comparator;

    public MergeSorter(Comparator<T> comparator){
        this.comparator = comparator;
    }

    public List<T> sort(List<T> items){
        if (items.size() <= 1){
            return new ArrayList<>(items);
        }
        final int middle = items.size() / 2;
        final List<T> left = sort(items.subList(0, middle));
        final List<T> right = sort(items.subList(middle,items.size()));
        return merge(left,right);
    }

    private List<T> merge(List<T> left, List<T> right){
        final List<T> result = new ArrayList<>(left.size() + right.size());
        int leftIndex = 0;
        int rightIndex = 0;
        while (leftIndex < left.size() && rightIndex < right.size()){
            if (this.comparator.compare(left.get(leftIndex), right.get(rightIndex)) <= 0){
                result.add(left.get(leftIndex));
                leftIndex++;
            } else {
                result.add(right.get(rightIndex));
                rightIndex++;
            }
        }
        while (leftIndex < left.size()){
            result.add(left.get(leftIndex));
            leftIndex++;
        }
        while (rightIndex < right.size()){
            result.add(right.get(rightIndex));
            rightIndex++;
        }
        return result;
    }

}
