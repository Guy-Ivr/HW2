package il.ac.tau.cs.software1.bigram;

import java.io.IOException;
import java.util.Arrays;
import java.nio.file.Files;
import java.nio.file.Path;

/*
 * A small tester you can run locally (it is NOT graded, and it is NOT what GitHub Actions runs).
 * It prints an error code for every check that fails, and "done!" at the end.
 * Run it from the root of the repository, so that the relative paths below are found.
 * Feel free to add checks of your own.
 */
public class BigramModelTester {
    public static final String ALL_YOU_NEED_FILENAME = "resources/bigram/all_you_need.txt";
    public static final String ALL_YOU_NEED_MODEL_DIR = "resources/bigram/all_you_need_model";

    // Whole books (all of them are in the public domain). Add your own!
    // Moby Dick is the only one with more than MAX_VOCABULARY_SIZE different words;
    // its model needs about 1 GB of memory, so remove it from the list if you get an OutOfMemoryError.
    public static final String[] BOOKS = {
        "resources/bigram/emma.txt",
        "resources/bigram/alice.txt",
        "resources/bigram/sense_and_sensibility.txt",
        "resources/bigram/the_man_who_was_thursday.txt",
        "resources/bigram/moby_dick.txt",
    };
    public static final String[] WORDS_TO_TRY = {"good", "he", "said", "man", "day"};

    public static void main(String[] args) throws IOException {
        BigramModel sG = new BigramModel();
        String[] voc = sG.buildVocabularyIndex(ALL_YOU_NEED_FILENAME);
        if (voc.length != 5) {
            System.out.println("Error 1.1");
        }
        if (!Arrays.equals(voc, new String[]{"love", "all", "you", "need", "is"})) {
            System.out.println("Error 1.2");
        }

        int[][] counts = sG.buildCountsArray(ALL_YOU_NEED_FILENAME, voc);
        if (counts[0][0] != 3) { // count of "love love"
            System.out.println("Error 2.1");
        }
        if (counts[1][2] != 3) { // count of "all you"
            System.out.println("Error 2.2");
        }

        sG.initModel(ALL_YOU_NEED_FILENAME);
        sG.saveModel(ALL_YOU_NEED_MODEL_DIR);
        String expectedVoc = String.join(System.lineSeparator(),
        "5 words",
        "0,love",
        "1,all",
        "2,you",
        "3,need",
        "4,is") + System.lineSeparator();

String expectedCounts = String.join(System.lineSeparator(),
        "0,0:3",
        "0,1:1",
        "0,4:1",
        "1,2:3",
        "2,3:3",
        "3,4:2",
        "4,0:2",
        "4,1:1") + System.lineSeparator();

String actualVoc = Files.readString(
        Path.of(ALL_YOU_NEED_MODEL_DIR + ".voc"));

String actualCounts = Files.readString(
        Path.of(ALL_YOU_NEED_MODEL_DIR + ".counts"));

if (!expectedVoc.equals(actualVoc)) {
    System.out.println("Error 3.1 - Vocabulary file");
} else {
    System.out.println("Test 3.1 passed");
}

if (!expectedCounts.equals(actualCounts)) {
    System.out.println("Error 3.2 - Counts file");
} else {
    System.out.println("Test 3.2 passed");
}
        sG.loadModel(ALL_YOU_NEED_MODEL_DIR);

        if (!Arrays.equals(sG.mVocabulary, new String[]{"love", "all", "you", "need", "is"})) {
            System.out.println("Error 4.1");
        }
        if (sG.mBigramCounts[0][0] != 3) { // count of "love love"
            System.out.println("Error 4.2");
        }
        if (sG.mBigramCounts[1][2] != 3) { // count of "all you"
            System.out.println("Error 4.3");
        }

        // Question 4 - additional tests
BigramModel loadedModel = new BigramModel();
loadedModel.loadModel(ALL_YOU_NEED_MODEL_DIR);

// Check the entire vocabulary
if (!Arrays.equals(loadedModel.mVocabulary, voc)) {
    System.out.println("Error 4.4 - Vocabulary mismatch");
} else {
    System.out.println("Test 4.4 passed");
}

// Check the entire counts array
if (!Arrays.deepEquals(loadedModel.mBigramCounts, counts)) {
    System.out.println("Error 4.5 - Counts mismatch");
} else {
    System.out.println("Test 4.5 passed");
}

// Save references to the existing arrays
String[] oldVocabulary = loadedModel.mVocabulary;
int[][] oldCounts = loadedModel.mBigramCounts;

// Load the model again
loadedModel.loadModel(ALL_YOU_NEED_MODEL_DIR);

// Verify that new arrays were created
if (oldVocabulary == loadedModel.mVocabulary ||
        oldCounts == loadedModel.mBigramCounts) {
    System.out.println("Error 4.6 - Arrays were not replaced");
} else {
    System.out.println("Test 4.6 passed");
}

Path tempDir = Files.createTempDirectory("bigram_test");
String tempPath = tempDir.resolve("model").toString();

Files.writeString(Path.of(tempPath + ".voc"),
        "3 words\n" +
        "0,hello,\n" +
        "1,hello,world\n" +
        "2,world\n");

Files.writeString(Path.of(tempPath + ".counts"),
        "0,1:2\n" +
        "1,2:1\n");

BigramModel commaModel = new BigramModel();
commaModel.loadModel(tempPath);

if (!Arrays.equals(commaModel.mVocabulary,
        new String[]{"hello,", "hello,world", "world"})) {
    System.out.println("Error 4.7 - Words containing commas");
} else {
    System.out.println("Test 4.7 passed");
}

// Delete temporary files
Files.delete(Path.of(tempPath + ".voc"));
Files.delete(Path.of(tempPath + ".counts"));
Files.delete(tempDir);

        if (!sG.isLegalSentence("love is all")) {
            System.out.println("Error 5.1");
        }
        if (sG.isLegalSentence("love is is")) {
            System.out.println("Error 5.2");
        }
        if (sG.isLegalSentence("love the beatles")) {
            System.out.println("Error 5.3");
        }

        if (!sG.isLegalSentence("")) {
    System.out.println("Error 5.4");
}
if (!sG.isLegalSentence("love")) {
    System.out.println("Error 5.5");
}
if (sG.isLegalSentence("beatles")) {
    System.out.println("Error 5.6");
}
if (!sG.isLegalSentence("love all you")) {
    System.out.println("Error 5.7");
}
if (sG.isLegalSentence("love love beatles")) {
    System.out.println("Error 5.8");
}
        // The methods below are already implemented, but they rely on your model
        if (sG.getWordIndex("love") != 0) {
            System.out.println("Error 6.1");
        }
        if (sG.getBigramCount("is", "love") != 2) {
            System.out.println("Error 6.2");
        }
        if (sG.getBigramCount("strawberry", "fields") != 0) {
            System.out.println("Error 6.3");
        }
        if (!"love".equals(sG.getMostFrequentProceeding("is"))) {
            System.out.println("Error 6.4");
        }

        // Whole books: this may take a while.
        // For example, in Emma the closest word to "good" should be "great".
        for (String book : BOOKS) {
            sG.initModel(book);
            System.out.println(book + ": " + sG.mVocabulary.length + " words in the vocabulary");
            for (String word : WORDS_TO_TRY) {
                if (sG.getWordIndex(word) != BigramModel.ELEMENT_NOT_FOUND) {
                    System.out.println("    closest word to '" + word + "': " + sG.getClosestWord(word));
                }
            }
        }

        System.out.println("done!");
    }
}
