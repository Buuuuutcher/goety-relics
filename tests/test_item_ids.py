import json
import re
import unittest
from pathlib import Path

RES = Path(__file__).resolve().parents[1] / "src/main/resources"


class ItemIdsTest(unittest.TestCase):
    def test_english_names_and_registry_references(self):
        assets = RES / "assets"
        names = {lang: json.loads((assets / f"goetyrelics/lang/{lang}.json").read_bytes())
                 for lang in ("en_us", "zh_cn")}
        ids = set()
        for recipe in (RES / "data/goetyrelics/recipes").glob("*.json"):
            item = json.loads(recipe.read_bytes())["result"]["item"]
            ids.add(item)
            key = "item." + item.replace(":", ".")
            path = re.sub("[^a-z0-9]+", "_", names["en_us"][key].lower().replace("'", "")).strip("_")
            self.assertEqual(item, "goetyrelics:" + path)
            model = json.loads((assets / f"goetyrelics/models/item/{path}.json").read_bytes())
            self.assertEqual(model["textures"]["layer0"], "goetyrelics:item/" + recipe.stem)
            for lang, translations in names.items():
                entry = assets / f"goety/patchouli_books/black_book/{lang}/entries/goetyrelics/{recipe.name}"
                book = json.loads(entry.read_bytes())
                self.assertEqual(book["name"], translations[key])
                self.assertEqual(book["icon"], item)
                self.assertEqual(book["pages"][-1]["recipe"], "goetyrelics:" + recipe.stem)
        self.assertEqual(len(ids), 32)
        for file in RES.rglob("*.json"):
            text = file.read_text("utf8")
            for ref in re.findall(r'"(?:item|icon|id)"\s*:\s*"(goetyrelics:\w+)"', text):
                self.assertIn(ref, ids, file)
