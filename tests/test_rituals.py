import json
from pathlib import Path
import unittest


RECIPES = Path(__file__).resolve().parents[1] / "src/main/resources/data/goetyrelics/recipes"


class RitualTest(unittest.TestCase):
    def test_base_cost_and_duration(self):
        totals = {}
        for path in RECIPES.rglob("*.json"):
            recipe = json.loads(path.read_bytes())
            if recipe["type"] != "goety:ritual":
                continue
            # Goety charges soulCost once for every second of ritual progress.
            rate, seconds = recipe["soulCost"], recipe["duration"]
            self.assertIs(type(rate), int, path)
            self.assertIs(type(seconds), int, path)
            self.assertTrue(rate > 0 and 0 < seconds <= 50, path)
            self.assertLessEqual(rate * seconds, 5000, path)
            totals[path.stem] = rate * seconds

        for chain in (("ghost_ring", "claw", "grasp", "eclipse"),
                      ("muster", "legion", "mandate"),
                      ("fault", "caldera"), ("prism", "balance"), ("ember", "prison")):
            for lower, higher in zip(chain, chain[1:]):
                self.assertLess(totals[lower], totals[higher], higher)
