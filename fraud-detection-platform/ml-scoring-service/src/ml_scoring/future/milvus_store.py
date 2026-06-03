"""Future: Milvus vector store implementation."""


class MilvusVectorStore:
    def search(self, embedding: list[float], top_k: int = 3) -> list[dict]:
        raise NotImplementedError("Milvus integration is not implemented in MVP")
