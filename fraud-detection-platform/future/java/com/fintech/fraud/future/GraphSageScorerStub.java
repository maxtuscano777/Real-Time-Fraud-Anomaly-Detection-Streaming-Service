package com.fintech.fraud.future;

/**
 * Future: GraphSAGE fraud ring detection.
 */
public class GraphSageScorerStub implements TritonInferencePort {

    @Override
    public float[] infer(String modelName, float[] features) {
        throw new UnsupportedOperationException("GraphSAGE not implemented in MVP");
    }
}
