package acceptance;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

public class AcceptanceTests {

    private ProjectSystemBridge bridge;

    @BeforeEach
    void setUp() {
        bridge = new ProjectSystemProxyBridge();
        bridge.resetSystem();
    }

    @Test
    @DisplayName("סיפור 1 - Happy: הוספת הצעת פרויקט חדשה ותקינה כולל שליחת מייל")
    void testProposeProjectHappyPath() {
        SubmissionResult res = bridge.proposeProject(
                "מערכת ניווט לקמפוס",
                "אפליקציית ניווט בתוך מבני המכללה",
                300,
                "דניאל",
                "כהן",
                "daniel@sapir.ac.il",
                "050-1234567",
                "מכללת ספיר"
        );

        assertTrue(res.isSuccess(), "הוספת פרויקט תקין אמורה להצליח");
        assertNotNull(res.getProjectCode(), "אמור להיות מופק קוד פרויקט ייחודי");
        assertEquals("בבדיקה", res.getStatus(), "סטטוס התחלתי חייב להיות 'בבדיקה'");
        assertTrue(res.isEmailSent(), "הנחה סמויה א׳: קוד הפרויקט אמור להישלח לדוא״ל המציע");
    }

    @Test
    @DisplayName("סיפור 1 - Sad: ניסיון הוספת פרויקט עם היקף שעות שלילי")
    void testProposeProjectSadInvalidHours() {
        SubmissionResult res = bridge.proposeProject(
                "מערכת ניווט לקמפוס",
                "אפליקציית ניווט בתוך מבני המכללה",
                -50,
                "דניאל",
                "כהן",
                "daniel@sapir.ac.il",
                "050-1234567",
                "מכללת ספיר"
        );

        assertFalse(res.isSuccess(), "הוספת פרויקט עם היקף שעות שלילי אמורה להידחות");
        assertNull(res.getProjectCode(), "לא אמור להיות מופק קוד פרויקט במקרה כישלון");
        assertNotNull(res.getMessage(), "אמורה להתקבל הודעת שגיאה ברורה");
    }

    @Test
    @DisplayName("סיפור 1 - הנחה סמויה ב׳: דחיית הגשת הצעת פרויקט כפולה")
    void testProposeProjectDuplicateRejected() {
        SubmissionResult first = bridge.proposeProject(
                "מערכת ניווט לקמפוס", "תיאור", 300,
                "דניאל", "כהן", "daniel@sapir.ac.il", "050-1234567", "מכללת ספיר"
        );
        assertTrue(first.isSuccess());

        SubmissionResult duplicate = bridge.proposeProject(
                "מערכת ניווט לקמפוס", "תיאור", 300,
                "דניאל", "כהן", "daniel@sapir.ac.il", "050-1234567", "מכללת ספיר"
        );

        assertFalse(duplicate.isSuccess(), "הצעת פרויקט כפולה מאותו מציע אמורה להידחות");
        assertNull(duplicate.getProjectCode());
    }

    @Test
    @DisplayName("סיפור 1 - Bad: כשל תשתיתי בחיבור למסד הנתונים בעת הוספת פרויקט")
    void testProposeProjectBadDatabaseDown() {
        bridge.setDatabaseAvailable(false);

        SubmissionResult res = bridge.proposeProject(
                "מערכת ניווט לקמפוס",
                "אפליקציית ניווט בתוך מבני המכללה",
                300,
                "דניאל",
                "כהן",
                "daniel@sapir.ac.il",
                "050-1234567",
                "מכללת ספיר"
        );

        assertFalse(res.isSuccess(), "המערכת אמורה לדחות את הפעולה בצורה מבוקרת כאשר ה-DB מושבת");
        assertNull(res.getProjectCode());
        assertNotNull(res.getMessage());
    }

    @Test
    @DisplayName("סיפור 2 - Happy: רישום זוג סטודנטים לפרויקט מאושר עם מנחה תקין")
    void testRegisterToProjectHappyPath() {
        SubmissionResult prop = bridge.proposeProject(
                "ראייה ממוחשבת", "זיהוי רכבים", 350,
                "יוסי", "לוי", "yossi@sapir.ac.il", "052-1111111", "ספיר"
        );
        bridge.approveProject(prop.getProjectCode());
        bridge.registerApprovedSupervisor("ד״ר נורית גל-עוז", 2);

        RegistrationResult reg = bridge.registerToProject(
                prop.getProjectCode(),
                Arrays.asList("201111111", "202222222"),
                "ד״ר נורית גל-עוז"
        );

        assertTrue(reg.isSuccess(), "רישום תקין אמור להצליח");
        assertNotNull(reg.getAccessCode(), "אמור להיות מופק קוד גישה לפתיחת אתר הפרויקט");
    }

