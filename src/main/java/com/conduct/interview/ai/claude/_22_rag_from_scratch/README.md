# _22_rag_from_scratch — RAG over my own study notes

**RAG = Retrieval-Augmented Generation.** Claude only knows what it was trained on,
plus whatever is in the prompt. RAG means: *search your own data first, then paste the
relevant pieces into the prompt*, so Claude answers from **your** facts and not from memory.

    question ──► RETRIEVE (search index) ──► top-k chunks ──► AUGMENT prompt ──► GENERATE answer + citations
                       ▲
    documents ──► CHUNK ──► INDEX   (done once, offline)

`_4_rag` used 6 hand-written docs and Jaccard similarity. This one is the realistic version:
a real file (`../claude-certification-notes.md`), real chunking, BM25 ranking, citations,
and guards for questions the notes don't cover.

| Script | Step | API cost |
|---|---|---|
| `_1_chunking.py` | Split notes by markdown heading (long sections split on paragraphs) | free |
| `_2_retrieval.py` | BM25 ranking: which chunks match the question | free |
| `_3_rag_with_citations.py` | Chunks → `document` blocks with `citations: enabled` → answer where each claim points to its source sentence | ~1.7k tokens |
| `_4_out_of_domain.py` | Guard 1: score threshold (skip the call). Guard 2: prompt rule "My notes don't cover this." | ~3k tokens |

## What the runs showed

- "prompt injection from retrieved documents" ranked **Tracing** first, not **Security**.
  BM25 only matches words: the Security section says "security control", not "injection".
  That vocabulary gap is the main reason production RAG uses **embeddings** (meaning-based search).
- An out-of-domain question scored `0.00`, so the threshold blocked it without an API call.
- A Kubernetes question got past the threshold (score 1.26 from words like "agent"), and the
  prompt rule caught it: the answer was "My notes don't cover this." (11 output tokens).
