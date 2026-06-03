package com.fintech.fraud.future;

/**
 * Future: NVIDIA Triton model serving integration.
 */
public interface TritonInferencePort {
    float[] infer(String modelName, float[] features);
}
