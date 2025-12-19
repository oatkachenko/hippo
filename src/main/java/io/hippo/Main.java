package io.hippo;

import module java.base;

public class Main {

    void main(String[] args) throws IOException, InterruptedException {
        Path dbDirPath = Path.of(args[0]);
        String relOID = (args[1]);

        Path relFile = dbDirPath.resolve(relOID);

        if (!relFile.toFile().exists()) {
            IO.println("Relation file not found: " + relFile);
            return;
        }

        Segment segment = new Segment(FileChannel.open(relFile, StandardOpenOption.READ));

        while (true) {
            Segment.Diff diff = segment.readChecksums();
            if (diff.containsChanges())
                System.out.println(diff);
            Thread.sleep(250);
        }
    }
}
