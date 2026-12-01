"""Lightweight contract checks for the Arzouni seller-feed format."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def test_sample_feed_has_required_fields():
    payload = json.loads((ROOT / "integrations" / "sample_seller_feed.json").read_text())
    assert isinstance(payload["store_id"], int)
    assert payload["offers"]
    for offer in payload["offers"]:
        assert set(("product_id", "price_toman", "shipping_toman", "in_stock", "product_url")) <= set(offer)
        assert offer["price_toman"] > 0
        assert offer["shipping_toman"] >= 0
        assert offer["product_url"].startswith("https://")
