package com.smarthire.util;

import com.smarthire.dto.Job;
import com.smarthire.dto.JobMatch;
import com.smarthire.service.MatchingService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SkillAndMatchingTest {

    @Test
    void javaIsNotJavascriptAndMysqlIsNotSql() {
        Set<String> skills = SkillExtractor.extract("Java, MySQL and Node.js");
        assertTrue(skills.contains("Java"));
        assertTrue(skills.contains("MySQL"));
        assertTrue(skills.contains("Node.js"));
        assertFalse(skills.contains("JavaScript"));
        assertFalse(skills.contains("SQL"));
    }

    @Test
    void cIsOnlyFoundInSkillLists() {
        assertTrue(SkillExtractor.extract("Skills: Python, Java, C").contains("C"));
        assertFalse(SkillExtractor.extract("Grade C in school").contains("C"));
    }

    @Test
    void sectionsStopAtTheNextHeading() {
        Map<String, List<String>> s = SectionExtractor.extract("Education\nB.Tech AI\nProjects\nSpamShield\nSkills\nPython");
        assertEquals(List.of("B.Tech AI"), s.get("education"));
        assertEquals(List.of("SpamShield"), s.get("projects"));
    }

    @Test
    void rankingPutsBestMatchFirstAndUnscorableLast() {
        MatchingService m = new MatchingService();
        Set<String> mine = Set.of("Java", "Spring Boot", "MySQL");
        Job good = new Job("1", "Java Developer", "A", "X", "Spring Boot and MySQL", null, null);
        Job none = new Job("2", "Office Assistant", "B", "X", "Answer phones", null, null);
        List<JobMatch> r = m.rank(mine, List.of(none, good));
        assertEquals("1", r.get(0).id());
        assertEquals(100, r.get(0).score());
        assertNull(r.get(1).score());
    }
}
