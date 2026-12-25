import unittest

from jarvis_brain import JarvisMind


class MindMemory(unittest.TestCase):
    def setUp(self):
        self.mind = JarvisMind()
        self.addCleanup(self.mind.close)

    def ask(self, text):
        return self.mind.handle({"request_id": "r1", "text": text})

    def test_remember_then_recall_keeps_original_case(self):
        self.assertEqual(self.ask("remember My Bike is Red").intent, "memory_save")
        self.assertIn("My Bike is Red", self.ask("recall bike").text)

    def test_hinglish_prefix(self):
        self.ask("yaad rakho chai at five")
        self.assertIn("chai at five", self.ask("yaad karo chai").text)

    def test_memory_content_is_not_read_as_a_command(self):
        response = self.ask("remember check server status")
        self.assertEqual(response.intent, "memory_save")
        self.assertFalse(response.tool_results)

    def test_recall_without_match(self):
        self.assertEqual(self.ask("recall nothing").text, "No matching memory found.")
