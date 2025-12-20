package io.hippo;

import java.nio.ByteBuffer;
import java.time.Instant;
import java.util.StringJoiner;

class SegmentStatistics {
    byte[] modifiedFlags;
    int added, modified, removed;

    public SegmentStatistics(int segmentSizeBlocks, int added, int removed) {
        modifiedFlags = new byte[segmentSizeBlocks];
        this.added = added;
        this.removed = removed;
    }

    public boolean containsChanges() {
        return added > 0 || removed > 0 || modified > 0;
    }

    public ByteBuffer toBinaryEvent() {
        // 0,4 - total blocks
        // 4,8 - added
        // 8,12 - removed
        // 12,16 - modified
        // 16... - modified block indexes (int32)
        ByteBuffer event = ByteBuffer.allocate(16 + modified * 4).order(java.nio.ByteOrder.LITTLE_ENDIAN);
        event.putInt(0, modifiedFlags.length);
        event.putInt(4, added);
        event.putInt(8, removed);
        event.putInt(12, modified);
        for (int i = 0, j = 0; i < modifiedFlags.length && j < modified; i++)
            if (modifiedFlags[i] == 1)
                event.putInt(16 + j++ * 4, i);
        return event;
    }

    public void setModified(int blockIdx) {
        if (modifiedFlags[blockIdx] == 1) return;
        modifiedFlags[blockIdx] = (byte) 1;
        modified++;
    }

    @Override
    public String toString() {
        StringJoiner sj = new StringJoiner("\n");
        sj.add(Instant.now().toString());
        for (int i = 0; i < modifiedFlags.length; i++)
            if (modifiedFlags[i] == 1)
                sj.add("Block " + i + ": changed");
        if (added > 0)
            sj.add("Block(s) added: [" + (modifiedFlags.length - added) + " - " + (modifiedFlags.length - 1) + "]");
        if (removed > 0)
            sj.add("Block(s) removed: [" + (modifiedFlags.length) + " - " + (modifiedFlags.length - 1 + removed) + "]");
        sj.add("----------------------------");
        return sj.toString();
    }
}