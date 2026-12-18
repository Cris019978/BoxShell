shader_type canvas_item;

uniform sampler2D screen_texture : hint_screen_texture, repeat_disable, filter_linear;
uniform float intensity : hint_range(0.0, 1.0) = 0.0;
uniform float glitch_freq : hint_range(4.0, 64.0) = 28.0;

void fragment() {
	vec2 uv = SCREEN_UV;
	float wave = sin(uv.y * glitch_freq + TIME * 42.0) * 0.014 * intensity;
	vec2 uv_shifted = clamp(vec2(uv.x + wave, uv.y), vec2(0.001), vec2(0.999));
	vec2 uv_chroma = clamp(vec2(uv.x - wave * 1.35, uv.y), vec2(0.001), vec2(0.999));

	vec3 col_main = texture(screen_texture, uv_shifted).rgb;
	vec3 col_red = texture(screen_texture, uv_chroma).rgb;
	vec3 distorted = vec3(col_red.r, col_main.g, col_main.b);

	float dist = distance(uv, vec2(0.5));
	float vignette = smoothstep(0.18, 0.88, dist);
	vec3 flash_tint = vec3(1.0, 0.08, 0.16);
	float mix_amount = intensity * (0.26 + 0.48 * vignette);

	COLOR = vec4(mix(distorted, flash_tint, mix_amount), 1.0);
}
