# Embedded Cipher Word Extractor (CSCI 1112 HW02)

A Java program for GWU's CSCI 1112 course that decodes messages hidden inside a cipher character stream. Given a dictionary of valid words, it finds every dictionary word embedded in the cipher, extracts them in the order they're found (left to right), and repeats the scan on what's left, since removing a word can cause new words to become contiguous.

## What I wrote

All of the logic in EmbeddedSet.java is my implementation.

append(word, words) grows a String array by one and adds a new word to the end. Arrays are fixed-size in Java, so this builds and returns a brand new array rather than mutating the original.

wordInCipher(word, cipher) is a substring search: it slides a window across the cipher and returns the starting index of the first match, or -1 if the word isn't present anywhere.

extractWords(cipher, dictionary) is the main algorithm. On each pass it checks every dictionary word against the current cipher and picks whichever match starts earliest, so the leftmost match always wins. It extracts that word, removes those characters from the cipher, and rescans the shortened cipher from scratch, repeating until no dictionary word can be found anywhere in what's left. It always returns a non-null array, even for bad input.

Verified against the course's 13-case unit test suite, covering append, wordInCipher, and extractWords edge cases including null inputs, empty lists, and multi-layer embedding.

## Provided scaffolding (not my code)

DeCipher.java is a demo driver that reads a cipher string from the console and prints the words found in it. WordTool.java loads and cleans the dictionary from the words file. Utilities.java is a small string-cleaning helper. UnitTests.java is the course's test harness for validating EmbeddedSet. words is the dictionary file used by WordTool.

## Running it

Compile everything with javac *.java, then run java DeCipher to interactively decode a cipher you type in, or java UnitTests to run the test suite.
