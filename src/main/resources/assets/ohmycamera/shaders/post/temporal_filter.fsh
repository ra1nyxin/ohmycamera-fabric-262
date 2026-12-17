#version 330
uniform sampler2D InSampler;
uniform sampler2D HistorySampler;
layout(std140) uniform TemporalConfig { float Blend; float Trail; };
in vec2 texCoord;
out vec4 fragColor;
void main() {
    vec4 current = texture(InSampler, texCoord);
    vec4 previous = texture(HistorySampler, texCoord);
    float weight = previous.a > 0.5 ? Blend : 0.0;
    fragColor = vec4(mix(current.rgb, previous.rgb, weight), 1.0);
}
