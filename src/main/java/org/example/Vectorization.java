package org.example;

import org.deeplearning4j.models.embeddings.loader.WordVectorSerializer;
import org.deeplearning4j.models.embeddings.wordvectors.WordVectors;
import org.deeplearning4j.models.paragraphvectors.ParagraphVectors;
import org.deeplearning4j.models.word2vec.Word2Vec;
import org.deeplearning4j.text.sentenceiterator.CollectionSentenceIterator;
import org.deeplearning4j.text.tokenization.tokenizerfactory.DefaultTokenizerFactory;
import org.nd4j.linalg.api.ndarray.INDArray;

import au.com.bytecode.opencsv.CSVReader;
import org.nd4j.linalg.ops.transforms.Transforms;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class Vectorization {
    public static void main(String[] args) throws IOException {
        String filePath = "C:\\Users\\panch\\Downloads\\untitled\\src\\main\\resources\\Data_transformation.csv";
        Map<String, String> songData = new HashMap<>();
        CSVReader csvReader = new CSVReader(new FileReader(filePath));
        String[] nextLine;
        boolean firstLine = true;

        while ((nextLine = csvReader.readNext()) != null) {
            if (firstLine) {
                firstLine = false;
                continue;
            }
            String id = nextLine[2];
            String merged = nextLine[2]; // merged column
            String processed = merged.toLowerCase().replaceAll("[^a-z0-9 ]", " ");
            songData.put(id, processed);
        }

        List<String> allSentences = new ArrayList<>(songData.values());

        // Train Word2Vec model
        ParagraphVectors vec = new ParagraphVectors.Builder()
                .minWordFrequency(1)
                .iterations(85)
                .layerSize(100)
                .windowSize(5)
                .iterate(new CollectionSentenceIterator(allSentences))
                .tokenizerFactory(new DefaultTokenizerFactory())
                .build();

        vec.fit();

        WordVectorSerializer.writeWord2VecModel(vec, new File("songsVecModel.zip"));

        String query = "prem".toLowerCase();
        List<String> tokens = Arrays.asList(query.split(" "));

        INDArray queryVec = vec.getWordVectorsMean(tokens);


        if (queryVec == null) {
            System.out.println("Query word not found in vocabulary: " + query);
            return;
        }

        // Find top-N similar songs
        int topN = 5;
        PriorityQueue<Map.Entry<String, Double>> pq = new PriorityQueue<>(
                Comparator.comparingDouble(Map.Entry::getValue)
        );

        for (Map.Entry<String, String> entry : songData.entrySet()) {
            String songId = entry.getKey();
            String sentence = entry.getValue();

            // Compute vector for the song (mean of words)
            INDArray songVec = vec.getWordVectorsMean(Arrays.asList(sentence.split(" ")));
            if (songVec == null) continue;

            // Cosine similarity
            double sim = Transforms.cosineSim(queryVec, songVec);

            pq.offer(new AbstractMap.SimpleEntry<>(songId, sim));
            if (pq.size() > topN) pq.poll();
        }

        // Print top-N similar songs
        List<Map.Entry<String, Double>> results = new ArrayList<>(pq);
        results.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

        System.out.println("Query: " + query);
        for (Map.Entry<String, Double> e : results) {
            System.out.println("Song ID: " + e.getKey() + " | Similarity: " + e.getValue());
        }
    }
}