    @Test
    @DisplayName("סיפור 2 - Sad: דחיית רישום כאשר אחד השותפים כבר רשום לפרויקט אחר")
    void testRegisterToProjectSadStudentAlreadyRegistered() {
        SubmissionResult prop = bridge.proposeProject(
                "ראייה ממוחשבת", "זיהוי רכבים", 350,
                "יוסי", "לוי", "yossi@sapir.ac.il", "052-1111111", "ספיר"
        );
        bridge.approveProject(prop.getProjectCode());
        bridge.registerApprovedSupervisor("ד״ר נורית גל-עוז", 2);
        bridge.registerStudentWithExistingProject("203333333", "PRJ-190");

        RegistrationResult reg = bridge.registerToProject(
                prop.getProjectCode(),
                Arrays.asList("201111111", "203333333"),
                "ד״ר נורית גל-עוז"
        );

        assertFalse(reg.isSuccess(), "רישום סטודנט שכבר משובץ לפרויקט אחר אמור להיכשל");
        assertNull(reg.getAccessCode());
        assertNotNull(reg.getMessage());
    }

    @Test
    @DisplayName("סיפור 2 - Sad: דחיית רישום עקב חריגה ממכסת 2 סטודנטים בפרויקט")
    void testRegisterToProjectSadTooManyStudents() {
        SubmissionResult prop = bridge.proposeProject(
                "ראייה ממוחשבת", "זיהוי רכבים", 350,
                "יוסי", "לוי", "yossi@sapir.ac.il", "052-1111111", "ספיר"
        );
        bridge.approveProject(prop.getProjectCode());
        bridge.registerApprovedSupervisor("ד״ר נורית גל-עוז", 1);

        RegistrationResult reg = bridge.registerToProject(
                prop.getProjectCode(),
                Arrays.asList("201111111", "202222222", "203333333"),
                "ד״ר נורית גל-עוז"
        );

        assertFalse(reg.isSuccess(), "רישום של 3 סטודנטים אמור להיכשל");
        assertNull(reg.getAccessCode());
    }

    @Test
    @DisplayName("סיפור 2 - הנחה סמויה א׳ וב׳: דחיית רישום לפרויקט תפוס או עם מנחה לא קיים")
    void testRegisterToProjectHiddenAssumptions() {
        SubmissionResult prop = bridge.proposeProject(
                "ראייה ממוחשבת", "זיהוי רכבים", 350,
                "יוסי", "לוי", "yossi@sapir.ac.il", "052-1111111", "ספיר"
        );
        bridge.approveProject(prop.getProjectCode());
        bridge.registerApprovedSupervisor("ד״ר נורית גל-עוז", 1);

        RegistrationResult unknownSup = bridge.registerToProject(
                prop.getProjectCode(),
                Collections.singletonList("201111111"),
                "ד״ר לא קיים"
        );
        assertFalse(unknownSup.isSuccess(), "מנחה שאינו רשום במערכת אמור להידחות");

        RegistrationResult firstTeam = bridge.registerToProject(
                prop.getProjectCode(),
                Collections.singletonList("201111111"),
                "ד״ר נורית גל-עוז"
        );
        assertTrue(firstTeam.isSuccess());

        RegistrationResult secondTeam = bridge.registerToProject(
                prop.getProjectCode(),
                Collections.singletonList("202222222"),
                "ד״ר נורית גל-עוז"
        );
        assertFalse(secondTeam.isSuccess(), "צוות שני לא אמור להצליח להירשם לפרויקט שכבר נתפס");
    }

    @Test
    @DisplayName("סיפור 2 - Bad: תחרות מקבילית (Concurrency) של שני צוותים על אותו פרויקט")
    void testRegisterToProjectBadConcurrency() throws Exception {
        SubmissionResult prop = bridge.proposeProject(
                "ראייה ממוחשבת", "זיהוי רכבים", 350,
                "יוסי", "לוי", "yossi@sapir.ac.il", "052-1111111", "ספיר"
        );
        bridge.approveProject(prop.getProjectCode());
        bridge.registerApprovedSupervisor("ד״ר נורית גל-עוז", 1);
        bridge.registerApprovedSupervisor("ד״ר דוד לוי", 1);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        Callable<RegistrationResult> teamA = () -> bridge.registerToProject(
                prop.getProjectCode(), Arrays.asList("201111111", "202222222"), "ד״ר נורית גל-עוז"
        );
        Callable<RegistrationResult> teamB = () -> bridge.registerToProject(
                prop.getProjectCode(), Arrays.asList("204444444", "205555555"), "ד״ר דוד לוי"
        );

        List<Future<RegistrationResult>> results = executor.invokeAll(Arrays.asList(teamA, teamB));
        executor.shutdown();

        RegistrationResult resA = results.get(0).get();
        RegistrationResult resB = results.get(1).get();

        assertTrue(resA.isSuccess() ^ resB.isSuccess(),
                "בתחרות מקבילית על אותו פרויקט, בדיוק בקשה אחת אמורה להצליח והשנייה להידחות");
    }
}
