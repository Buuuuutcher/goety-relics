import json
import unittest
from pathlib import Path

RES = Path(__file__).resolve().parents[1] / "src/main/resources"


class RegaliaTest(unittest.TestCase):
    def test_rituals_and_slots(self):
        for piece, center, slot, nameless in [
            ("crown", "amethyst_necklace", "head", "nameless_crown"),
            ("robe", "geo_robe", "body", "nameless_cape"),
        ]:
            key = "astral_" + piece
            data = json.loads((RES / f"data/goetyrelics/recipes/{key}.json").read_bytes())
            self.assertEqual(data["activation_item"], {
                "type": "forge:nbt", "item": "goety:unholy_blood", "nbt": '{"Pure": 1b}'
            })
            schools = "frost wind storm wild nether abyss void".split()
            expected = [f"goety:{school}_{piece}" for school in schools] + [
                "goety:" + center, "goety:" + nameless, "goety:monstrous_core", "goety:soul_ruby",
                "goety:unholy_hat" if piece == "crown" else "goety:unholy_robe",
            ]
            self.assertCountEqual([v["item"] for v in data["ingredients"]], expected)
            self.assertEqual(data["craftType"], "magic")
            self.assertEqual(data["duration"] * data["soulCost"], 5000)
            for tag in [f"curios/tags/items/{slot}"] + [
                "goetyrelics/tags/items/advancement_" + v for v in ("root", "fusion", "ultimate")
            ]:
                entries = json.loads((RES / f"data/{tag}.json").read_bytes())["values"]
                self.assertEqual(entries.count(data["result"]["item"]), 1)

    def test_regalia_resources(self):
        assets = RES / "assets"
        for lang in ("zh_cn", "en_us"):
            strings = json.loads((assets / f"goetyrelics/lang/{lang}.json").read_bytes())
            self.assertFalse(any(k.startswith(("gui.goetyrelics.astral", "key.goetyrelics.astral")) for k in strings))
            for piece, count in (("crown", 5), ("robe", 11)):
                key = "astral_" + piece
                prefix = "tip.goetyrelics." + key + "."
                self.assertEqual({k for k in strings if k.startswith(prefix)},
                                 {prefix + str(i) for i in range(count)})
                self.assertEqual(len({strings[prefix + str(i)] for i in range(count)}), count)
                entry = assets / f"goety/patchouli_books/black_book/{lang}/entries/goetyrelics/{key}.json"
                self.assertIn("Soul Ruby" if lang == "en_us" else "灵魂红宝石", entry.read_text("utf8"))
                for suffix in ("", "_glow"):
                    png = assets / f"goetyrelics/textures/entity/{key}{suffix}.png"
                    self.assertEqual(png.read_bytes()[16:24], (128).to_bytes(4, "big") * 2)
                light = assets / f"goetyrelics/textures/entity/{key}_light.png"
                self.assertEqual(light.read_bytes()[16:24], (1024).to_bytes(4, "big") * 2)
