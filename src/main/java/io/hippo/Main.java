package io.hippo;

import module java.base;

public class Main {
    private final static int DEFAULT_DELAY_MILLI = 250;

    void main(String[] args) throws IOException, InterruptedException {
        // AbsolutePath to the database directory; e.g., /var/lib/postgresql/pgdata/base/5
        Path dbDirPath = Path.of(args[0]);
        // Relation OID; e.g., 16385
        String relOID = (args[1]);

        Path relFile = dbDirPath.resolve(relOID);

        if (!relFile.toFile().exists()) {
            System.err.println("Relation file not found: " + relFile);
            return;
        }

        Segment segment = new Segment(FileChannel.open(relFile, StandardOpenOption.READ));

        while (true) {
            SegmentStatistics statistics = segment.readChecksums();
            if (statistics.containsChanges())
                IO.println(statistics);
            Thread.sleep(DEFAULT_DELAY_MILLI);
        }
    }
}
