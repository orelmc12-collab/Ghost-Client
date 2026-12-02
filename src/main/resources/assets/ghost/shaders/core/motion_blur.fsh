#version 330

// Ghost Client: lays the previous frame over the new one with the given retention (translucent blend).
uniform sampler2D InSampler;

layout(std140) uniform MotionBlurConfig {
    vec4 Blur; // x = retention (0..1), y = dither seed
};

in vec2 texCoord;
out vec4 fragColor;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(12.9898, 78.233)) + Blur.y) * 43758.5453);
}

void main() {
    vec3 previous = texture(InSampler, texCoord).rgb;
    float dither = (hash(gl_FragCoord.xy) - 0.5) / 255.0;
    fragColor = vec4(previous, clamp(Blur.x + dither, 0.0, 1.0));
}
