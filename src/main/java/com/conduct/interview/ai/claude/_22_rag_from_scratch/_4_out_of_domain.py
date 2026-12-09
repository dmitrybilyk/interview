"""
Topic: RAG step 4 — when retrieval finds nothing: score threshold + "I don't know"
Cert notes section: Streaming, Context Management & RAG
Run: ../venv/bin/python _4_out_of_domain.py

Two guards, cheapest first:
  1. Retrieval threshold — if the best BM25 score is tiny, don't even call the API.
  2. Prompt rule — if weak chunks slip through, the system prompt makes Claude say
     "My notes don't cover this." instead of answering from training data.
"""

from _common import load_chunks, BM25, generate, print_answer

MIN_SCORE = 1.0   # tune by looking at _2_retrieval.py output for good vs bad queries

index = BM25(load_chunks())

for query in [
    "What is the capital of France?",                 # blocked by guard 1 (free)
    "How do I configure Kubernetes autoscaling for an agent?",  # may pass guard 1 → guard 2
]:
    results = index.search(query, top_k=3)
    best = results[0][0]
    print(f"\nQ: {query}\n   best score = {best:.2f}")
    if best < MIN_SCORE:
        print("   → below threshold, skipped API call: \"My notes don't cover this.\"")
        continue
    print_answer(generate(query, [c for _, c in results]))
