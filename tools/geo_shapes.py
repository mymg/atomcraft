#!/usr/bin/env python3
"""
Gera as caixas de colisão de uma máquina GeckoLib de 3x3x3 a partir do .geo.json (uma lista de caixas por bloco).

Uso: python3 tools/geo_shapes.py modelo.geo.json Pacote.Classe saida.java [--skip-thin 1.0]
- A origem do modelo é o centro da base do bloco do meio; o modelo olha para o norte (-z do Blockbench).
- Cubos finos (menor lado <= --skip-thin px: vidros, fios) não colidem.
- Rotações em múltiplos de 90° são aplicadas; as outras usam a caixa sem rotação.
- Bloco (mx, my, mz) com mx, mz em -1..1 e my em 0..2; índice = (mx+1) + 3*(mz+1) + 9*my; caixas em pixels 0..16.
"""
import json, math, sys


def corners(f, t):
    return [(x, y, z) for x in (f[0], t[0]) for y in (f[1], t[1]) for z in (f[2], t[2])]


def rotate(p, pivot, rot):
    x, y, z = (p[i] - pivot[i] for i in range(3))
    rx, ry, rz = (math.radians(a) for a in rot)
    # ordem do Blockbench: Z, depois Y, depois X (aplicadas a partir do X)
    y, z = y * math.cos(rx) - z * math.sin(rx), y * math.sin(rx) + z * math.cos(rx)
    x, z = x * math.cos(ry) + z * math.sin(ry), -x * math.sin(ry) + z * math.cos(ry)
    x, y = x * math.cos(rz) - y * math.sin(rz), x * math.sin(rz) + y * math.cos(rz)
    return (x + pivot[0], y + pivot[1], z + pivot[2])


def boxes(geo, skip_thin):
    out = []
    for bone in geo["minecraft:geometry"][0]["bones"]:
        for c in bone.get("cubes", []):
            o, s = c["origin"], c["size"]
            if min(s) <= skip_thin:
                continue
            # volta do formato Bedrock (x invertido) para o Blockbench
            f = [-(o[0] + s[0]), o[1], o[2]]
            t = [-o[0], o[1] + s[1], o[2] + s[2]]
            rot = c.get("rotation")
            if rot and all(abs(a) % 90 == 0 for a in rot) and any(rot):
                pv = c.get("pivot", [0, 0, 0])
                pivot = [-pv[0], pv[1], pv[2]]
                brot = [-rot[0], -rot[1], rot[2]]
                pts = [rotate(p, pivot, brot) for p in corners(f, t)]
                f = [min(p[i] for p in pts) for i in range(3)]
                t = [max(p[i] for p in pts) for i in range(3)]
            out.append((f, t))
    return out


def cells(all_boxes):
    result = {}
    for my in range(3):
        for mz in (-1, 0, 1):
            for mx in (-1, 0, 1):
                lo = (16 * mx - 8, 16 * my, 16 * mz - 8)
                parts = []
                for f, t in all_boxes:
                    a = [max(f[i], lo[i]) for i in range(3)]
                    b = [min(t[i], lo[i] + 16) for i in range(3)]
                    if all(b[i] - a[i] > 0.01 for i in range(3)):
                        parts.append([round(a[i] - lo[i], 3) for i in range(3)] + [round(b[i] - lo[i], 3) for i in range(3)])
                result[(mx + 1) + 3 * (mz + 1) + 9 * my] = parts
    return result


if __name__ == "__main__":
    geo_path, cls, out_path = sys.argv[1:4]
    skip = float(sys.argv[sys.argv.index("--skip-thin") + 1]) if "--skip-thin" in sys.argv else 1.0
    data = cells(boxes(json.load(open(geo_path)), skip))
    pkg, name = cls.rsplit(".", 1)
    lines = [f"package {pkg};", "", "/** Gerado por tools/geo_shapes.py a partir do modelo GeckoLib. Não edite à mão. */",
             f"final class {name} {{", "", "    /** Caixas (x1, y1, z1, x2, y2, z2 em pixels) de cada bloco, com o modelo olhando para o norte. */",
             "    static final double[][][] BOXES = {"]
    for i in range(27):
        inner = ", ".join("{" + ", ".join(str(v) for v in b) + "}" for b in data[i])
        lines.append(f"        /* {i} */ {{{inner}}},")
    lines += ["    };", "", f"    private {name}() {{}}", "}", ""]
    open(out_path, "w").write("\n".join(lines))
    print("ok", sum(len(v) for v in data.values()), "caixas")
