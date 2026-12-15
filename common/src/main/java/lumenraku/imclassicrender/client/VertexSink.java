package lumenraku.imclassicrender.client;

/** Receives one particle-quad vertex: camera-relative position, colour, alpha and atlas UV. */
@FunctionalInterface
public interface VertexSink {
    void vertex(float x, float y, float z, float r, float g, float b, float a, float u, float v);
}
