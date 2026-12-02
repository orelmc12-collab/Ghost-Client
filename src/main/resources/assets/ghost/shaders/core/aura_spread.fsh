#version 330

// Ghost Client: one direction of a separable gaussian blur (run across, then down).
uniform sampler2D InSampler;

layout(std140) uniform AuraSpread {
    vec4 Step; // x = du, y = dv (uv step per tap)
};

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 step = Step.xy;
    vec4 sum = vec4(0.0);
    float total = 0.0;
    for (int i = -6; i <= 6; i++) {
        float w = exp(-float(i * i) / 18.0);
        sum += texture(InSampler, texCoord + step * float(i)) * w;
        total += w;
    }
    fragColor = sum / total;
}
