#version 330

// Ghost Client: draws the captured first-person hand back onto the screen with a coloured
// aura around it, a rim light on its edges and a moving sheen. Output is premultiplied alpha.
uniform sampler2D CaptureSampler;
uniform sampler2D HaloSampler;

layout(std140) uniform HandAuraConfig {
    vec4 Tint;   // rgb = aura colour, a = aura strength
    vec4 Sheen;  // rgb = sheen colour, a = sheen strength
    vec4 Params; // x = rim strength, y = rim px, z = phase
};

in vec2 texCoord;

float sq(float x) {
    return x * x;
}
out vec4 fragColor;

void main() {
    vec2 px = 1.0 / vec2(textureSize(CaptureSampler, 0));
    vec4 hand = texture(CaptureSampler, texCoord);

    float inside = 1.0;
    float rimPx = max(Params.y, 0.5);
    for (int i = 0; i < 12; i++) {
        float a = 6.2831853 * float(i) / 12.0;
        inside = min(inside, texture(CaptureSampler, texCoord + vec2(cos(a), sin(a)) * rimPx * px).a);
    }
    float rim = hand.a * (1.0 - inside) * Params.x;

    vec4 halo = texture(HaloSampler, texCoord);
    float aura = clamp(halo.a * Tint.a * 1.5, 0.0, 1.0) * (1.0 - hand.a);

    float diag = (texCoord.x - texCoord.y) * 0.5 + 0.5;
    float band = exp(-sq((diag - (fract(Params.z) * 1.6 - 0.3)) * 10.0));
    float shine = band * Sheen.a * hand.a;

    vec3 rgb = hand.rgb + Tint.rgb * rim + Sheen.rgb * shine + Tint.rgb * aura;
    float alpha = clamp(hand.a + aura, 0.0, 1.0);
    fragColor = vec4(rgb, alpha);
}
