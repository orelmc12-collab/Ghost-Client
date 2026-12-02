#version 330

// Ghost Client: glow ESP. Draws an outline, a soft aura and an optional fill around entity
// silhouettes, plus a moving sheen. Output is premultiplied alpha.
uniform sampler2D SilhouetteSampler;
uniform sampler2D HaloSampler;

layout(std140) uniform GlowEspConfig {
    vec4 Params; // x = stroke px, y = aura strength, z = fill, w = phase
    vec4 Sheen;  // rgb = sheen colour, a = sheen strength
};

in vec2 texCoord;

float sq(float x) {
    return x * x;
}
out vec4 fragColor;

void main() {
    vec2 px = 1.0 / vec2(textureSize(SilhouetteSampler, 0));
    vec4 body = texture(SilhouetteSampler, texCoord);

    vec4 edge = vec4(0.0);
    float stroke = max(Params.x, 0.5);
    for (int i = 0; i < 16; i++) {
        float a = 6.2831853 * float(i) / 16.0;
        vec2 dir = vec2(cos(a), sin(a));
        vec4 s = texture(SilhouetteSampler, texCoord + dir * stroke * px);
        vec4 h = texture(SilhouetteSampler, texCoord + dir * stroke * 0.5 * px);
        if (s.a > edge.a) edge = s;
        if (h.a > edge.a) edge = h;
    }
    float outline = edge.a * (1.0 - body.a);
    vec3 edgeColour = edge.rgb / max(edge.a, 0.0001);

    vec4 halo = texture(HaloSampler, texCoord);
    float aura = clamp(halo.a * Params.y * 1.6, 0.0, 1.0) * (1.0 - body.a) * (1.0 - outline);
    vec3 haloColour = halo.rgb / max(halo.a, 0.0001);

    float fill = body.a * Params.z;
    vec3 bodyColour = body.rgb / max(body.a, 0.0001);

    float diag = (texCoord.x + texCoord.y) * 0.5;
    float band = exp(-sq((diag - (fract(Params.w) * 1.6 - 0.3)) * 14.0));
    float shine = band * Sheen.a * max(fill, outline);

    vec3 rgb = edgeColour * outline + haloColour * aura + bodyColour * fill + Sheen.rgb * shine;
    float alpha = clamp(outline + aura + fill + shine * 0.5, 0.0, 1.0);
    fragColor = vec4(rgb, alpha);
}
