#version 330
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D InSampler;
layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};
layout(std140) uniform FilterConfig {
    float Mode;
};
layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;

vec3 blurred(vec2 uv, float radius) {
    vec2 d = radius / InSize;
    vec3 result = texture(InSampler, uv).rgb * 4.0;
    result += texture(InSampler, uv + vec2(d.x, 0.0)).rgb * 2.0;
    result += texture(InSampler, uv - vec2(d.x, 0.0)).rgb * 2.0;
    result += texture(InSampler, uv + vec2(0.0, d.y)).rgb * 2.0;
    result += texture(InSampler, uv - vec2(0.0, d.y)).rgb * 2.0;
    result += texture(InSampler, uv + d).rgb;
    result += texture(InSampler, uv - d).rgb;
    result += texture(InSampler, uv + vec2(d.x, -d.y)).rgb;
    result += texture(InSampler, uv + vec2(-d.x, d.y)).rgb;
    return result / 16.0;
}

// Two concentric rings approximate a circular aperture in screen space.
vec3 apertureBlur(vec2 uv, float radius) {
    vec2 pixel = radius / InSize;
    vec3 sum = texture(InSampler, uv).rgb * 2.0;
    for (int i = 0; i < 12; i++) {
        float angle = 6.28318530718 * (float(i) + 0.5) / 12.0;
        vec2 direction = vec2(cos(angle), sin(angle));
        sum += texture(InSampler, uv + direction * pixel * 0.5).rgb;
        sum += texture(InSampler, uv + direction * pixel).rgb;
    }
    return sum / 26.0;
}

vec3 brightSample(vec2 uv) {
    vec3 sampleColor = texture(InSampler, uv).rgb;
    float brightness = max(max(sampleColor.r, sampleColor.g), sampleColor.b);
    return sampleColor * smoothstep(0.55, 0.95, brightness);
}

vec3 bloomGlow(vec2 uv, float radius) {
    vec2 pixel = radius / InSize;
    vec3 sum = brightSample(uv) * 2.0;
    for (int i = 0; i < 8; i++) {
        float angle = 6.28318530718 * float(i) / 8.0;
        vec2 direction = vec2(cos(angle), sin(angle));
        sum += brightSample(uv + direction * pixel * 0.5);
        sum += brightSample(uv + direction * pixel);
    }
    return sum / 18.0;
}

