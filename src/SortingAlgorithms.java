import java.util.*;

public class SortingAlgorithms {

    // ========== SELECTION SORT (Slide 4 da aula HeapSort) ==========
    public static List<Commit> selectionSort(List<Commit> commits) {
        List<Commit> sorted = new ArrayList<>(commits);
        int n = sorted.size();

        // Selecione o menor item do vetor
        for (int i = 0; i < n - 1; i++) {
            int minIdx = i;
            // Encontra o menor item entre os n-i itens restantes
            for (int j = i + 1; j < n; j++) {
                if (sorted.get(j).getTimestamp() < sorted.get(minIdx).getTimestamp()) {
                    minIdx = j;
                }
            }
            // Troca com o item da posição i
            if (minIdx != i) {
                Commit temp = sorted.get(i);
                sorted.set(i, sorted.get(minIdx));
                sorted.set(minIdx, temp);
            }
        }
        return sorted;
    }

    // Selection Sort Estável usando Hash
    public static List<Commit> selectionSortStable(List<Commit> commits) {
        HashTable hash = new HashTable(commits.size() / 10 + 1);
        
        // Agrupa commits por timestamp preservando ordem original
        for (Commit commit : commits) {
            hash.insert(commit);
        }
        
        // Retorna ordenado com estabilidade
        return hash.getAllSorted();
    }

    // ========== QUICKSORT (Algoritmo de Partição) ==========
    public static List<Commit> quickSort(List<Commit> commits) {
        if (commits.size() <= 1) return new ArrayList<>(commits);
        
        List<Commit> sorted = new ArrayList<>(commits);
        quickSortRec(sorted, 0, sorted.size() - 1);
        return sorted;
    }

    private static void quickSortRec(List<Commit> arr, int low, int high) {
        if (low < high) {
            int pi = partition(arr, low, high);
            quickSortRec(arr, low, pi - 1);
            quickSortRec(arr, pi + 1, high);
        }
    }

    private static int partition(List<Commit> arr, int low, int high) {
        long pivot = arr.get(high).getTimestamp();
        int i = low - 1;

        for (int j = low; j < high; j++) {
            if (arr.get(j).getTimestamp() <= pivot) {
                i++;
                Commit temp = arr.get(i);
                arr.set(i, arr.get(j));
                arr.set(j, temp);
            }
        }

        Commit temp = arr.get(i + 1);
        arr.set(i + 1, arr.get(high));
        arr.set(high, temp);
        return i + 1;
    }

    // QuickSort Estável usando AVL
    public static List<Commit> quickSortStable(List<Commit> commits) {
        AVLTree avl = new AVLTree();
        for (Commit commit : commits) {
            avl.insert(commit);
        }
        return avl.inOrder();
    }

    // ========== HEAPSORT (Slides 17-22 da aula HeapSort) ==========
    public static List<Commit> heapSort(List<Commit> commits) {
        List<Commit> sorted = new ArrayList<>(commits);
        int n = sorted.size();

        // Etapa 1: Constrói o heap (Build-Max-Heap)
        buildMaxHeap(sorted, n);

        // Etapa 2: Repete a operação de remoção da raiz n-1 vezes
        for (int i = n - 1; i > 0; i--) {
            // Move a raiz atual para o final
            Commit temp = sorted.get(0);
            sorted.set(0, sorted.get(i));
            sorted.set(i, temp);
            
            // Chama maxHeapify na raiz reduzida
            maxHeapify(sorted, i, 0);
        }
        return sorted;
    }

    // Constrói Max-Heap (slide 19 da aula HeapSort)
    private static void buildMaxHeap(List<Commit> arr, int n) {
        // Começa do último nó não-folha até a raiz
        for (int i = n / 2 - 1; i >= 0; i--) {
            maxHeapify(arr, n, i);
        }
    }

    // Max-Heapify (slide 18 da aula HeapSort)
    private static void maxHeapify(List<Commit> arr, int n, int i) {
        int largest = i;
        int left = 2 * i + 1;  // Filho esquerdo: 2k
        int right = 2 * i + 2; // Filho direito: 2k+1

        // Se filho esquerdo é maior que a raiz
        if (left < n && arr.get(left).getTimestamp() > arr.get(largest).getTimestamp()) {
            largest = left;
        }

        // Se filho direito é maior que o maior até agora
        if (right < n && arr.get(right).getTimestamp() > arr.get(largest).getTimestamp()) {
            largest = right;
        }

        // Se o maior não é a raiz
        if (largest != i) {
            Commit temp = arr.get(i);
            arr.set(i, arr.get(largest));
            arr.set(largest, temp);

            // Recursivamente heapify a subárvore afetada
            maxHeapify(arr, n, largest);
        }
    }

    // HeapSort Estável usando Árvore Rubro-Negra
    public static List<Commit> heapSortStable(List<Commit> commits) {
        RedBlackTree rbt = new RedBlackTree();
        for (Commit commit : commits) {
            rbt.insert(commit);
        }
        return rbt.inOrder();
    }

    // ========== VERIFICAÇÃO DE ESTABILIDADE ==========
    public static boolean isStable(List<Commit> sorted) {
        for (int i = 0; i < sorted.size() - 1; i++) {
            Commit current = sorted.get(i);
            Commit next = sorted.get(i + 1);
            
            // Se timestamps iguais, verifica se ordem original foi preservada
            if (current.getTimestamp() == next.getTimestamp()) {
                if (current.getOriginalOrder() > next.getOriginalOrder()) {
                    return false;
                }
            }
        }
        return true;
    }
}