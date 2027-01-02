# Strings — шпаргалка

---

### Reverse String · Easy
**Ідея:** Два вказівники з обох кінців, міняємо символи місцями. O(n) / O(n) — через char[]

```java
static String reverseString(String s) {
    char[] chars = s.toCharArray();
    for (int i = 0, j = chars.length - 1; i < j; i++, j--) {
        char tmp = chars[i]; chars[i] = chars[j]; chars[j] = tmp;
    }
    return new String(chars);
}
// "This is my string" → "gnirts ym si sihT"
```

---

### Reverse Words in String · Easy
**Ідея:** Розбити на слова, розвернути масив слів двома вказівниками, склеїти. O(n) / O(n)

```java
static String reverseWords(String s) {
    String[] words = s.split("\\s+");
    int left = 0, right = words.length - 1;
    while (left < right) {
        String tmp = words[left]; words[left] = words[right]; words[right] = tmp;
        left++; right--;
    }
    return String.join(" ", words);
}
// "Hello World Dmytro" → "Dmytro World Hello"
```
