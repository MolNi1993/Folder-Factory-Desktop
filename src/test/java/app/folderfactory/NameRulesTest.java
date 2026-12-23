package app.folderfactory;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class NameRulesTest {
    @Test void bothSystems() {
        for (NameRules rules : NameRules.values()) {
            for (String bad : new String[]{".", "..", "a/b", "a\\b", "a\tb", "a\u0000", "x".repeat(241)}) assertTrue(rules.invalid(bad), rules + ": " + bad);
            for (String good : new String[]{"2026", "Übung (1) & Co.txt", "照片", "रिपोर्ट", ".hidden", "Console", "COM", "COM10", "x".repeat(240)}) assertFalse(rules.invalid(good), rules + ": " + good);
        }
    }

    @Test void windows() {
        for (String bad : new String[]{"a:b", "why?", "a*", "a<b", "a>b", "a|b", "\"a\"", "end.", "CON", "con", "Nul.txt", "COM1", "lpt9.backup", "COM\u00b2", "conin$"}) {
            assertTrue(NameRules.WINDOWS.invalid(bad), bad);
            assertFalse(NameRules.LINUX.invalid(bad), bad);
        }
    }

    @Test void linuxCountsBytes() {
        assertFalse(NameRules.LINUX.invalid("照".repeat(85)));
        assertTrue(NameRules.LINUX.invalid("照".repeat(86)));
        assertFalse(NameRules.WINDOWS.invalid("照".repeat(86)));
    }
}
