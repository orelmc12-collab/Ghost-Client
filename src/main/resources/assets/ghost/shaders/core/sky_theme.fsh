#version 330

// Ghost Client: procedural night skies drawn on a cube around the camera.
// Mode 0 = Space, 1 = Northern Lights, 2 = Ringed Planet, 3 = Black Hole.
layout(std140) uniform GhostSky {
    vec4 Main;       // x = mode, y = visibility, z = time, w = brightness
    vec4 Amounts;    // x = stars, y = effect (nebula/aurora), z = galaxy band
    vec4 LowColor;   // aurora low
    vec4 HighColor;  // aurora high
    vec4 BandColor;  // milky way
    vec4 ZenithColor;
    vec4 HorizonColor;
};

in vec3 skyDir;

float sq(float x) {
    return x * x;
}
out vec4 fragColor;

float hash3(vec3 p) {
    p = fract(p * 0.3183099 + 0.1);
    p *= 17.0;
    return fract(p.x * p.y * p.z * (p.x + p.y + p.z));
}

float noise3(vec3 x) {
    vec3 i = floor(x);
    vec3 f = fract(x);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(mix(hash3(i + vec3(0, 0, 0)), hash3(i + vec3(1, 0, 0)), f.x),
                   mix(hash3(i + vec3(0, 1, 0)), hash3(i + vec3(1, 1, 0)), f.x), f.y),
               mix(mix(hash3(i + vec3(0, 0, 1)), hash3(i + vec3(1, 0, 1)), f.x),
                   mix(hash3(i + vec3(0, 1, 1)), hash3(i + vec3(1, 1, 1)), f.x), f.y), f.z);
}

float fbm(vec3 p) {
    float v = 0.0;
    float a = 0.5;
    for (int i = 0; i < 5; i++) {
        v += a * noise3(p);
        p = p * 2.03 + vec3(1.7, 9.2, 3.1);
        a *= 0.5;
    }
    return v;
}

vec3 stars(vec3 d, float amount, float t) {
    vec3 c = vec3(0.0);
    for (int layer = 0; layer < 2; layer++) {
        float scale = layer == 0 ? 140.0 : 260.0;
        vec3 p = d * scale;
        vec3 cell = floor(p);
        float h = hash3(cell + float(layer) * 17.0);
        float threshold = 1.0 - 0.012 * amount * (layer == 0 ? 0.6 : 1.0);
        if (h > threshold) {
            vec3 centre = cell + 0.5 + (vec3(hash3(cell + 3.1), hash3(cell + 7.7), hash3(cell + 1.3)) - 0.5) * 0.6;
            float dist = length(p - centre);
            float tw = 0.65 + 0.35 * sin(t * (1.5 + h * 3.0) + h * 40.0);
            float b = (1.0 - smoothstep(0.0, 0.45, dist)) * tw * (layer == 0 ? 1.0 : 0.6);
            vec3 tint = mix(vec3(0.75, 0.8, 1.0), vec3(1.0, 0.85, 0.75), hash3(cell + 9.0));
            c += tint * b;
        }
    }
    return c;
}

