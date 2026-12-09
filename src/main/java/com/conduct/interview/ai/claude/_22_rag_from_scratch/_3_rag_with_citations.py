"""
Topic: RAG step 3 — GENERATION: retrieved chunks → document blocks → cited answer
Cert notes section: Streaming, Context Management & RAG
Run: ../venv/bin/python _3_rag_with_citations.py
"""

from _common import load_chunks, BM25, generate, print_answer

index = BM25(load_chunks())
query = "What is the difference between thinking and effort?"

hits = [chunk for _, chunk in index.search(query, top_k=3)]
print(f"Q: {query}")
print(f"Retrieved: {[h['id'] for h in hits]}\n")

print_answer(generate(query, hits))
