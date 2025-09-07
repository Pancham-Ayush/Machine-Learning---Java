package org.example;

import au.com.bytecode.opencsv.CSVReader;
import edu.stanford.nlp.ling.CoreLabel;
import edu.stanford.nlp.pipeline.CoreDocument;
import edu.stanford.nlp.pipeline.StanfordCoreNLP;
import org.datavec.api.records.reader.impl.csv.CSVRecordReader;
import org.datavec.api.split.FileSplit;
import org.datavec.api.writable.Writable;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

public class Csv2 {
    public static void main(String[] args) throws IOException, InterruptedException {
        Properties prop = new Properties();
        prop.setProperty("annotators", "tokenize,ssplit,pos,lemma");
        StanfordCoreNLP pipeline = new StanfordCoreNLP(prop);
        BufferedWriter bw = new BufferedWriter(new FileWriter("C:\\Users\\panch\\Downloads\\untitled\\src\\main\\resources\\Data_transformation.csv"));
        CSVRecordReader rr = new CSVRecordReader(1, ',');
        rr.initialize(new FileSplit(new File("C:\\Users\\panch\\Downloads\\untitled\\src\\main\\resources\\All_Time_Hindi_Songs.csv")));
        bw.write("id,Track_name,Merged_Columns\n");
        int i=1;
        while(rr.hasNext()){
            List<Writable> row = rr.next();
            String trackName = row.get(2).toString();
            String merged = row.get(1).toString() + " " + row.get(2).toString() + " " + row.get(3).toString() + " " + row.get(4).toString() + " " + row.get(5).toString();
            String mergedLemmatized = lemmatize(merged, pipeline);
            bw.write(i++ +","+ trackName + "," + mergedLemmatized + "\n");
        }

    }
    public static String lemmatize(String str,StanfordCoreNLP pipeline) {
        CoreDocument doc= new CoreDocument(str.toLowerCase().replace(","," "));
        pipeline.annotate(doc);
        ArrayList<String> tokens = new ArrayList<>();
        for (CoreLabel token : doc.tokens()) {
            tokens.add(token.lemma());
        }
        return String.join(" ", tokens);
    }
}
