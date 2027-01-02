# Sorting — шпаргалка

---

### Bubble Sort · Easy
**Ідея:** Кожен прохід "спливає" найбільший неврегульований елемент вправо. Після `i` проходів останні `i` елементів стоять на місці. O(n²) / O(1)

```java
static void bubbleSort(int[] array) {
    int n = array.length;
    for (int i = 0; i < n - 1; i++) {
        for (int j = 0; j < n - 1 - i; j++) {
            if (array[j] > array[j + 1]) {
                int tmp = array[j]; array[j] = array[j + 1]; array[j + 1] = tmp;
            }
        }
    }
}
// [5,1,6,2,3,4] → [1,2,3,4,5,6]
```
