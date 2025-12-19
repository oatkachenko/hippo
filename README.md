# Hippo

**Hippo** is a PostgreSQL heap I/O visualizer.

It observes PostgreSQL heap relation files on disk and streams **page flush events** in real time, allowing you to see how background writer and checkpoints gradually write dirty pages to storage.

Hippo focuses on **on-disk behavior only**. It does not inspect PostgreSQL memory or WAL.

---

## What Hippo Shows

- Creation of new heap pages (relation growth)
- Pages being flushed to disk
- Checkpoint writeback waves
- Smooth background writer activity

TBD:
 - Each heap page is represented as a visual block in the UI.

---