void main() {
    vec3 d = normalize(skyDir);
    float t = Main.z;
    int mode = int(Main.x + 0.5);
    float up = clamp(d.y, -1.0, 1.0);

    vec3 col = mix(HorizonColor.rgb, ZenithColor.rgb, smoothstep(-0.05, 0.65, up));

    // galaxy band
    vec3 bandAxis = normalize(vec3(0.35, 0.25, 0.9));
    float bandDist = abs(dot(d, bandAxis));
    float band = exp(-bandDist * bandDist * 28.0) * (0.55 + 0.45 * fbm(d * 6.0)) * Amounts.z;
    col += BandColor.rgb * band * 0.55;

    if (mode == 0) {
        // Space: drifting nebula clouds in the aurora colours
        float n = fbm(d * 3.0 + vec3(t * 0.01, 0.0, t * 0.007));
        float m = fbm(d * 5.0 - vec3(0.0, t * 0.008, 0.0));
        vec3 neb = mix(LowColor.rgb, HighColor.rgb, m);
        col += neb * pow(n, 2.2) * 0.9 * Amounts.y;
    } else if (mode == 1) {
        // Northern Lights: waving curtains above the horizon
        vec3 a = vec3(0.0);
        for (int i = 0; i < 3; i++) {
            float fi = float(i);
            float h = 0.18 + fi * 0.1;
            float wave = sin(d.x * 3.0 + t * 0.25 + fi * 2.1) * 0.06 + (fbm(vec3(d.xz * 2.5, t * 0.05 + fi)) - 0.5) * 0.12;
            float y = up - (h + wave);
            float curtain = exp(-max(y, 0.0) * 9.0) * smoothstep(-0.03, 0.0, y);
            float streaks = 0.55 + 0.45 * sin(d.x * 60.0 + d.z * 40.0 + fbm(d * 8.0 + t * 0.1) * 6.0);
            vec3 c = mix(LowColor.rgb, HighColor.rgb, clamp(max(y, 0.0) * 5.0, 0.0, 1.0));
            a += c * curtain * streaks * (0.8 - fi * 0.2);
        }
        col += a * Amounts.y * smoothstep(0.0, 0.12, up);
    } else if (mode == 2) {
        // Ringed planet
        vec3 pc = normalize(vec3(-0.45, 0.38, -0.8));
        float r = 0.2 + 0.08 * Amounts.y;
        vec3 ringN = normalize(vec3(0.15, 1.0, 0.35));
        float ang = acos(clamp(dot(d, pc), -1.0, 1.0));
        vec3 rel = d - pc * dot(d, pc);
        float ringPlane = abs(dot(rel, ringN)) / max(length(rel), 1e-4);
        float ringR = ang / r;
        float ring = smoothstep(1.3, 1.4, ringR) * (1.0 - smoothstep(2.1, 2.3, ringR)) * (1.0 - smoothstep(0.0, 0.12, ringPlane * ang * 2.5));
        ring *= 0.6 + 0.4 * sin(ringR * 40.0);
        col += BandColor.rgb * ring * 0.8;
        if (ang < r) {
            float k = ang / r;
            vec3 surface = mix(HighColor.rgb, LowColor.rgb, 0.5 + 0.5 * sin(dot(d, ringN) * 40.0 + fbm(d * 12.0) * 3.0));
            float light = clamp(dot(normalize(d - pc * 0.6), normalize(vec3(0.6, 0.5, 0.2))), 0.15, 1.0);
            col = surface * light * (1.0 - 0.35 * k * k);
        }
    } else {
        // Black hole with a glowing accretion disk
        vec3 bc = normalize(vec3(0.3, 0.32, -0.9));
        float ang = acos(clamp(dot(d, bc), -1.0, 1.0));
        float hole = 0.09 + 0.04 * Amounts.y;
        float swirl = atan(dot(d, vec3(0.0, 1.0, 0.0)) - bc.y, dot(d, vec3(1.0, 0.0, 0.0)) - bc.x);
        float disk = exp(-sq((ang - hole * 1.8) / (hole * 0.9)));
        disk *= 0.6 + 0.4 * sin(swirl * 6.0 - t * 1.5 + fbm(d * 20.0) * 4.0);
        col += mix(LowColor.rgb, HighColor.rgb, 0.5 + 0.5 * sin(swirl * 2.0 + t * 0.3)) * disk * 1.4;
        col += HighColor.rgb * exp(-sq((ang - hole) / (hole * 0.12))) * 1.2;
        if (ang < hole) {
            col = vec3(0.0);
        }
    }

    float starFade = smoothstep(-0.05, 0.2, up);
    if (mode == 3) {
        vec3 bc = normalize(vec3(0.3, 0.32, -0.9));
        starFade *= smoothstep(0.1, 0.25, acos(clamp(dot(d, bc), -1.0, 1.0)));
    }
    col += stars(d, Amounts.x, t) * starFade;

    col *= Main.w;
    fragColor = vec4(col, clamp(Main.y, 0.0, 1.0));
}
