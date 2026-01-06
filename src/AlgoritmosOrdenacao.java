import java.util.Date;
import java.util.List;

public class AlgoritmosOrdenacao {

    public static void selectionSort(List<Date> lista) {
        int n = lista.size();

        for (int i = 0; i < n - 1; i++) {
            int menor = i;

            for (int j = i + 1; j < n; j++) {
                if (lista.get(j).compareTo(lista.get(menor)) < 0) {
                    menor = j;
                }
            }

            Date aux = lista.get(i);
            lista.set(i, lista.get(menor));
            lista.set(menor, aux);
        }
    }

    public static void quickSort(List<Date> lista, int esq, int dir) {
        int i = esq, j = dir;

        Date pivo = lista.get((esq + dir) / 2);

        while (i <= j) {
            while (lista.get(i).compareTo(pivo) < 0) i++;
            while (lista.get(j).compareTo(pivo) > 0) j--;

            if (i <= j) {
                Date aux = lista.get(i);
                lista.set(i, lista.get(j));
                lista.set(j, aux);
                i++;
                j--;
            }
        }

        if (esq < j) quickSort(lista, esq, j);
        if (i < dir) quickSort(lista, i, dir);
    }

    public static void heapSort(List<Date> lista) {
        int n = lista.size();

        // BuildMaxHeap (inicio = n/2)
        for (int i = n / 2; i >= 0; i--) {
            maxHeapfy(lista, i, n);
        }

        // Remove elementos do heap
        for (int i = n - 1; i > 0; i--) {
            Date aux = lista.get(0);
            lista.set(0, lista.get(i));
            lista.set(i, aux);

            maxHeapfy(lista, 0, i);
        }
    }

    private static void maxHeapfy(List<Date> lista, int i, int heapSize) {
        int esq = 2 * i + 1;
        int dir = 2 * i + 2;
        int maior = i;

        if (esq < heapSize && lista.get(esq).compareTo(lista.get(maior)) > 0) {
            maior = esq;
        }

        if (dir < heapSize && lista.get(dir).compareTo(lista.get(maior)) > 0) {
            maior = dir;
        }

        if (maior != i) {
            Date aux = lista.get(i);
            lista.set(i, lista.get(maior));
            lista.set(maior, aux);

            maxHeapfy(lista, maior, heapSize);
        }
    }
}
