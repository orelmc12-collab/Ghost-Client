#version 330

// Ghost Client: vibrance, contrast, exposure, warmth and vignette on the finished frame.
uniform sampler2D InSampler;

layout(std140) uniform ColorGradingConfig {
    vec4 Grade;   // x = vibrance (0..1), y = contrast (1 = none), z = exposure (1 = none), w = warmth (-1..1)
    vec4 Extra;   // x = vignette (0..1)
};

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec3 c = texture(InSampler, texCoord).rgb;
    c *= Grade.z;
    c = (c - 0.5) * Grade.y + 0.5;
    c.r *= 1.0 + Grade.w * 0.12;
    c.g *= 1.0 + Grade.w * 0.03;
    c.b *= 1.0 - Grade.w * 0.12;
    float luma = dot(c, vec3(0.2126, 0.7152, 0.0722));
    float maxc = max(c.r, max(c.g, c.b));
    float minc = min(c.r, min(c.g, c.b));
    float sat = maxc - minc;
    c = mix(vec3(luma), c, 1.0 + Grade.x * (1.0 - sat));
    vec2 d = texCoord - 0.5;
    float v = (1.0 - smoothstep(0.25, 0.8, length(d * vec2(1.0, 0.85))));
    c *= mix(1.0, v, Extra.x);
    fragColor = vec4(clamp(c, 0.0, 1.0), 1.0);
}
