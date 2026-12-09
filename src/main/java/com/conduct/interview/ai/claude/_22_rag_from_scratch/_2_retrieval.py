"""
Topic: RAG step 2 — RETRIEVAL: rank chunks by BM25 relevance to the question
Cert notes section: Streaming, Context Management & RAG
Run: ../venv/bin/python _2_retrieval.py   (free — no API call)
"""

from _common import load_chunks, BM25

index = BM25(load_chunks())

queries = [
    "How should I handle prompt injection from retrieved documents?",
    "What is the difference between thinking and effort?",
    "How do I package a workflow as a plugin?",
    "What is the capital of France?",              # out of domain → look at the scores
]

for q in queries:
    print(f"\nQ: {q}")
    for score, chunk in index.search(q, top_k=3):
        print(f"   {score:6.2f}  [{chunk['id']}]")
