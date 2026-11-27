package id.sch.smktanjungpriok2.kesiswaan.service;

import id.sch.smktanjungpriok2.kesiswaan.dao.*;
import id.sch.smktanjungpriok2.kesiswaan.model.AcademicYear;
import id.sch.smktanjungpriok2.kesiswaan.model.ClassRoom;
import id.sch.smktanjungpriok2.kesiswaan.model.Department;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.Teacher;
import id.sch.smktanjungpriok2.kesiswaan.model.User;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MasterDataService {

    private final DepartmentDao departmentDao;
    private final AcademicYearDao academicYearDao;
    private final ClassRoomDao classRoomDao;
    private final TeacherDao teacherDao;
    private final StudentDao studentDao;
    private final UserDao userDao;

    public MasterDataService() {
        this.departmentDao = new DepartmentDao();
        this.academicYearDao = new AcademicYearDao();
        this.classRoomDao = new ClassRoomDao();
        this.teacherDao = new TeacherDao();
        this.studentDao = new StudentDao();
        this.userDao = new UserDao();
    }

    public List<Department> getAllDepartments() {
        return departmentDao.findAll();
    }

    public AcademicYear getActiveAcademicYear() {
        return academicYearDao.findActive();
    }

    public List<AcademicYear> getAllAcademicYears() {
        return academicYearDao.findAll();
    }

    public List<ClassRoom> getAllClasses() {
        return classRoomDao.findAll();
    }

    public boolean saveClass(ClassRoom cr) {
        if (cr.getClassName() == null || cr.getClassName().isBlank()) {
            throw new IllegalArgumentException("Nama kelas tidak boleh kosong.");
        }
        if (cr.getDepartmentId() <= 0) {
            throw new IllegalArgumentException("Silakan pilih jurusan yang valid.");
        }

        Integer oldTeacherId = null;
        if (cr.getId() > 0) {
            ClassRoom existing = classRoomDao.findById(cr.getId());
            if (existing != null) {
                oldTeacherId = existing.getHomeroomTeacherId();
            }
        }

        boolean success;
        if (cr.getId() > 0) {
            success = classRoomDao.update(cr);
        } else {
            success = classRoomDao.create(cr);
        }

        if (success) {
            syncHomeroomTeacherRoles(oldTeacherId, cr.getHomeroomTeacherId());
        }
        return success;
    }

    public boolean deleteClass(int id) {
        ClassRoom existing = classRoomDao.findById(id);
        Integer oldTeacherId = (existing != null) ? existing.getHomeroomTeacherId() : null;

        boolean success = classRoomDao.delete(id);
        if (success && oldTeacherId != null) {
            syncHomeroomTeacherRoles(oldTeacherId, null);
        }
        return success;
    }

    /**
     * Sinkronisasi dua arah siklus hidup peran Wali Kelas di tabel pengguna (users):
     * 1. Guru baru yang ditunjuk otomatis dipromosikan menjadi Role.WALI_KELAS (jika perannya GURU / GURU_PIKET).
     * 2. Guru lama yang digantikan dicek: jika tidak lagi membina kelas mana pun, perannya dikembalikan ke Role.GURU (atau GURU_BK).
     */
    public void syncHomeroomTeacherRoles(Integer oldTeacherId, Integer newTeacherId) {
        // 1. Promosikan guru baru ke WALI_KELAS
        if (newTeacherId != null && newTeacherId > 0) {
            Teacher newTeacher = teacherDao.findById(newTeacherId);
            if (newTeacher != null && newTeacher.getUserId() != null && newTeacher.getUserId() > 0) {
                User u = userDao.findById(newTeacher.getUserId()).orElse(null);
                if (u != null && (u.getRole() == Role.GURU || u.getRole() == Role.GURU_PIKET)) {
                    userDao.updateRole(u.getId(), Role.WALI_KELAS);
                }
            }
        }

        // 2. Kembalikan guru lama jika sudah tidak memegang kelas lain
        if (oldTeacherId != null && oldTeacherId > 0 && !oldTeacherId.equals(newTeacherId)) {
            ClassRoom remainingClass = classRoomDao.findByHomeroomTeacherId(oldTeacherId);
            if (remainingClass == null) {
                Teacher oldTeacher = teacherDao.findById(oldTeacherId);
                if (oldTeacher != null && oldTeacher.getUserId() != null && oldTeacher.getUserId() > 0) {
                    User u = userDao.findById(oldTeacher.getUserId()).orElse(null);
                    if (u != null && u.getRole() == Role.WALI_KELAS) {
                        Role fallbackRole = oldTeacher.isCounselor() ? Role.GURU_BK : Role.GURU;
                        userDao.updateRole(u.getId(), fallbackRole);
                    }
                }
            }
        }
    }

    /**
     * Mengambil statistik ringkas untuk KPI Dashboard.
     */
    public Map<String, Integer> getDashboardStats() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("totalStudents", studentDao.countTotal());
        stats.put("activeStudents", studentDao.countActive());
        stats.put("totalTeachers", teacherDao.countTotal());
        stats.put("totalClasses", classRoomDao.countTotal());
        return stats;
    }

    /**
     * Mengambil kelas binaan (homeroom) dari seorang pengguna (Wali Kelas / Guru).
     */
    public ClassRoom getHomeroomClassForUser(User user) {
        if (user == null) return null;
        Teacher teacher = teacherDao.findByUserId(user.getId());
        if (teacher == null && user.getFullName() != null && !user.getFullName().isBlank()) {
            List<Teacher> all = teacherDao.findAll();
            for (Teacher t : all) {
                if (t.getFullName().equalsIgnoreCase(user.getFullName()) ||
                    t.getFullName().toLowerCase().contains(user.getUsername().toLowerCase())) {
                    teacher = t;
                    break;
                }
            }
        }
        if (teacher != null) {
            return classRoomDao.findByHomeroomTeacherId(teacher.getId());
        }
        return null;
    }
}
