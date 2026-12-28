"""Model servisi: sesi yazıya döken ayrı program. Şimdilik yalnızca sağlık ucu vardır."""

from fastapi import FastAPI

uygulama = FastAPI(title="TENU model servisi")


@uygulama.get("/saglik")
def saglik() -> dict:
    return {"durum": "CALISIYOR", "modeller": []}
