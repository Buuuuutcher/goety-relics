import json
from pathlib import Path
import re
import unittest

MAIN = Path(__file__).resolve().parents[1] / "src/main"
JAVA = MAIN / "java/goetyrelics"
DATA = MAIN / "resources/data/goetyrelics"


class OptionsTest(unittest.TestCase):
    def test_config_and_guide_cover_registered_items(self):
        code = (JAVA / "Rules.java").read_text("utf8")
        keys = re.findall(r'switches.put\("(\w+)"', code)
        self.assertEqual(len(keys), 32)
        self.assertEqual(set(keys), {p.stem for p in (DATA / "recipes").glob("*.json")})
        values = json.loads((DATA / "tags/items/advancement_root.json").read_bytes())["values"]
        self.assertEqual({v if isinstance(v, str) else v["id"] for v in values},
                         {json.loads((DATA / "recipes" / (key + ".json")).read_bytes())["result"]["item"]
                          for key in keys})
        self.assertEqual(sum(isinstance(v, dict) and not v["required"] for v in values), 11)
        pages = list((DATA / "advancements").glob("*.json"))
        self.assertEqual(len(pages), 5)
        for path in pages:
            page = json.loads(path.read_bytes())
            self.assertNotIn("rewards", page)
            self.assertEqual(page["criteria"]["obtain"]["trigger"], "minecraft:inventory_changed")

    def test_dynamic_tooltip_arguments(self):
        code = (JAVA / "Tips.java").read_text("utf8")
        for path in (MAIN / "resources/assets/goetyrelics/lang").glob("*.json"):
            lang = json.loads(path.read_bytes())
            for key, args in re.findall(r'case "([^"]+)" -> new Object\[\]\{([^}]+)\}', code):
                self.assertEqual(lang[key].count("%s"), args.count(",") + 1, key)
                self.assertNotIn("%", lang[key].replace("%s", ""), key)
