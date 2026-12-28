#version 330

uniform sampler2D InSampler;
uniform sampler2D PrevSampler;

layout(std140) uniform TrailConfig {
    float Amount;
};

in vec2 texCoord;

out vec4 fragColor;

// Mixes the new frame with what was on screen last time, which leaves a soft trail behind movement.
void main() {
    vec3 now = texture(InSampler, texCoord).rgb;
    vec3 before = texture(PrevSampler, texCoord).rgb;
    fragColor = vec4(mix(now, before, Amount), 1.0);
}
