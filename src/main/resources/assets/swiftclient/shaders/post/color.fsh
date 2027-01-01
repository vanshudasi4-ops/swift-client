#version 330

uniform sampler2D InSampler;

in vec2 texCoord;

layout(std140) uniform ColorAdjust {
    float Saturation;
    float Contrast;
    float Brightness;
};

out vec4 fragColor;

void main() {
    vec3 color = texture(InSampler, texCoord).rgb;
    float grey = dot(color, vec3(0.2126, 0.7152, 0.0722));
    color = mix(vec3(grey), color, Saturation);
    color = (color - 0.5) * Contrast + 0.5;
    fragColor = vec4(clamp(color * Brightness, 0.0, 1.0), 1.0);
}
