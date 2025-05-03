# Huffman Coding Compression Application

A full-featured file compression application using Huffman coding algorithm with custom data structures and an integrated music player.

## Features

### Compression Features
- Efficient file compression using Huffman coding algorithm
- Custom data structures for enhanced performance:
  - `CustomHashMap` with separate chaining for collision resolution
  - `CustomArrayList` with dynamic resizing
  - Custom `MinHeap` implementation
- Rich statistical analysis of compression results
- Visual representation of compression via charts
- Support for any file type

### UI Features
- Modern JavaFX-based user interface
- Easy-to-use tabbed interface
- Real-time progress tracking
- Detailed statistics and visual charts
- File header inspection

### Music Player
- Integrated music player in the bottom-right corner
- Play/pause, previous/next track controls
- Volume control slider
- Position tracking and seeking
- Auto-advances to the next song when current song ends
- Supports multiple MP3 files

## Requirements

- Java 11 or higher
- JavaFX 11 or higher
- OpenJFX libraries

## Installation

1. Ensure Java and JavaFX are installed on your system.
   ```
   sudo apt-get install openjfx
   ```

2. Clone this repository:
   ```
   git clone <repository-url>
   ```

3. Place any MP3 files you wish to use in the `music/` directory.

## Running the Application

Simply run the included shell script:

```
bash run.sh
```

The script automatically locates the required JavaFX libraries and runs the application.

## How to Use

### Compression
1. Click the "Start" button on the welcome screen.
2. Select the "Compress" tab.
3. Click the "Compress" button and select a file to compress.
4. The file will be compressed with the `.huff` extension.
5. Compression statistics and charts will be displayed.

### Decompression
1. Click the "Start" button on the welcome screen.
2. Select the "Decompress" tab.
3. Click the "Decompress" button and select a `.huff` file.
4. The file will be decompressed to its original format.
5. Decompression statistics will be displayed.

### Music Player
- The music player automatically starts playing music from the `music/` directory.
- Use the play/pause button to control playback.
- Use previous/next buttons to change songs.
- Adjust volume using the slider.
- Song position can be adjusted with the progress slider.

## Technical Details

### Huffman Coding Algorithm
The application implements the Huffman coding algorithm which generates variable-length codes for characters based on their frequency. More frequent characters get shorter codes, resulting in efficient compression.

### Custom Data Structures
- **CustomHashMap**: Implements the Map interface with separate chaining for collision resolution.
- **CustomArrayList**: Implements the List interface with dynamic resizing for efficient element management.
- **MinHeap**: Custom priority queue implementation used for building the Huffman tree.

### File Format
Compressed files use the `.huff` extension and contain:
- Header with metadata
- Frequency map for reconstructing the Huffman tree
- Compressed data with bit-level optimizations

## Project Structure

```
├── src/main/java/com/yourcompany/huffman/
│   ├── core/            # Core compression algorithm
│   ├── gui/             # UI components
│   ├── model/           # Data models
│   ├── service/         # Services for compression and music
│   └── util/            # Utility classes
├── music/               # Directory for MP3 files
├── run.sh               # Script to run the application
└── README.md            # This file
```

## Performance

The Huffman compression algorithm achieves:
- Up to 75.99% compression on repetitive data
- Efficient processing of large files
- Minimal memory footprint due to custom data structures 