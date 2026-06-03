package com.fintech.fraud.future;

import java.util.List;

/**
 * Future: Milvus vector store (replaces ChromaDB in production).
 */
public interface MilvusVectorStorePort {
    List<SimilarCase> search(float[] embedding, int topK);

    record SimilarCase(String caseId, double similarity, String label) {}
}
