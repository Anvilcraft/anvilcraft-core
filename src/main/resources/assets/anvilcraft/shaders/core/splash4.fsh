#version 150
// vim: ft=glsl

uniform vec4 ColorModulator;
uniform vec2 ScreenSize;
uniform float Time;

in vec4 vertexColor;
in vec2 fragCoord;

out vec4 fragColor;

// Shadertoy version – mouse removed

#define MAX_STEPS 100
#define MAX_DIST 100.0
#define SURF_DIST 0.001
#define PI 3.14159265359

// Color palette
#define COL_WALL vec3(0.9, 0.9, 0.95)
#define COL_FLOOR vec3(0.7, 0.75, 0.8)
#define COL_CEILING vec3(0.95, 0.95, 1.0)
#define COL_DESK vec3(0.6, 0.4, 0.3)
#define COL_MONITOR vec3(0.1, 0.1, 0.1)
#define COL_SCREEN vec3(0.2, 0.5, 0.9)
#define COL_CHAIR vec3(0.2, 0.2, 0.25)
#define COL_LIGHT vec3(1.0, 0.95, 0.8)

// Rotation matrix
mat2 rot(float a) {
    float s = sin(a);
    float c = cos(a);
    return mat2(c, -s, s, c);
}

// SDF primitives
float sdBox(vec3 p, vec3 b) {
    vec3 q = abs(p) - b;
    return length(max(q, 0.0)) + min(max(q.x, max(q.y, q.z)), 0.0);
}

float sdCylinder(vec3 p, vec2 h) {
    vec2 d = abs(vec2(length(p.xz), p.y)) - h;
    return min(max(d.x, d.y), 0.0) + length(max(d, 0.0));
}

// Scene distance
vec2 getDist(vec3 p) {
    float dist = p.y + 0.5;
    float matId = 1.0;

    float ceiling = -(p.y - 3.0);
    if (ceiling < dist) {
        dist = ceiling;
        matId = 3.0;
    }

    vec3 wp = p;
    wp.x = mod(wp.x + 5.0, 10.0) - 5.0;
    float wall = min(
            sdBox(wp - vec3(0.0, 1.25, 5.0), vec3(5.0, 1.75, 0.1)),
            sdBox(wp - vec3(5.0, 1.25, 0.0), vec3(0.1, 1.75, 5.0))
        );
    if (wall < dist) {
        dist = wall;
        matId = 2.0;
    }

    vec3 cp = p;
    cp.xz = mod(cp.xz + 5.0, 10.0) - 5.0;

    float desk = sdBox(cp - vec3(0.0, 0.3, 0.0), vec3(1.5, 0.1, 0.8));
    if (desk < dist) {
        dist = desk;
        matId = 4.0;
    }

    float monitor = sdBox(cp - vec3(0.0, 0.9, -0.5), vec3(0.6, 0.4, 0.05));
    if (monitor < dist) {
        dist = monitor;
        matId = 5.0;
    }

    float screen = sdBox(cp - vec3(0.0, 0.9, -0.44), vec3(0.55, 0.35, 0.01));
    if (screen < dist) {
        dist = screen;
        matId = 6.0;
    }

    float chair = min(
            sdBox(cp - vec3(0.0, 0.0, 0.8), vec3(0.4, 0.05, 0.4)),
            sdBox(cp - vec3(0.0, 0.4, 1.15), vec3(0.4, 0.4, 0.05))
        );
    if (chair < dist) {
        dist = chair;
        matId = 7.0;
    }

    float light = sdBox(cp - vec3(0.0, 2.95, 0.0), vec3(0.8, 0.05, 0.8));
    if (light < dist) {
        dist = light;
        matId = 8.0;
    }

    return vec2(dist, matId);
}

// Ray marching
vec2 rayMarch(vec3 ro, vec3 rd) {
    float dO = 0.0;
    float matId = 0.0;

    for (int i = 0; i < MAX_STEPS; i++) {
        vec3 p = ro + rd * dO;
        vec2 dS = getDist(p);
        dO += dS.x;
        matId = dS.y;
        if (dO > MAX_DIST || dS.x < SURF_DIST) break;
    }
    return vec2(dO, matId);
}

// Normal
vec3 getNormal(vec3 p) {
    vec2 e = vec2(0.001, 0.0);
    float d = getDist(p).x;
    return normalize(d - vec3(
                getDist(p - e.xyy).x,
                getDist(p - e.yxy).x,
                getDist(p - e.yyx).x
            ));
}

vec3 getMaterial(float id, vec3 p) {

    // Floor — checkerboard
    if (id < 1.5) {
        float scale = 1.0; // tile size
        vec2 c = floor(p.xz * scale);
        float checker = mod(c.x + c.y, 2.0);
        return mix(COL_FLOOR * 0.85, COL_FLOOR, checker);
    }

    if (id < 2.5) return COL_WALL;
    if (id < 3.5) return COL_CEILING;
    if (id < 4.5) return COL_DESK;
    if (id < 5.5) return COL_MONITOR;

    // Screen
    if (id < 6.5) {
        float n = sin(p.x * 100.0 + Time) *
                sin(p.y * 100.0) * 0.5 + 0.5;
        return mix(COL_SCREEN, COL_SCREEN * 1.5, n);
    }

    if (id < 7.5) return COL_CHAIR;

    // Lights
    return COL_LIGHT;
}

// Lighting
vec3 getLight(vec3 p, vec3 n, vec3 rd, float id) {
    vec3 col = getMaterial(id, p) * 0.2;
    vec3 lp = vec3(5.0, 2.9, 5.0);
    vec3 l = normalize(lp - p);

    float diff = max(dot(n, l), 0.0);
    col += diff * COL_LIGHT;

    if (id > 5.5 && id < 6.5) col += COL_SCREEN * 0.5;
    if (id > 7.5) col += COL_LIGHT * 2.0;

    return col;
}

// Main
void main() {
    vec2 uv = fragCoord;
    vec2 p = uv - 0.5;
    p.x *= ScreenSize.x / ScreenSize.y;

    vec3 ro = vec3(0.0, 1., 20. + Time * 1.2);
    //vec3 rd = normalize(vec3(uv * 0.7, -1.0));
    vec3 lookAt = ro + vec3(sin(Time * 0.2), 0.0, cos(Time * 0.2));

    vec3 f = normalize(lookAt - ro);
    vec3 r = normalize(cross(vec3(0, 1, 0), f));
    vec3 u = cross(f, r);

    vec3 rd = normalize(f + p.x * r + p.y * u);

    vec2 res = rayMarch(ro, rd);
    vec3 col;

    if (res.x < MAX_DIST) {
        vec3 pos = ro + rd * res.x;
        vec3 n = getNormal(pos);
        col = getLight(pos, n, rd, res.y);
        col = mix(col, vec3(0.5, 0.6, 0.7), 1.0 - exp(-0.01 * res.x));
    } else {
        col = mix(vec3(0.5, 0.6, 0.7), vec3(0.7, 0.8, 0.9), rd.y * 0.5 + 0.5);
    }

    fragColor = vec4(col, 1.0);
}
