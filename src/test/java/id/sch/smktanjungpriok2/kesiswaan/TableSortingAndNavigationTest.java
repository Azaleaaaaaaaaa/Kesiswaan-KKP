package id.sch.smktanjungpriok2.kesiswaan;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.ui.classroom.ClassRoomPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.discipline.DisciplinePanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.dashboard.MainLayoutFrame;
import id.sch.smktanjungpriok2.kesiswaan.ui.feedback.FeedbackPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.student.StudentPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.teacher.TeacherPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.user.UserPanel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TableSortingAndNavigationTest {

    private static User adminUser;

    @BeforeAll
    static void setUp() {
        System.setProperty("java.awt.headless", "true");
        DatabaseConfig.ensureDatabaseInitialized();

        adminUser = new User();
        adminUser.setId(1);
        adminUser.setUsername("admin");
        adminUser.setRole(Role.ADMIN);
        adminUser.setActive(true);
    }

    @Test
    void testDisciplinePanelSortingAllColumnsWithoutClassCastException() throws Exception {
        DisciplinePanel panel = new DisciplinePanel(adminUser);
        assertNotNull(panel);

        // Test tableViolations sorting
        JTable tableViolations = getPrivateField(panel, "tableViolations", JTable.class);
        assertNotNull(tableViolations);
        assertNotNull(tableViolations.getRowSorter());

        stressTestTableSorting(tableViolations);

        // Test tableMonitoring sorting
        JTable tableMonitoring = getPrivateField(panel, "tableMonitoring", JTable.class);
        assertNotNull(tableMonitoring);
        assertNotNull(tableMonitoring.getRowSorter());

        stressTestTableSorting(tableMonitoring);

        // Test tableCounseling sorting
        JTable tableCounseling = getPrivateField(panel, "tableCounseling", JTable.class);
        assertNotNull(tableCounseling);
        assertNotNull(tableCounseling.getRowSorter());

        stressTestTableSorting(tableCounseling);

        // Test tableMaster sorting
        JTable tableMaster = getPrivateField(panel, "tableMaster", JTable.class);
        assertNotNull(tableMaster);
        assertNotNull(tableMaster.getRowSorter());

        stressTestTableSorting(tableMaster);
    }

    @Test
    void testOtherPanelsSorting() throws Exception {
        StudentPanel studentPanel = new StudentPanel();
        JTable tblStudent = getPrivateField(studentPanel, "tblStudent", JTable.class);
        assertNotNull(tblStudent.getRowSorter());
        stressTestTableSorting(tblStudent);

        TeacherPanel teacherPanel = new TeacherPanel();
        JTable tblTeacher = getPrivateField(teacherPanel, "tblTeacher", JTable.class);
        assertNotNull(tblTeacher.getRowSorter());
        stressTestTableSorting(tblTeacher);

        ClassRoomPanel classRoomPanel = new ClassRoomPanel();
        JTable tblClass = getPrivateField(classRoomPanel, "tblClass", JTable.class);
        assertNotNull(tblClass.getRowSorter());
        stressTestTableSorting(tblClass);

        UserPanel userPanel = new UserPanel();
        JTable tblUser = getPrivateField(userPanel, "tblUser", JTable.class);
        assertNotNull(tblUser.getRowSorter());
        stressTestTableSorting(tblUser);
    }

    @Test
    void testRapidMenuNavigationSimulation() {
        DisciplinePanel disciplinePanel = new DisciplinePanel(adminUser);
        StudentPanel studentPanel = new StudentPanel();
        TeacherPanel teacherPanel = new TeacherPanel();
        ClassRoomPanel classRoomPanel = new ClassRoomPanel();
        UserPanel userPanel = new UserPanel();

        // Simulate switching between menus 15 times repeatedly
        for (int i = 0; i < 15; i++) {
            assertDoesNotThrow(() -> {
                studentPanel.refreshData();
                teacherPanel.refreshData();
                classRoomPanel.refreshData();
                userPanel.refreshData();
                disciplinePanel.loadAllData();
            }, "Rapid menu switching threw an exception on iteration " + i);
        }
    }

    private void stressTestTableSorting(JTable table) {
        int colCount = table.getColumnCount();
        TableRowSorter<?> sorter = (TableRowSorter<?>) table.getRowSorter();

        // Sort every single column ascending then descending then ascending
        for (int col = 0; col < colCount; col++) {
            final int c = col;
            assertDoesNotThrow(() -> {
                List<RowSorter.SortKey> sortKeysAsc = new ArrayList<>();
                sortKeysAsc.add(new RowSorter.SortKey(c, SortOrder.ASCENDING));
                sorter.setSortKeys(sortKeysAsc);
                sorter.sort();

                List<RowSorter.SortKey> sortKeysDesc = new ArrayList<>();
                sortKeysDesc.add(new RowSorter.SortKey(c, SortOrder.DESCENDING));
                sorter.setSortKeys(sortKeysDesc);
                sorter.sort();
            }, "Sorting column " + col + " ('" + table.getColumnName(col) + "') threw an exception");
        }
    }

    @Test
    void testPanelInitializationForAllRolesInHeadless() {
        for (Role r : Role.values()) {
            User u = new User();
            u.setId(999);
            u.setUsername("test_" + r.name().toLowerCase());
            u.setFullName("Pengguna Uji " + r.getDisplayName());
            u.setRole(r);
            u.setActive(true);

            assertDoesNotThrow(() -> {
                // Test FeedbackPanel tidak pernah melempar SecurityException lagi untuk role apa pun
                FeedbackPanel fb = new FeedbackPanel(u);
                assertNotNull(fb);
                fb.refreshData();

                // Test DashboardPanel aman untuk role apa pun
                id.sch.smktanjungpriok2.kesiswaan.ui.dashboard.DashboardPanel dp =
                        new id.sch.smktanjungpriok2.kesiswaan.ui.dashboard.DashboardPanel(u, key -> {}, classId -> {});
                assertNotNull(dp);
                dp.loadStats();
            }, "Gagal inisialisasi panel untuk role: " + r);
        }
    }

    @SuppressWarnings("unchecked")
    private <T> T getPrivateField(Object target, String fieldName, Class<T> fieldType) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(target);
    }
}
