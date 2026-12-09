"""
Topic: RAG step 1 — INDEXING: split a real document into retrievable chunks
Cert notes section: Streaming, Context Management & RAG
Run: ../venv/bin/python _1_chunking.py   (free — no API call)
"""

from _common import load_chunks, NOTES_PATH

chunks = load_chunks()
print(f"=== Chunking {NOTES_PATH.name} ===")
print(f"{len(chunks)} chunks\n")
for c in chunks:
    preview = c["text"].replace("\n", " ")[:70]
    print(f"{len(c['text']):5d} chars  [{c['id']}]  {preview}...")
