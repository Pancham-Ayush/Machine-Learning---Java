package org.example;
import org.datavec.api.records.reader.impl.csv.CSVRecordReader;
import org.datavec.api.split.FileSplit;

import java.io.File;
import java.io.IOException;

public class Csv_1 {
    public static void main(String[] args) throws IOException, InterruptedException {
        int skipline=1;
        char delimiter=',';
        CSVRecordReader reader = new CSVRecordReader(skipline,delimiter);
        reader.initialize(new FileSplit(new File("C:\\Users\\panch\\Downloads\\untitled\\src\\main\\resources\\All_Time_Hindi_Songs.csv")));
        while (reader.hasNext()) {
            System.out.println(reader.next().get(1 ));
        }
        reader.close();
    }
}
