# Huffman Coding

**A file compressor with a desktop interface, written in Java on data structures built from scratch:** it brings its own hash map, array list and min-heap instead of using Java's.

![Java 11+](https://img.shields.io/badge/Java-11%2B-ED8B00?logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/UI-JavaFX-1a6fb0)
![Checksum: CRC-32](https://img.shields.io/badge/integrity-CRC--32-2ea44f)

![The Compress tab after compressing a 1.06 MB text file: the Huffman code of every character, the file header, a report showing 39.67% saved, and a pie chart of original against compressed size](docs/images/compress.png)

Huffman coding gives frequent characters short codes and rare ones long codes. No other scheme that gives each character its own whole-bit code can do better. The app shows that happening: pick a file, and it lists the code of every character, the header it wrote and how close the result came to the theoretical limit.

| Tiny Shakespeare, plain text | |
|---|---:|
| Original | 1,115,394 bytes |
| Compressed | 672,327 bytes |
| Saved | **39.7%** |
| Efficiency against the entropy limit | **99.2%** |

## Run it

**Ubuntu / Debian**

```bash
sudo apt install default-jdk openjfx libgoogle-gson-java

git clone https://github.com/Baraa-Rj/Huffman-coding
cd Huffman-coding

FX="--module-path /usr/share/openjfx/lib --add-modules javafx.controls,javafx.fxml,javafx.media"
mkdir -p out
javac -d out $FX -cp /usr/share/java/gson.jar $(find src/main/java -name '*.java')
cp -r src/main/resources/* out/
java $FX -cp out:/usr/share/java/gson.jar com.yourcompany.huffman.MainApp
```

Press **Get Started**, then choose a file in the **Compress** tab. Compressed files get the extension `.huff`, and the **Decompress** tab restores them. The [`pom.xml`](pom.xml) also defines a `javafx:run` goal for Maven users.

**From the command line**

```bash
java -cp out:/usr/share/java/gson.jar com.yourcompany.huffman.test.HuffmanCommandLineTest notes.txt
java -cp out:/usr/share/java/gson.jar com.yourcompany.huffman.test.HuffmanCommandLineTest -d notes.txt.huf
```

## How it works

```mermaid
flowchart LR
    F[File] --> C[Count each byte<br/>CustomHashMap]
    C --> H[Merge the two rarest,<br/>again and again<br/>MinHeap]
    H --> T[Huffman tree]
    T --> K[Code table]
    K --> W[Write bits]
    W --> O[".huff file<br/>header + CRC-32 + data"]
```

The header stores the character counts instead of the codes. The decompressor rebuilds the same tree from them, decodes the data and compares the CRC-32 checksum before it reports success.

| Structure | Used for |
|---|---|
| `CustomHashMap` | Character counts and the code table. Separate chaining, grows when it fills up. |
| `MinHeap` | Taking the two rarest nodes while building the tree |
| `CustomArrayList` | The code table shown in the report. Implements Java's `List`. |

They live in [`util/`](src/main/java/com/yourcompany/huffman/util), along with a binary search tree that the app does not use yet. Unit tests are in [`src/test`](src/test/java/com/yourcompany/huffman).

## Limitations

- **Use it for text.** Files with many different byte values, such as images, usually fail the checksum on the way back. When two characters are equally common, the decompressor can order them differently and rebuild a different tree.
- Very small files can grow, because the header is larger than the saving.
- `run.sh` does not find the Gson library, so use the commands above.
