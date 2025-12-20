package io.hippo;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class SegmentTest {

    @Test
    void readsEmptyFile() throws IOException {
        FileChannel fc = sut(0);
        Segment segment = new Segment(fc);
        SegmentStatistics statistics = segment.readChecksums();
        assertFalse(statistics.containsChanges());
    }

    @Test
    void readsFileWithAllEmptyBlocks() throws IOException {
        FileChannel fc = sut(10);
        Segment segment = new Segment(fc);
        SegmentStatistics statistics = segment.readChecksums();
        assertEquals(10, statistics.added);
        assertEquals(0, statistics.modified);
        assertEquals(0, statistics.removed);
    }

    @Test
    void canDetectChanges() throws IOException {
        FileChannel fc = sut(10);
        Segment segment = new Segment(fc);

        SegmentStatistics statistics = segment.readChecksums();
        assertEquals(10, statistics.added);

        setBlockChecksum(fc, 0, new byte[]{1, 1});
        statistics = segment.readChecksums();
        assertEquals(1, statistics.modified);
    }

    private static FileChannel sut(int blocks) throws IOException {
        Path tempFile = Files.createTempFile("hippo", ".test");
        tempFile.toFile().deleteOnExit();
        FileChannel fileChannel = FileChannel.open(tempFile,
                StandardOpenOption.READ,
                StandardOpenOption.WRITE,
                StandardOpenOption.TRUNCATE_EXISTING
        );
        for (int i = 0; i < blocks; i++)
            appendEmptyBlock(fileChannel);
        return fileChannel;
    }

    private static void appendEmptyBlock(FileChannel segmentFile) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(Segment.BLOCK_SIZE);
        int written = segmentFile.write(buffer);
        assertEquals(Segment.BLOCK_SIZE, written);
    }

    private static void setBlockChecksum(FileChannel fc, int blockIndex, byte[] checksum) throws IOException {
        int written = fc.write(ByteBuffer.wrap(checksum),
                (long) blockIndex * Segment.BLOCK_SIZE + Segment.CHECKSUM_OFFSET);
        assertEquals(checksum.length, written);
    }
}