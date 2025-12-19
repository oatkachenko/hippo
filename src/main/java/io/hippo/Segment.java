package io.hippo;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.time.Instant;
import java.util.StringJoiner;

public class Segment {
    public final static int BLOCK_SIZE = 8192;
    public static final int CHECKSUM_OFFSET = 8;

    private final FileChannel fc;
    byte[] checksumBytes = new byte[0];

    public Segment(FileChannel fc) {
        this.fc = fc;
    }

    public Diff readChecksums() {
        try {
            int sizeBlocks = checksumBytes.length / 2;
            int added = 0, removed = 0;
            int fileSizeBlocks = Math.toIntExact(fc.size() / BLOCK_SIZE);
            if (fileSizeBlocks != sizeBlocks) {
                added = Math.max(0, fileSizeBlocks - sizeBlocks);
                removed = Math.max(0, sizeBlocks - fileSizeBlocks);
                checksumBytes = resize(checksumBytes, fileSizeBlocks * 2);
            }
            Diff diff = new Diff(fileSizeBlocks, added, removed);
            read(diff);
            return diff;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void read(Diff diff) throws IOException {
        ByteBuffer nextVal = ByteBuffer.allocate(2);
        int sizeBlocks = checksumBytes.length / 2;
        for (int i = 0; i < sizeBlocks; i++) {
            readChecksum(fc, nextVal, i);
            byte b1 = nextVal.get(0);
            byte b2 = nextVal.get(1);
            if (b1 != checksumBytes[i] && b2 != checksumBytes[i + 1]) {
                checksumBytes[i] = b1;
                checksumBytes[i + 1] = b2;
                diff.setModified(i);
            }
        }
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

    public static class Diff {
        byte[] data;
        int added, modified, removed;

        public Diff(int sizeBlocks, int added, int removed) {
            data = new byte[sizeBlocks];
            this.added = added;
            this.removed = removed;
        }

        public boolean containsChanges() {
            return added > 0 || removed > 0 || modified > 0;
        }

        public byte[] toBinaryEvent() {
            // 0,4 - added
            // 4,8 - removed
            // 8,12 - modified
            // 12... - modified block indexes (int32)
            ByteBuffer event = ByteBuffer.allocate(12 + modified * 4).order(java.nio.ByteOrder.LITTLE_ENDIAN);
            event.putInt(0, added);
            event.putInt(4, removed);
            event.putInt(8, modified);
            for (int i = 0, j = 0; i < data.length && j < modified; i++)
                if (data[i] == 1)
                    event.putInt(12 + j++ * 4, i);
            return event.array();
        }

        void setModified(int blockIdx) {
            modified++;
            data[blockIdx] = (byte) 1;
        }

        @Override
        public String toString() {
            StringJoiner sj = new StringJoiner("\n");
            sj.add(Instant.now().toString());
            for (int i = 0; i < data.length; i++)
                if (data[i] == 1)
                    sj.add("Block " + i + ": changed");
            if (added > 0)
                sj.add("Block(s) added: [" + (data.length - added) + " - " + (data.length - 1) + "]");
            if (removed > 0)
                sj.add("Block(s) removed: [" + (data.length) + " - " + (data.length - 1 + removed) + "]");
            sj.add("----------------------------");
            return sj.toString();
        }
    }
}
