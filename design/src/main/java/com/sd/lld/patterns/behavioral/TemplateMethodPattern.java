package com.sd.lld.patterns.behavioral;

import com.sd.common.T;
import java.util.*;

/** Template Method: skeleton algorithm in base class; subclasses fill steps ("Hollywood principle"). */
public class TemplateMethodPattern {
    abstract static class DataPipeline {
        final List<String> log = new ArrayList<>();
        final void run() { read(); log.add(transform()); write(); }       // final = fixed skeleton
        abstract void read(); abstract String transform();
        void write() { log.add("write-default"); }                          // hook with default
    }
    static class CsvPipeline extends DataPipeline { void read() { log.add("read-csv"); } String transform() { return "csv->json"; } }
    static class DbPipeline extends DataPipeline {
        void read() { log.add("read-db"); } String transform() { return "rows->json"; } @Override void write() { log.add("write-s3"); }
    }
    public static void main(String[] args) {
        CsvPipeline c = new CsvPipeline(); c.run(); T.eq(List.of("read-csv", "csv->json", "write-default"), c.log, "csv");
        DbPipeline d = new DbPipeline(); d.run(); T.eq("write-s3", d.log.get(2), "overridden hook");
    }
}
