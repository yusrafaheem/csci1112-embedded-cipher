/*--------------------------------------------------------------------------
GWU CSCI 1112 Spring 2025
author: Yusra Faheem

This class encapsulates the logic needed to support deciphering messages
layered in a cipher
--------------------------------------------------------------------------*/
class EmbeddedSet {

    /// appends (add to the end) a word to a set of words.
    /// @param word the word to append to the list of words
    /// @param words the list of words to be appended to
    /// @return a reference to the newly appended list of words if
    ///         successful; otherwise, returns null on failure
    public static String[] append(char[] word, String[] words) {
        // Fail gracefully if either argument is missing
        if (word == null || words == null) {
            return null;
        }

        // Arrays are fixed size in Java, so build a new array one longer
        // than the original and copy the existing words into it
        String[] result = new String[words.length + 1];
        for (int i = 0; i < words.length; i++) {
            result[i] = words[i];
        }
        result[words.length] = new String(word);

        return result;
    }

    /// Scans cipher for a matching word.  If the word is found, returns
    /// the position of the beginning of the word in cipher; otherwise,
    /// returns -1
    /// @param word a character array containing the sequence to search for
    /// @param cipher a character array containing the sequence to search in
    /// @return the posiiton of the word in the cipher if it exists;
    ///         otherwise, returns -1 to indicate failure
    public static int wordInCipher(char[] word, char[] cipher) {
        if (word == null || cipher == null) {
            return -1;
        }

        int wordLen = word.length;
        int cipherLen = cipher.length;

        // An empty word trivially matches at the start
        if (wordLen == 0) {
            return 0;
        }

        // Slide a window of length wordLen across cipher looking for a
        // position where every character lines up
        for (int start = 0; start <= cipherLen - wordLen; start++) {
            boolean match = true;
            for (int j = 0; j < wordLen; j++) {
                if (cipher[start + j] != word[j]) {
                    match = false;
                    break;
                }
            }
            if (match) {
                return start;
            }
        }

        return -1;
    }

    /// extracts the set of words in the order in which they are found from
    /// the cipher given a dictionary of words.  Scanning is always
    /// performed left to right.  The cipher is reprocessed after an
    /// extraction for additional words that may form.
    /// @param cipher the stream of characters in which to search
    /// @param dictionary the set of words to search for in the cipher
    /// @return the set of words in the order in which they are found in the
    ///         cipher.  The set must exist, but it may be empty.  Never
    ///         returns null.
    public static String[] extractWords( char[] cipher, String[] dictionary ) {
        String[] results = new String[0];

        // The result set always exists, even on bad input
        if (cipher == null || dictionary == null) {
            return results;
        }

        // Work on a mutable copy so we don't disturb the caller's array
        char[] working = new char[cipher.length];
        for (int i = 0; i < cipher.length; i++) {
            working[i] = cipher[i];
        }

        // Repeatedly scan left to right: find the dictionary word whose
        // match starts earliest in the current working cipher, extract it,
        // then re-scan the shortened cipher in case removing that word
        // caused new words to become contiguous
        while (true) {
            int bestPos = -1;
            int bestIndex = -1;

            for (int i = 0; i < dictionary.length; i++) {
                if (dictionary[i] == null) {
                    continue;
                }
                int pos = wordInCipher(dictionary[i].toCharArray(), working);
                if (pos != -1 && (bestPos == -1 || pos < bestPos)) {
                    bestPos = pos;
                    bestIndex = i;
                }
            }

            // No dictionary word found anywhere in what's left - done
            if (bestPos == -1) {
                break;
            }

            results = append(dictionary[bestIndex].toCharArray(), results);

            // Remove the matched word's characters from the working cipher
            int wordLen = dictionary[bestIndex].length();
            char[] shortened = new char[working.length - wordLen];
            int k = 0;
            for (int i = 0; i < bestPos; i++) {
                shortened[k++] = working[i];
            }
            for (int i = bestPos + wordLen; i < working.length; i++) {
                shortened[k++] = working[i];
            }
            working = shortened;
        }

        return results;
    }

}
