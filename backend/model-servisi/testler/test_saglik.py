from fastapi.testclient import TestClient

from servis.uygulama import uygulama


def test_saglik_ucu_calisir() -> None:
    yanit = TestClient(uygulama).get("/saglik")

    assert yanit.status_code == 200
    assert yanit.json() == {"durum": "CALISIYOR", "modeller": []}
