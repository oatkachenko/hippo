package io.hippo;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class SegmentStatisticsTest {

    @Test
    void emptyStatisticDoesNotContainChanges() {
        SegmentStatistics statistics = new SegmentStatistics(0, 0, 0);
        assertFalse(statistics.containsChanges());
    }

    @Test
    void emptyStatisticContainsZeroModifiedBlocks() {
        SegmentStatistics statistics = new SegmentStatistics(0, 0, 0);
        Assertions.assertEquals(0, statistics.modified);
        Assertions.assertArrayEquals(new byte[0], statistics.modifiedFlags);
    }

    @Test
    void changingOneBlockIncrementsModifiedBlocksCount() {
        SegmentStatistics statistics = new SegmentStatistics(10, 0, 0);
        statistics.setModified(0);
        statistics.setModified(1);
        Assertions.assertEquals(2, statistics.modified);
    }

    @Test
    void settingModifiedTwiceDoesNotIncrementModifiedBlocksCount() {
        SegmentStatistics statistics = new SegmentStatistics(10, 0, 0);
        statistics.setModified(0);
        statistics.setModified(0);
        Assertions.assertEquals(1, statistics.modified);
    }
}