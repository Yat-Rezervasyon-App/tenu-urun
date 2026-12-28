"""backend/KURALLAR.md dosyasındaki Python kurallarından ruff'ın görmediklerini denetler."""

from pathlib import Path

KOK = Path(__file__).parent.parent
EN_COK_SATIR = 400
SUSTURMALAR = ("# no" + "qa", "# type: ig" + "nore", "# ruff: no" + "qa", "# fmt: of" + "f")


def kaynaklar() -> list[Path]:
    return sorted([*(KOK / "servis").rglob("*.py"), *(KOK / "testler").rglob("*.py")])


def test_p03_denetim_susturulmaz() -> None:
    ihlaller = [f"{d.name}: {s}" for d in kaynaklar() for s in SUSTURMALAR if s in d.read_text(encoding="utf-8")]

    assert ihlaller == [], "P-03 (backend/KURALLAR.md)"


def test_p04_dosya_uzunlugu() -> None:
    ihlaller = [d.name for d in kaynaklar() if len(d.read_text(encoding="utf-8").splitlines()) > EN_COK_SATIR]

    assert ihlaller == [], "P-04 (backend/KURALLAR.md)"


def test_p05_kitaplik_surumu_sabittir() -> None:
    satirlar = [
        satir.strip()
        for dosya in KOK.glob("requirements*.txt")
        for satir in dosya.read_text(encoding="utf-8").splitlines()
        if satir.strip() and not satir.startswith(("#", "-r"))
    ]

    assert [s for s in satirlar if "==" not in s] == [], "P-05 (backend/KURALLAR.md)"
