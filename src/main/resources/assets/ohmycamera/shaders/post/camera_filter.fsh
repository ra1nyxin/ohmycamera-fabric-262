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
    else if (mode == 10) color = mix(color, blurred(uv, 5.0), smoothstep(0.12, 0.45, abs(uv.y - 0.5)));
    else if (mode == 11) color *= vec3(1.08, 1.01, 0.90);
    else if (mode == 12) color *= vec3(0.90, 1.00, 1.10);
    else if (mode == 13) {
        float gray = dot(color, vec3(0.2126, 0.7152, 0.0722));
        color = mix(color, vec3(gray) * vec3(1.10, 1.00, 0.84), 0.45) * 0.9 + 0.06;
    }
    fragColor = vec4(clamp(color, 0.0, 1.0), original.a);
}
