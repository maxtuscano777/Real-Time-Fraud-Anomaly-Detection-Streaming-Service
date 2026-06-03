"""Future: NVIDIA Triton inference client."""


class TritonClient:
    def infer(self, model_name: str, features: list[float]) -> float:
        raise NotImplementedError("Triton integration is not implemented in MVP")
