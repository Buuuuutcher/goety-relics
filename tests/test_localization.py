import json
from pathlib import Path
import re
import unittest


MAIN = Path(__file__).resolve().parents[1] / "src/main"
LANG = MAIN / "resources/assets/goetyrelics/lang"
JAVA = MAIN / "java/goetyrelics"


class LocalizationTest(unittest.TestCase):
    def test_translation_parity(self):
        zh, en = [json.loads((LANG / f"{locale}.json").read_bytes())
                  for locale in ("zh_cn", "en_us")]
        self.assertEqual(zh.keys(), en.keys())
        for key, value in en.items():
            self.assertNotRegex(value, r"[\u3400-\u9fff]", key)
            self.assertNotIn("§", value + zh[key], key)
            self.assertTrue(value.strip(), key)
            self.assertEqual(zh[key].count("%s"), value.count("%s"), key)
        for file in JAVA.rglob("*.java"):
            code = file.read_text(encoding="utf8")
            if file.name == "Rules.java":
                code = re.sub(r'\.comment\(.*?\)(?=\.push|\.define)', '', code)
            self.assertNotRegex(code, r'"[^"\n]*[\u3400-\u9fff][^"\n]*"', str(file))
            for key in re.findall(r'"((?:message|tip)\.goetyrelics\.[\w.]+)"', code):
                if not key.endswith("."):
                    self.assertIn(key, en, str(file))
