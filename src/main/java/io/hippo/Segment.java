package io.hippo;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;

class Segment {
    // Default size of a block in the Heap segment file.
    public final static int BLOCK_SIZE = 8192;
    // In the Heap segment file, the checksums are stored at the bytes [8..9] of each block.
    public static final int CHECKSUM_OFFSET = 8;
    // File channel to read from the Heap segment file
    private final FileChannel fc;
    // Array of checksum bytes, for each block allocated 2 bytes.
    // So the array size is numberOfBlocks * 2.
    private byte[] checksumBytes = new byte[0];

    // File channel should stay open until the JVM exits.
    public Segment(FileChannel fc) {
        this.fc = fc;
    }

    /**
     * Reads checksums from the segment file and returns statistics about changes.
     */
    public SegmentStatistics readChecksums() {
        try {
            int sizeBlocks = getSizeBlocks();
            int added = 0, removed = 0;
            int fileSizeBlocks = Math.toIntExact(fc.size() / BLOCK_SIZE);
            if (fileSizeBlocks != sizeBlocks) {
                added = Math.max(0, fileSizeBlocks - sizeBlocks);
                removed = Math.max(0, sizeBlocks - fileSizeBlocks);
                checksumBytes = resize(checksumBytes, fileSizeBlocks * 2);
            }
            SegmentStatistics segmentStatistics = new SegmentStatistics(fileSizeBlocks, added, removed);
            read(segmentStatistics);
            return segmentStatistics;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void read(SegmentStatistics segmentStatistics) throws IOException {
        ByteBuffer nextValBuffer = ByteBuffer.allocate(2);
        int sizeBlocks = getSizeBlocks();
        for (int i = 0; i < sizeBlocks; i++) {
            readChecksum(fc, nextValBuffer, i);
            byte b1 = nextValBuffer.get(0);
            byte b2 = nextValBuffer.get(1);
            nextValBuffer.rewind();
            IO.println(i + ": " + b1 + ", " + b2);
            if (b1 != checksumBytes[i] && b2 != checksumBytes[i + 1]) {
                checksumBytes[i] = b1;
                checksumBytes[i + 1] = b2;
                segmentStatistics.setModified(i);
            }
        }
    }

    private int getSizeBlocks() {
        return checksumBytes.length / 2;
    }

    private static void readChecksum(FileChannel fc, ByteBuffer target, int blk) throws IOException {
        fc.read(target, (long) blk * BLOCK_SIZE + CHECKSUM_OFFSET);
    }

    private static byte[] resize(byte[] arr, int newSize) {
        byte[] resized = new byte[newSize];
        int minSize = Math.min(arr.length, newSize);
        System.arraycopy(arr, 0, resized, 0, minSize);
        return resized;
    }
}
