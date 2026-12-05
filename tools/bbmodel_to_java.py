"""
Converte um .bbmodel (formato "Java Block/Item" do Blockbench) em modelo de bloco do Minecraft.

Uso:  python3 tools/bbmodel_to_java.py entrada.bbmodel saida.json --texture atomcraft:block/nome [--translucent]

- As UVs são reescaladas da resolução do projeto (ex.: 32x32) para o espaço 0..16 do Minecraft.
- Faces sem textura no Blockbench são omitidas; cubos duplicados (mesma posição) são removidos.
- Rotações em vários eixos são exportadas como {"x", "y", "z", "origin"} (formato 1.21.11+).
- A aba Display (mão, inventário, chão) é copiada; sem ela, vale a do bloco padrão (minecraft:block/block).
"""
import json, sys


def convert(src, texture, translucent=False):
    model = json.load(open(src, encoding="utf-8"))
    res = model.get("resolution", {"width": 16, "height": 16})
    su, sv = 16 / res["width"], 16 / res["height"]
    elements, seen = [], set()
    for e in model["elements"]:
        if e.get("type", "cube") != "cube" or e.get("visibility") is False:
            continue
        key = (tuple(e["from"]), tuple(e["to"]), tuple(e.get("rotation") or (0, 0, 0)))
        if key in seen:
            continue
        seen.add(key)
        faces = {}
        for name, face in e["faces"].items():
            if face.get("texture") is None:
                continue
            u0, v0, u1, v1 = face["uv"]
            uv = [round(u0 * su, 4), round(v0 * sv, 4), round(u1 * su, 4), round(v1 * sv, 4)]
            # UVs negativas (fora da textura) voltam para dentro dela
            if min(uv[0], uv[2]) < 0:
                uv[0] += 16; uv[2] += 16
            if min(uv[1], uv[3]) < 0:
                uv[1] += 16; uv[3] += 16
            out = {"uv": uv, "texture": "#0"}
            if face.get("rotation"):
                out["rotation"] = face["rotation"]
            if face.get("cullface"):
                out["cullface"] = face["cullface"]
            faces[name] = out
        if not faces:
            continue
        element = {"name": e.get("name", "cube"), "from": e["from"], "to": e["to"], "faces": faces}
        rot = e.get("rotation")
        if rot and any(rot):
            nonzero = [i for i, a in enumerate(rot) if a]
            if len(nonzero) == 1 and rot[nonzero[0]] in (-45, -22.5, 0, 22.5, 45):
                element["rotation"] = {"angle": rot[nonzero[0]], "axis": "xyz"[nonzero[0]], "origin": e.get("origin", [8, 8, 8])}
            else:
                element["rotation"] = {"x": rot[0], "y": rot[1], "z": rot[2], "origin": e.get("origin", [8, 8, 8])}
        elements.append(element)
    out = {"parent": "minecraft:block/block", "textures": {"0": texture, "particle": texture}, "elements": elements}
    if model.get("display"):
        out["display"] = model["display"]  # posição na mão, no inventário etc. (aba Display do Blockbench)
    if translucent:
        out = {"parent": "minecraft:block/block", "render_type": "minecraft:translucent"} | out
    return out


if __name__ == "__main__":
    args = sys.argv[1:]
    texture = args[args.index("--texture") + 1]
    data = convert(args[0], texture, "--translucent" in args)
    with open(args[1], "w", encoding="utf-8") as f:
        f.write(json.dumps(data, indent=2, ensure_ascii=False) + "\n")
    print("ok", args[1], len(data["elements"]), "elements")