void main() {
    vec2 uv = texCoord;
    int mode = int(Mode + 0.5);
    if (mode == 2) {
        vec2 p = uv * 2.0 - 1.0;
        uv = 0.5 + p * (1.0 + 0.28 * dot(p, p)) * 0.5;
        if (uv.x < 0.0 || uv.x > 1.0 || uv.y < 0.0 || uv.y > 1.0) {
            fragColor = vec4(0.0, 0.0, 0.0, 1.0);
            return;
        }
    }
    vec4 original = texture(InSampler, uv);
    vec3 color = original.rgb;
    if (mode == 1 && (uv.y < 0.10 || uv.y > 0.90)) color = vec3(0.0);
    else if (mode == 3) color = (color - 0.5) * 1.20 + 0.5;
    else if (mode == 4) color = (color - 0.5) * 1.65 + 0.5;
    else if (mode == 5) color = mix(color, 1.0 - (1.0 - color) * (1.0 - blurred(uv, 3.0)), 0.24);
    else if (mode == 6) color = blurred(uv, 1.5);
    else if (mode == 7) color = blurred(uv, 4.0);
    else if (mode == 8) color = vec3(dot(color, vec3(0.2126, 0.7152, 0.0722)));
    else if (mode == 9) color = vec3(smoothstep(0.35, 0.65, dot(color, vec3(0.2126, 0.7152, 0.0722))));
    else if (mode == 10) color = mix(color, apertureBlur(uv, 18.0), smoothstep(0.08, 0.35, abs(uv.y - 0.5)));
    else if (mode == 11) color *= vec3(1.08, 1.01, 0.90);
    else if (mode == 12) color *= vec3(0.90, 1.00, 1.10);
    else if (mode == 13) {
        float gray = dot(color, vec3(0.2126, 0.7152, 0.0722));
        color = mix(color, vec3(gray) * vec3(1.10, 1.00, 0.84), 0.45) * 0.9 + 0.06;
    }
    else if (mode == 14) color += bloomGlow(uv, 12.0) * 0.55;
    else if (mode == 15) color += bloomGlow(uv, 22.0) * 1.1;
    else if (mode >= 16 && mode <= 18) {
        float radius = mode == 16 ? 18.0 : (mode == 17 ? 11.0 : 6.0);
        float focus = smoothstep(0.10, 0.46, length((uv - 0.5) * vec2(1.0, 1.15)));
        color = mix(color, apertureBlur(uv, radius), focus);
    }
    else if (mode == 19) {
        color = (color - 0.5) * 1.18 + 0.5;
        color *= vec3(1.12, 0.85, 1.25);
        color += bloomGlow(uv, 10.0) * vec3(0.50, 0.16, 0.65);
    }
    else if (mode == 20) {
        float luminance = dot(color, vec3(0.2126, 0.7152, 0.0722));
        float noir = smoothstep(0.17, 0.82, luminance);
        color = vec3(noir);
        color *= 1.0 - 0.48 * smoothstep(0.18, 0.72, length(uv - 0.5));
    }
    else if (mode == 21) {
        vec2 offset = vec2(3.0 / InSize.x, 0.0);
        color = vec3(texture(InSampler, uv + offset).r, color.g, texture(InSampler, uv - offset).b);
        color *= vec3(1.12, 0.90, 1.18);
        color *= 0.94 + 0.06 * cos(uv.y * InSize.y * 3.14159265);
    }
    else if (mode == 22) {
        vec2 centered = uv - 0.5;
        float radius = length(centered);
        vec2 bend = centered * (0.025 + radius * 0.075);
        color = vec3(texture(InSampler, clamp(uv + bend, 0.0, 1.0)).r, color.g, texture(InSampler, clamp(uv - bend, 0.0, 1.0)).b);
        color = (color - 0.5) * 1.3 + 0.5;
        color += bloomGlow(uv, 20.0) * vec3(0.55, 0.25, 0.7);
    }
    else if (mode == 23) {
        float lum = dot(color, vec3(0.2126, 0.7152, 0.0722));
        vec3 cool = vec3(0.02, 0.08, 0.24) + lum * vec3(0.05, 0.82, 0.95);
        vec3 hot = vec3(0.95, 0.04, 0.42) * smoothstep(0.45, 0.9, lum);
        color = cool + hot + bloomGlow(uv, 16.0) * vec3(0.45, 0.22, 0.65);
        color *= 0.88 + 0.12 * cos(uv.y * InSize.y * 3.14159265);
    }
    else if (mode == 24) {
        vec3 levels = floor(color * 5.0 + 0.5) / 5.0;
        vec2 d = 1.0 / InSize;
        float edge = length(color - texture(InSampler, uv + vec2(d.x * 2.0, 0.0)).rgb)
                   + length(color - texture(InSampler, uv + vec2(0.0, d.y * 2.0)).rgb);
        color = mix(levels * vec3(1.18, 0.88, 1.12), vec3(0.02, 0.01, 0.08), smoothstep(0.12, 0.35, edge));
    }
    else if (mode >= 29 && mode <= 33) {
        float luma = dot(color, vec3(0.2126, 0.7152, 0.0722));
        float grain = fract(sin(dot(floor(gl_FragCoord.xy), vec2(12.9898, 78.233))) * 43758.5453) - 0.5;
        float vignette = 1.0 - 0.35 * smoothstep(0.25, 0.72, length(uv - 0.5));
        if (mode == 29) color = (color - 0.5) * 0.90 + vec3(0.54, 0.51, 0.47) + grain * 0.045;
        else if (mode == 30) color = mix(vec3(luma), vec3(luma) * vec3(1.18, 1.02, 0.79), 0.72) * vignette + grain * 0.10;
        else if (mode == 31) color = mix(color, vec3(luma) * vec3(1.15, 1.02, 0.86), 0.52) * vignette + grain * 0.16;
        else if (mode == 32) color = mix(color, vec3(luma) * vec3(1.24, 1.04, 0.80), 0.48) * vignette + grain * 0.04;
        else color = mix(color, vec3(luma) * vec3(0.79, 1.02, 1.20), 0.48) * vignette + grain * 0.04;
    }
    fragColor = vec4(clamp(color, 0.0, 1.0), original.a);
}
