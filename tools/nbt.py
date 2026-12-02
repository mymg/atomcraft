"""Leitor/escritor mínimo de NBT (arquivos .nbt de estrutura, gzip). Tags viram (tipo, valor) para regravar igual."""
import gzip, struct

END, BYTE, SHORT, INT, LONG, FLOAT, DOUBLE, BYTE_ARRAY, STRING, LIST, COMPOUND, INT_ARRAY, LONG_ARRAY = range(13)


class Reader:
    def __init__(self, data):
        self.d, self.i = data, 0

    def take(self, n):
        v = self.d[self.i:self.i + n]
        self.i += n
        return v

    def unpack(self, fmt):
        size = struct.calcsize(fmt)
        return struct.unpack(">" + fmt, self.take(size))[0]

    def string(self):
        return self.take(self.unpack("H")).decode("utf-8")

    def payload(self, t):
        if t == BYTE: return self.unpack("b")
        if t == SHORT: return self.unpack("h")
        if t == INT: return self.unpack("i")
        if t == LONG: return self.unpack("q")
        if t == FLOAT: return self.unpack("f")
        if t == DOUBLE: return self.unpack("d")
        if t == BYTE_ARRAY: return list(self.take(self.unpack("i")))
        if t == STRING: return self.string()
        if t == LIST:
            et, n = self.unpack("b"), self.unpack("i")
            return (et, [self.payload(et) for _ in range(n)])
        if t == COMPOUND:
            out = {}
            while True:
                tt = self.unpack("b")
                if tt == END: return out
                name = self.string()
                out[name] = (tt, self.payload(tt))
        if t == INT_ARRAY: return [self.unpack("i") for _ in range(self.unpack("i"))]
        if t == LONG_ARRAY: return [self.unpack("q") for _ in range(self.unpack("i"))]
        raise ValueError(t)


def load(path):
    r = Reader(gzip.open(path).read())
    t = r.unpack("b")
    name = r.string()
    return name, r.payload(t)


def _pay(t, v, out):
    p = lambda fmt, x: out.append(struct.pack(">" + fmt, x))
    if t == BYTE: p("b", v)
    elif t == SHORT: p("h", v)
    elif t == INT: p("i", v)
    elif t == LONG: p("q", v)
    elif t == FLOAT: p("f", v)
    elif t == DOUBLE: p("d", v)
    elif t == BYTE_ARRAY: p("i", len(v)); out.append(bytes(b & 0xFF for b in v))
    elif t == STRING:
        b = v.encode("utf-8"); p("H", len(b)); out.append(b)
    elif t == LIST:
        et, items = v; p("b", et); p("i", len(items))
        for x in items: _pay(et, x, out)
    elif t == COMPOUND:
        for name, (tt, x) in v.items():
            p("b", tt); _pay(STRING, name, out); _pay(tt, x, out)
        p("b", END)
    elif t == INT_ARRAY: p("i", len(v)); [p("i", x) for x in v]
    elif t == LONG_ARRAY: p("i", len(v)); [p("q", x) for x in v]


def save(path, name, root):
    out = [struct.pack(">b", COMPOUND)]
    _pay(STRING, name, out)
    _pay(COMPOUND, root, out)
    with gzip.open(path, "wb") as f:
        f.write(b"".join(out))


def plain(v):
    """(tipo, valor) -> valores Python simples, para inspeção."""
    if isinstance(v, tuple) and len(v) == 2 and isinstance(v[0], int):
        t, x = v
        if t == COMPOUND: return {k: plain(y) for k, y in x.items()}
        if t == LIST: return [plain((x[0], y)) for y in x[1]]
        return x
    return v
