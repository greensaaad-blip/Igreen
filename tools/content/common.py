import json
def T(supplier, cue, accepted, keywords, hints):
    return {"supplier": supplier, "cueAr": cue, "accepted": accepted, "keywords": keywords, "hints": hints}
def D(id, title, long, turns):
    return {"id": id, "titleAr": title, "long": long, "turns": turns}
def terms(rows):
    return [{"id": i, "en": en, "ar": ar, "example": ex, "exampleAr": exar} for i, en, ar, ex, exar in rows]
def phrases(rows):
    return [{"id": i, "en": en, "ar": ar, "situation": s} for i, en, ar, s in rows]
def save(path, obj):
    json.dump(obj, open(path, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
